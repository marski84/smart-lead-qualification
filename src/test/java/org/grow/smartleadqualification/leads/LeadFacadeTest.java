package org.grow.smartleadqualification.leads;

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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeadFacadeTest {

    @Mock
    private LeadCommandService leadCommandService;

    @Mock
    private LeadQueryService leadQueryService;

    @InjectMocks
    private LeadFacade underTest;

    @Test
    void registerLead_delegatesToCommandServiceOnly() {
        // given
        Long messageId = 42L;
        NewLeadDto newLead = new NewLeadDto("Enterprise plan demo", "DEMO_REQUEST", "HIGH", "Team wants a demo");

        // when
        underTest.registerLead(messageId, newLead);

        // then
        verify(leadCommandService).saveLead(messageId, newLead);
        verifyNoMoreInteractions(leadCommandService);
        verifyNoInteractions(leadQueryService);
    }

    @Test
    void getLeadById_delegatesToQueryServiceAndReturnsItsResult() {
        // given
        LeadReportDto dto = new LeadReportDto(7L, "Partnership offer", LeadType.PARTNERSHIP, Urgency.MEDIUM, "Agency proposes a partnership");
        when(leadQueryService.findById(7L)).thenReturn(dto);

        // when
        LeadReportDto result = underTest.getLeadById(7L);

        // then
        assertThat(result).isSameAs(dto);
        verify(leadQueryService).findById(7L);
        verifyNoMoreInteractions(leadQueryService);
        verifyNoInteractions(leadCommandService);
    }

    @Test
    void getAllLeads_delegatesToQueryServiceWithSamePageable() {
        // given
        Pageable pageable = PageRequest.of(1, 10);
        Page<LeadReportDto> page = new PageImpl<>(List.of(), pageable, 0);
        when(leadQueryService.getAll(pageable)).thenReturn(page);

        // when
        Page<LeadReportDto> result = underTest.getAllLeads(pageable);

        // then
        assertThat(result).isSameAs(page);
        verify(leadQueryService).getAll(pageable);
        verifyNoMoreInteractions(leadQueryService);
        verifyNoInteractions(leadCommandService);
    }
}
