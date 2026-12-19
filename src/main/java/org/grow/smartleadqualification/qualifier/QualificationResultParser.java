package org.grow.smartleadqualification.qualifier;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

class QualificationResultParser {

    private static final String NOT_A_LEAD = "Not a lead";
    private static final Pattern LEAD_ANSWER = Pattern.compile("^Lead\\s*(;\\s*[^;\\s][^;]*){3};\\s*\\S.*$");

    static QualificationResult parse(String answer) {
        String trimmed = answer == null ? "" : answer.trim();

        if (trimmed.equals(NOT_A_LEAD)) {
            return new QualificationResult.NotALead();
        }
        if (!LEAD_ANSWER.matcher(trimmed).matches()) {
            throw new LeadQualificatorNoValidResponseException(answer);
        }

        List<String> fields = Arrays.stream(trimmed.split(";", 5))
                .map(String::trim)
                .toList();

        return new QualificationResult.Lead(fields.get(1), fields.get(2), fields.get(3), fields.get(4));
    }
}
