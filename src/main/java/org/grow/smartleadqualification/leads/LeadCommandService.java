package org.grow.smartleadqualification.leads;

public interface LeadCommandService {
    Lead saveLead(Long messageId, NewLeadDto newLead);
}
