package org.grow.smartleadqualification.leads;

class LeadConverter {

    public static LeadReportDto toReportDto(Lead lead) {
        return new LeadReportDto(
                lead.getId(),
                lead.getTitle(),
                lead.getType(),
                lead.getUrgency(),
                lead.getSummary()
        );
    }

    public static Lead fromNewLeadDto(Long messageId, NewLeadDto newLead) {
        return Lead.builder()
                .messageId(messageId)
                .title(newLead.title())
                .type(LeadType.getLeadType(newLead.type()))
                .urgency(Urgency.getUrgency(newLead.urgency()))
                .summary(newLead.summary())
                .build();
    }
}
