package org.grow.smartleadqualification.leads;

interface LeadCommandService {
    Lead saveLead(Long messageId, NewLeadDto newLead);
}
