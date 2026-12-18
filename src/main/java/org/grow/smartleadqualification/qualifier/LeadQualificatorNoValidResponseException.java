package org.grow.smartleadqualification.qualifier;

public class LeadQualificatorNoValidResponseException extends RuntimeException {
    public LeadQualificatorNoValidResponseException(String answer) {
        super("Invalid qualifier answer: '" + answer + "'");
    }
}
