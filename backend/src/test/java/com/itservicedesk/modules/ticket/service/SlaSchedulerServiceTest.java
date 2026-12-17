package com.itservicedesk.modules.ticket.service;

import com.itservicedesk.modules.notification.repository.NotificationRepository;
import com.itservicedesk.modules.notification.service.NotificationService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SlaSchedulerServiceTest {

    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private NotificationService notificationService;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SlaSchedulerService slaSchedulerService;

    @Test
    void scanAndAlertSla_ShouldNotifyStaffAndManagersOnBreachAndWarning() {
        User staff = User.builder().id(2L).fullName("Staff").status("ACTIVE").build();
        User manager = User.builder().id(1L).fullName("Manager").status("ACTIVE").build();

        Ticket breached = Ticket.builder()
                .id(10L)
                .ticketCode("TCK-2026-00010")
                .title("Server down")
                .status(TicketStatus.IN_PROGRESS)
                .assignedTo(staff)
                .dueAt(LocalDateTime.now().minusMinutes(30))
                .build();

        Ticket approaching = Ticket.builder()
                .id(11L)
                .ticketCode("TCK-2026-00011")
                .title("Printer error")
                .status(TicketStatus.ASSIGNED)
                .assignedTo(staff)
                .dueAt(LocalDateTime.now().plusMinutes(45))
                .build();

        when(ticketRepository.findActiveTicketsDueBefore(anyList(), any(LocalDateTime.class)))
                .thenReturn(List.of(breached, approaching));
        when(userRepository.findByRoleCodeAndOptionalStatus("ROLE_IT_MANAGER", "ACTIVE"))
                .thenReturn(List.of(manager));
        when(notificationRepository.existsByUserIdAndReferenceIdAndTypeAndCreatedAtAfter(anyLong(), anyLong(), anyString(), any()))
                .thenReturn(false);

        slaSchedulerService.scanAndAlertSla();

        verify(notificationService).createNotification(eq(staff), contains("QUÁ HẠN"), anyString(), eq("SLA_BREACH"), eq(10L));
        verify(notificationService).createNotification(eq(manager), contains("QUÁ HẠN"), anyString(), eq("SLA_BREACH"), eq(10L));
        verify(notificationService).createNotification(eq(staff), contains("SẮP ĐẾN HẠN"), anyString(), eq("SLA_WARNING"), eq(11L));
        verify(ticketRepository, never()).findAll();
    }
}
