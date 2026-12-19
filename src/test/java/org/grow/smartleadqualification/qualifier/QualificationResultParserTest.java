package org.grow.smartleadqualification.qualifier;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QualificationResultParserTest {

    @Test
    void parse_notALead_returnsNotALead() {
        // when
        QualificationResult result = QualificationResultParser.parse("  Not a lead \n");

        // then
        assertThat(result).isInstanceOf(QualificationResult.NotALead.class);
    }

    @Test
    void parse_validLead_mapsAllFields() {
        // given
        String answer = "Lead; API technical walkthrough; DEMO_REQUEST; MEDIUM; CTO wants a technical walkthrough of the API";

        // when
        QualificationResult result = QualificationResultParser.parse(answer);

        // then
        assertThat(result).isEqualTo(new QualificationResult.Lead(
                "API technical walkthrough", "DEMO_REQUEST", "MEDIUM", "CTO wants a technical walkthrough of the API"));
    }

    @Test
    void parse_extraWhitespace_trimsAllFields() {
        // given
        String answer = "Lead ;   Double billing charge  ;  SUPPORT ;HIGH;   Customer was charged twice   ";

        // when
        QualificationResult result = QualificationResultParser.parse(answer);

        // then
        assertThat(result).isEqualTo(new QualificationResult.Lead(
                "Double billing charge", "SUPPORT", "HIGH", "Customer was charged twice"));
    }

    @Test
    void parse_semicolonInSummary_keepsWholeSummary() {
        // given
        String answer = "Lead; Enterprise plan demo; DEMO_REQUEST; HIGH; Team wants a demo; budget approved";

        // when
        QualificationResult result = QualificationResultParser.parse(answer);

        // then
        assertThat(result)
                .isInstanceOfSatisfying(QualificationResult.Lead.class,
                        lead -> assertThat(lead.summary()).isEqualTo("Team wants a demo; budget approved"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "Not a lead.",
            "Lead; Missing fields; SUPPORT",
            "Lead; ; SUPPORT; HIGH; Empty title",
            "Sure! Here is the answer: Lead; Title; SUPPORT; HIGH; Summary"
    })
    void parse_invalidAnswer_throwsNoValidResponseException(String answer) {
        assertThatThrownBy(() -> QualificationResultParser.parse(answer))
                .isInstanceOf(LeadQualificatorNoValidResponseException.class);
    }
}
