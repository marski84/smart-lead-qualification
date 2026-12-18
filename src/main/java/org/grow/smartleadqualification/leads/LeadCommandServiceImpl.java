package org.grow.smartleadqualification.leads;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
class LeadCommandServiceImpl implements LeadCommandService {

    private final LeadRepository leadRepository;

    @Override
    public Lead saveLead(Long messageId, NewLeadDto newLead) {
        Lead lead = LeadConverter.fromNewLeadDto(messageId, newLead);
        return leadRepository.save(lead);
    }
}
