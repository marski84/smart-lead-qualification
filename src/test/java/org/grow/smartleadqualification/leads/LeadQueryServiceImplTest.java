package org.grow.smartleadqualification.leads;

import org.grow.smartleadqualification.leads.exception.LeadNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeadQueryServiceImplTest {

    @Mock
    private LeadRepository leadRepository;

    @InjectMocks
    private LeadQueryServiceImpl underTest;

    private static Lead lead(Long id) {
        return Lead.builder()
                .id(id)
                .messageId(id + 100)
                .title("Partnership offer")
                .type(LeadType.PARTNERSHIP)
                .urgency(Urgency.MEDIUM)
                .summary("Agency proposes a partnership")
                .build();
    }

    @Test
    void findById_existingLead_callsFindByIdAndReturnsDto() {
        // given
        when(leadRepository.findById(7L)).thenReturn(Optional.of(lead(7L)));

        // when
        LeadReportDto result = underTest.findById(7L);

        // then
        assertThat(result).isEqualTo(new LeadReportDto(
                7L, "Partnership offer", LeadType.PARTNERSHIP, Urgency.MEDIUM, "Agency proposes a partnership"));
        verify(leadRepository).findById(7L);
        verifyNoMoreInteractions(leadRepository);
    }

    @Test
    void findById_missingLead_throwsLeadNotFoundException() {
        // given
        when(leadRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> underTest.findById(99L))
                .isInstanceOf(LeadNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getAll_callsPagedFindAllAndKeepsPageMetadata() {
        // given
        Pageable pageable = PageRequest.of(2, 10);
        Page<Lead> leads = new PageImpl<>(List.of(lead(21L), lead(22L), lead(23L)), pageable, 23);
        when(leadRepository.findAll(pageable)).thenReturn(leads);

        // when
        Page<LeadReportDto> result = underTest.getAll(pageable);

        // then
        verify(leadRepository).findAll(pageable);
        verifyNoMoreInteractions(leadRepository);
        assertThat(result.getContent()).extracting(LeadReportDto::id).containsExactly(21L, 22L, 23L);
        assertThat(result.getTotalElements()).isEqualTo(23);
        assertThat(result.getTotalPages()).isEqualTo(3);
        assertThat(result.getNumber()).isEqualTo(2);
    }
}
