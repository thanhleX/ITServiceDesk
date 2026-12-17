package com.itservicedesk.modules.report.service;

import com.itservicedesk.modules.category.entity.Category;
import com.itservicedesk.modules.category.repository.CategoryRepository;
import com.itservicedesk.modules.report.dto.ReportFilterRequest;
import com.itservicedesk.modules.report.dto.ReportOverviewResponse;
import com.itservicedesk.modules.report.dto.StaffPerformanceResponse;
import com.itservicedesk.modules.ticket.entity.Ticket;
import com.itservicedesk.modules.ticket.entity.TicketStatus;
import com.itservicedesk.modules.ticket.repository.TicketRepository;
import com.itservicedesk.modules.user.entity.User;
import com.itservicedesk.modules.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReportServiceImpl reportService;

    @Test
    void getOverview_ShouldAggregateFromRepositoryQueries() {
        when(ticketRepository.countByStatusInRange(any(), any())).thenReturn(List.of(
                new Object[]{TicketStatus.OPEN, 2L},
                new Object[]{TicketStatus.RESOLVED, 3L},
                new Object[]{TicketStatus.CLOSED, 1L}
        ));
        when(ticketRepository.countOverdueInRange(anyList(), any(), any(), any())).thenReturn(1L);
        when(ticketRepository.countResolvedInRange(any(), any())).thenReturn(4L);
        when(ticketRepository.countOnTimeResolvedInRange(any(), any())).thenReturn(3L);

        ReportOverviewResponse overview = reportService.getOverview(new ReportFilterRequest());

        assertEquals(6L, overview.getTotalTickets());
        assertEquals(2L, overview.getOpenTickets());
        assertEquals(3L, overview.getResolvedTickets());
        assertEquals(1L, overview.getClosedTickets());
        assertEquals(1L, overview.getOverdueTickets());
        assertEquals(75.0, overview.getSlaComplianceRate());
        verify(ticketRepository, never()).findAll();
    }

    @Test
    void getReportByStaff_ShouldCalculateAvgHoursAndBreaches() {
        User staff = User.builder().id(5L).fullName("Tech A").email("a@desk.com").build();
        LocalDateTime created = LocalDateTime.now().minusHours(5);
        Ticket onTime = Ticket.builder()
                .id(1L)
                .assignedTo(staff)
                .status(TicketStatus.RESOLVED)
                .resolvedAt(created.plusHours(2))
                .dueAt(created.plusHours(4))
                .build();
        onTime.setCreatedAt(created);

        Ticket breached = Ticket.builder()
                .id(2L)
                .assignedTo(staff)
                .status(TicketStatus.IN_PROGRESS)
                .dueAt(created.plusHours(1))
                .build();
        breached.setCreatedAt(created);

        when(ticketRepository.findAssignedTicketsInRange(any(), any())).thenReturn(List.of(onTime, breached));
        when(userRepository.findByRoleCodeAndOptionalStatus("ROLE_IT_STAFF", null)).thenReturn(List.of(staff));

        List<StaffPerformanceResponse> result = reportService.getReportByStaff(new ReportFilterRequest());

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getTotalAssigned());
        assertEquals(1L, result.get(0).getTotalResolved());
        assertEquals(2.0, result.get(0).getAvgResolutionHours());
        assertEquals(1L, result.get(0).getSlaBreaches());
    }

    @Test
    void getReportByCategory_ShouldUseCategoryCounts() {
        Category cat = Category.builder().id(1L).code("NET").name("Network").build();
        when(ticketRepository.countByCategoryInRange(any(), any())).thenReturn(List.<Object[]>of(new Object[]{1L, 3L}));
        when(categoryRepository.findAll()).thenReturn(List.of(cat));

        var data = reportService.getReportByCategory(new ReportFilterRequest());

        assertEquals(1, data.size());
        assertEquals(3L, data.get(0).getCount());
        assertEquals(100.0, data.get(0).getPercentage());
    }
}
