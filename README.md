# smart-lead-qualification

Spring Boot 4.1 / Java 25. Receives messages over REST, qualifies them with an LLM (Spring AI → Groq) and stores leads
in PostgreSQL. Processing is queued with Amazon SQS (LocalStack locally).

## Requirements

- JDK 25
- Docker (Postgres and LocalStack run in containers)
- No separate Maven install needed: the project ships the `./mvnw` wrapper

---

## 1. Environment variables

`src/main/resources/application.yaml` contains no secrets. It references environment variables with the `${NAME}`
syntax, and Spring substitutes them at startup. If any of them is missing, startup fails with
`Could not resolve placeholder ...`.

| Variable                 | Key in `application.yaml`       | Purpose                                                                                         | Example      |
|--------------------------|---------------------------------|-------------------------------------------------------------------------------------------------|--------------|
| `DB_USER`                | `spring.datasource.username`    | PostgreSQL user                                                                                 | `smart_lead` |
| `DB_PASSWORD`            | `spring.datasource.password`    | PostgreSQL password                                                                             | `smart_lead` |
| `API_KEY`                | `spring.ai.openai.api-key`      | Groq API key (https://console.groq.com/keys)                                                    | `gsk_...`    |
| `LOCAL_STACK_AUTH_TOKEN` | — (not used by the application) | LocalStack token, read by Docker Compose when starting the LocalStack container (see section 3) | `ls-...`     |

Tests (`./mvnw test`) need none of these: `src/test/resources/application.yaml` uses in-memory H2 and test values.

### Option A: `.env` file (recommended)

1. Create your local `.env` from the template and fill in the values:

   ```bash
   cp .env.example .env
   ```

   ```dotenv
   DB_USER=smart_lead
   DB_PASSWORD=smart_lead
   API_KEY=gsk_your_key
   LOCAL_STACK_AUTH_TOKEN=ls-your_token
   ```

   `.env` is listed in `.gitignore`, so it is never committed. `.env.example` is committed and must contain only empty
   values.

2. Load the variables into the current terminal session and start the application:

   ```bash
   set -a; source .env; set +a
   ./mvnw spring-boot:run
   ```

   `set -a` exports every variable defined in the file, which makes it visible to child processes (Maven, the JVM).
   Without it, `source` would set them only inside the shell itself.

Docker Compose reads the same `.env` file automatically (section 3), so all values live in one place.

### Option B: IntelliJ IDEA

1. **Run → Edit Configurations… → SmartLeadQualificationApplication**.
2. **Modify options → Environment variables**.
3. Enter the variables as `DB_USER=smart_lead;DB_PASSWORD=smart_lead;API_KEY=gsk_...`

Alternatively, with the **EnvFile** plugin, point the *EnvFile* tab to the `.env` file from option A.

> ⚠️ IntelliJ stores these values **in plain text** in `.run/SmartLeadQualificationApplication.run.xml`. The `.run/`
> directory is not in `.gitignore`. Before committing, either add it (`echo ".run/" >> .gitignore`) or keep secrets only
> in `.env`.
>
> Variables set in IntelliJ are visible only to the application launched from the IDE. `docker compose` run from a
> terminal will not see them.

### Option C: permanently in the shell (zsh)

Append to `~/.zshrc`:

```bash
export DB_USER=smart_lead
export DB_PASSWORD=smart_lead
export API_KEY=gsk_your_key
export LOCAL_STACK_AUTH_TOKEN=ls-your_token
```

and reload: `source ~/.zshrc`. This is the simplest option, but the secrets are then available to **every** process in
every terminal session.

### Verify

```bash
env | grep -E '^(DB_USER|DB_PASSWORD|API_KEY|LOCAL_STACK_AUTH_TOKEN)=' | sed 's/=.*/=***/'
```

All four names should be listed (values are masked).

---

## 2. PostgreSQL

The application uses an existing local PostgreSQL instance; it is not part of `compose.yaml`. `application.yaml`
expects:

- host and port: `localhost:54320`
- database: `postgres`
- schema: `smart_lead` (created by Flyway on startup, together with the tables)
- credentials: `DB_USER` / `DB_PASSWORD` from `.env`

If you do not have such an instance yet:

```bash
docker run -d --name local_pgdb \
  -e POSTGRES_USER="$DB_USER" \
  -e POSTGRES_PASSWORD="$DB_PASSWORD" \
  -p 54320:5432 \
  postgres:17-alpine
```

---

## 3. LocalStack (Docker Compose)

`compose.yaml` in the project root starts LocalStack, which emulates AWS SQS locally, so you can develop and test
without an AWS account and without costs.

| Service      | Container        | Host port | Container port |
|--------------|------------------|-----------|----------------|
| `localstack` | `slq-localstack` | `14566`   | `4566`         |

The host port is `14566` instead of LocalStack's default `4566`, so it does not clash with other LocalStack instances on
the machine.

### 3.1. Auth token (required)

Since March 2026 the `localstack/localstack` image **does not start without an auth token**.

1. Create a free account: https://app.localstack.cloud
2. Copy the token from **Settings → Auth Tokens**.
3. Put it in `.env` as `LOCAL_STACK_AUTH_TOKEN`.

Docker Compose reads `.env` from the project root automatically. The variable is declared as
`${LOCAL_STACK_AUTH_TOKEN:?message}`, so if it is missing, `docker compose up` stops immediately with that message
instead of starting a container that fails later.

> Mind the names: inside the container LocalStack reads **`LOCALSTACK_AUTH_TOKEN`** (no underscore between LOCAL and
> STACK). The project keeps it as `LOCAL_STACK_AUTH_TOKEN`, and `compose.yaml` maps one to the other. The Spring
> application does not need the token at all: it connects to LocalStack with test credentials (`test` / `test`).

If you do not want an account, you can pin an older Community tag released before 23 March 2026 and drop the token line.
Such a tag no longer receives updates.

### 3.2. Start

```bash
docker compose up -d
docker compose ps        # slq-localstack should become "healthy"
```

Once LocalStack is ready, it runs `docker/localstack/init-sqs.sh`, which creates two queues:

- `lead-qualification`: the main queue, `VisibilityTimeout=60`
- `lead-qualification-dlq`: the dead-letter queue. A message moves here after 5 failed receives (`maxReceiveCount=5`).

The application never creates queues itself. Queue settings (DLQ, retries, timeouts) are infrastructure decisions, and
keeping them in a script makes them visible and reviewable.

Two settings in `compose.yaml` must stay in sync with `application.yaml`:

- `AWS_DEFAULT_REGION=eu-central-1` must match `spring.cloud.aws.region.static`. Queues belong to a region: a queue
  created in `us-east-1` is invisible to an application connecting to `eu-central-1`.
- `LOCALSTACK_HOST=localhost.localstack.cloud:14566` must use the same host port as `spring.cloud.aws.sqs.endpoint`.
  LocalStack builds the queue URLs it returns from this value. Without it, the URLs would point to `4566`, a port that
  is not published on the host.

### 3.3. Verify

```bash
docker compose logs localstack | grep "SQS queues created"
docker exec -e AWS_ACCESS_KEY_ID=test -e AWS_SECRET_ACCESS_KEY=test slq-localstack \
  aws --endpoint-url=http://localhost:4566 sqs list-queues
curl -s http://localhost:14566/_localstack/health
```

Inside the container, use the plain `aws` CLI with `--endpoint-url=http://localhost:4566`, not `awslocal`. `awslocal`
takes its endpoint from `LOCALSTACK_HOST` (host port `14566`), which is not reachable from inside the container. It is
also deprecated in favor of `lstk aws`.

The queue list should contain `lead-qualification` and `lead-qualification-dlq`, with URLs on port `14566`.

### 3.4. Stop

```bash
docker compose down
```

LocalStack does not persist state by default, so queues and messages are gone after `down`, and the init script
recreates the queues on the next start.

### 3.5. Application configuration

`src/main/resources/application.yaml` points the application at LocalStack:

```yaml
spring:
  cloud:
    aws:
      region:
        static: eu-central-1
      credentials:
        access-key: test
        secret-key: test
      sqs:
        endpoint: http://localhost:14566
```

The `spring-cloud-aws-starter-sqs` starter creates the SQS client at startup and requires a region; without it the
application fails with `Unable to load region from any of the providers in the chain`. `test` / `test` are values
LocalStack accepts, not real keys. On real AWS, remove `credentials` and `endpoint`: the SDK then picks up the region
and permissions from the environment (IAM role, `~/.aws/`), so the repository contains no keys.

---

## 4. Running

```bash
set -a; source .env; set +a
docker start local_pgdb
docker compose up -d
./mvnw spring-boot:run
```

Tests (no Docker needed, they use in-memory H2):

```bash
./mvnw test
```

## Documentation

- `docs/spring-ai-migration.md`: migrating the qualifier to Spring AI
- `docs/prompts/`: Deep Research briefs (SQS)
