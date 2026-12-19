package org.grow.smartleadqualification.processing;

import org.grow.smartleadqualification.leads.LeadFacade;
import org.grow.smartleadqualification.leads.NewLeadDto;
import org.grow.smartleadqualification.qualifier.QualificationResult;
import org.grow.smartleadqualification.qualifier.QualifierFacade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageProcessorTest {

    private static final Long MESSAGE_ID = 42L;
    private static final String TEXT = "We want a demo of the enterprise plan next week.";

    @Mock
    private QualifierFacade qualifierFacade;

    @Mock
    private LeadFacade leadFacade;

    @InjectMocks
    private MessageProcessor underTest;

    @Test
    void process_lead_registersLeadWithMessageIdAndMappedFields() {
        // given
        when(qualifierFacade.qualify(TEXT)).thenReturn(new QualificationResult.Lead(
                "Enterprise plan demo", "DEMO_REQUEST", "HIGH", "Team wants an enterprise plan demo next week."));

        // when
        underTest.process(MESSAGE_ID, TEXT);

        // then
        verify(qualifierFacade).qualify(TEXT);
        verify(leadFacade).registerLead(MESSAGE_ID, new NewLeadDto(
                "Enterprise plan demo", "DEMO_REQUEST", "HIGH", "Team wants an enterprise plan demo next week."));
        verifyNoMoreInteractions(qualifierFacade, leadFacade);
    }

    @Test
    void process_notALead_doesNotRegisterLead() {
        // given
        when(qualifierFacade.qualify(TEXT)).thenReturn(new QualificationResult.NotALead());

        // when
        underTest.process(MESSAGE_ID, TEXT);

        // then
        verify(qualifierFacade).qualify(TEXT);
        verifyNoMoreInteractions(qualifierFacade);
        verifyNoInteractions(leadFacade);
    }

    @Test
    void process_qualifierFails_propagatesExceptionAndDoesNotRegisterLead() {
        // given
        when(qualifierFacade.qualify(TEXT)).thenThrow(new IllegalStateException("LLM unavailable"));

        // when / then
        assertThatThrownBy(() -> underTest.process(MESSAGE_ID, TEXT))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("LLM unavailable");
        verifyNoInteractions(leadFacade);
    }
}
