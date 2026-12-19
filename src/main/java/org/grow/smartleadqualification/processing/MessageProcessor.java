package org.grow.smartleadqualification.processing;

import lombok.AllArgsConstructor;
import org.grow.smartleadqualification.leads.LeadFacade;
import org.grow.smartleadqualification.leads.NewLeadDto;
import org.grow.smartleadqualification.qualifier.QualificationResult;
import org.grow.smartleadqualification.qualifier.QualifierFacade;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
class MessageProcessor {
    private final QualifierFacade qualifierFacade;
    private final LeadFacade leadFacade;

    void process(Long messageId, String text) {
        switch (qualifierFacade.qualify(text)) {
            case QualificationResult.Lead lead -> leadFacade.registerLead(messageId,
                    new NewLeadDto(lead.title(), lead.type(), lead.urgency(), lead.summary()));
            case QualificationResult.NotALead notALead -> { /* tylko oznaczenie wiadomości jako nie-lead */ }
        }
    }
}
