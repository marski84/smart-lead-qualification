package org.grow.smartleadqualification.qualifier;

public sealed interface QualificationResult {

    record NotALead() implements QualificationResult {
    }

    record Lead(String title, String type, String urgency, String summary) implements QualificationResult {
    }
}
