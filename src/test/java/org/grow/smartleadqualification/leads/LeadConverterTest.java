package org.grow.smartleadqualification.leads;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LeadConverterTest {

    private static final Long MESSAGE_ID = 42L;

    @Test
    void fromNewLeadDto_validDto_mapsAllFields() {
        // given
        NewLeadDto dto = new NewLeadDto(
                "API technical walkthrough", "DEMO_REQUEST", "MEDIUM", "CTO wants a technical walkthrough of the API");

        // when
        Lead result = LeadConverter.fromNewLeadDto(MESSAGE_ID, dto);

        // then
        assertThat(result.getId()).isNull();
        assertThat(result.getMessageId()).isEqualTo(MESSAGE_ID);
        assertThat(result.getTitle()).isEqualTo("API technical walkthrough");
        assertThat(result.getType()).isEqualTo(LeadType.DEMO_REQUEST);
        assertThat(result.getUrgency()).isEqualTo(Urgency.MEDIUM);
        assertThat(result.getSummary()).isEqualTo("CTO wants a technical walkthrough of the API");
    }

    @Test
    void fromNewLeadDto_lowerCaseEnumValues_mapsIgnoringCase() {
        // given
        NewLeadDto dto = new NewLeadDto("Pricing question", "pricing_inquiry", "low", "Startup asks about plans");

        // when
        Lead result = LeadConverter.fromNewLeadDto(MESSAGE_ID, dto);

        // then
        assertThat(result.getType()).isEqualTo(LeadType.PRICING_INQUIRY);
        assertThat(result.getUrgency()).isEqualTo(Urgency.LOW);
    }

    @Test
    void fromNewLeadDto_unknownType_throwsIllegalArgumentException() {
        // given
        NewLeadDto dto = new NewLeadDto("Some title", "demo-request", "HIGH", "Some summary");

        // when / then
        assertThatThrownBy(() -> LeadConverter.fromNewLeadDto(MESSAGE_ID, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("demo-request");
    }

    @Test
    void fromNewLeadDto_unknownUrgency_throwsIllegalArgumentException() {
        // given
        NewLeadDto dto = new NewLeadDto("Some title", "SUPPORT", "urgent", "Some summary");

        // when / then
        assertThatThrownBy(() -> LeadConverter.fromNewLeadDto(MESSAGE_ID, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("urgent");
    }

    @Test
    void toReportDto_mapsAllFields() {
        // given
        Lead lead = Lead.builder()
                .id(7L)
                .title("Partnership offer")
                .type(LeadType.PARTNERSHIP)
                .urgency(Urgency.MEDIUM)
                .summary("Agency proposes a reseller partnership")
                .build();

        // when
        LeadReportDto result = LeadConverter.toReportDto(lead);

        // then
        assertThat(result).isEqualTo(new LeadReportDto(
                7L, "Partnership offer", LeadType.PARTNERSHIP, Urgency.MEDIUM, "Agency proposes a reseller partnership"));
    }
}
