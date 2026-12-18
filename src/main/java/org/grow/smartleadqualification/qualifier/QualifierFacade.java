package org.grow.smartleadqualification.qualifier;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class QualifierFacade {
    private final ChatClient qualifierChatClient;

    @Retryable(
            includes = LeadQualificatorNoValidResponseException.class,
            maxRetries = 2,
            delay = 500,
            multiplier = 2
    )
    public QualificationResult qualify(String inboundMessage) {
        String answer = qualifierChatClient.prompt()
                .user(inboundMessage)
                .call()
                .content();

        log.debug("Qualifier answer: {}", answer);
        return QualificationResultParser.parse(answer);
    }
}
