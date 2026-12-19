package org.grow.smartleadqualification.leads;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeadCommandServiceImplTest {

    @Mock
    private LeadRepository leadRepository;

    @InjectMocks
    private LeadCommandServiceImpl underTest;

    @Test
    void saveLead_convertsDtoAndSavesLeadOnce() {
        // given
        Long messageId = 42L;
        NewLeadDto newLead = new NewLeadDto("Double billing charge", "SUPPORT", "HIGH", "Customer was charged twice");
        when(leadRepository.save(any(Lead.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        Lead result = underTest.saveLead(messageId, newLead);

        // then
        ArgumentCaptor<Lead> captor = ArgumentCaptor.forClass(Lead.class);
        verify(leadRepository).save(captor.capture());
        verifyNoMoreInteractions(leadRepository);

        Lead saved = captor.getValue();
        assertThat(saved.getMessageId()).isEqualTo(messageId);
        assertThat(saved.getTitle()).isEqualTo("Double billing charge");
        assertThat(saved.getType()).isEqualTo(LeadType.SUPPORT);
        assertThat(saved.getUrgency()).isEqualTo(Urgency.HIGH);
        assertThat(saved.getSummary()).isEqualTo("Customer was charged twice");
        assertThat(result).isSameAs(saved);
    }

    @Test
    void saveLead_unknownType_doesNotTouchRepository() {
        // given
        NewLeadDto newLead = new NewLeadDto("Some title", "DEMO", "HIGH", "Some summary");

        // when / then
        assertThatThrownBy(() -> underTest.saveLead(42L, newLead))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(leadRepository);
    }
}
