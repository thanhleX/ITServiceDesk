package com.itservicedesk.modules.report.service;

import com.itservicedesk.modules.category.entity.Category;
import com.itservicedesk.modules.category.repository.CategoryRepository;
import com.itservicedesk.modules.report.dto.ChartDataResponse;
import com.itservicedesk.modules.report.dto.ReportFilterRequest;
import com.itservicedesk.modules.report.dto.ReportOverviewResponse;
import com.itservicedesk.modules.report.dto.StaffPerformanceResponse;
import com.itservicedesk.modules.ticket.entity.Ticket;
import com.itservicedesk.modules.ticket.entity.TicketPriority;
import com.itservicedesk.modules.ticket.entity.TicketStatus;
import com.itservicedesk.modules.ticket.repository.TicketRepository;
import com.itservicedesk.modules.user.entity.User;
import com.itservicedesk.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public ReportOverviewResponse getOverview(ReportFilterRequest filter) {
        LocalDateTime start = getStartDateTime(filter);
        LocalDateTime end = getEndDateTime(filter);
        LocalDateTime now = LocalDateTime.now();

        Map<TicketStatus, Long> counts = toEnumCountMap(
                ticketRepository.countByStatusInRange(start, end), TicketStatus.class);

        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        long open = counts.getOrDefault(TicketStatus.OPEN, 0L);
        long assigned = counts.getOrDefault(TicketStatus.ASSIGNED, 0L);
        long inProgress = counts.getOrDefault(TicketStatus.IN_PROGRESS, 0L);
        long pending = counts.getOrDefault(TicketStatus.PENDING, 0L);
        long resolved = counts.getOrDefault(TicketStatus.RESOLVED, 0L);
        long closed = counts.getOrDefault(TicketStatus.CLOSED, 0L);

        long overdue = ticketRepository.countOverdueInRange(
                List.of(TicketStatus.RESOLVED, TicketStatus.CLOSED), now, start, end);

        long totalResolved = ticketRepository.countResolvedInRange(start, end);
        double complianceRate = 100.0;
        if (totalResolved > 0) {
            long onTimeCount = ticketRepository.countOnTimeResolvedInRange(start, end);
            complianceRate = Math.round((onTimeCount * 100.0 / totalResolved) * 10.0) / 10.0;
        }

        return ReportOverviewResponse.builder()
                .totalTickets(total)
                .openTickets(open)
                .assignedTickets(assigned)
                .inProgressTickets(inProgress)
                .pendingTickets(pending)
                .resolvedTickets(resolved)
                .closedTickets(closed)
                .overdueTickets(overdue)
                .slaComplianceRate(complianceRate)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChartDataResponse> getReportByStatus(ReportFilterRequest filter) {
        Map<TicketStatus, Long> counts = toEnumCountMap(
                ticketRepository.countByStatusInRange(getStartDateTime(filter), getEndDateTime(filter)),
                TicketStatus.class);
        long total = counts.values().stream().mapToLong(Long::longValue).sum();

        List<ChartDataResponse> results = new ArrayList<>();
        for (TicketStatus status : TicketStatus.values()) {
            long count = counts.getOrDefault(status, 0L);
            double percentage = total > 0 ? Math.round((count * 100.0 / total) * 10.0) / 10.0 : 0.0;
            results.add(ChartDataResponse.builder()
                    .key(status.name())
                    .label(status.getDescription())
                    .count(count)
                    .percentage(percentage)
                    .build());
        }
        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChartDataResponse> getReportByPriority(ReportFilterRequest filter) {
        Map<TicketPriority, Long> counts = toEnumCountMap(
                ticketRepository.countByPriorityInRange(getStartDateTime(filter), getEndDateTime(filter)),
                TicketPriority.class);
        long total = counts.values().stream().mapToLong(Long::longValue).sum();

        List<ChartDataResponse> results = new ArrayList<>();
        for (TicketPriority priority : TicketPriority.values()) {
            long count = counts.getOrDefault(priority, 0L);
            double percentage = total > 0 ? Math.round((count * 100.0 / total) * 10.0) / 10.0 : 0.0;
            results.add(ChartDataResponse.builder()
                    .key(priority.name())
                    .label(priority.getDescription())
                    .count(count)
                    .percentage(percentage)
                    .build());
        }
        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChartDataResponse> getReportByCategory(ReportFilterRequest filter) {
        List<Object[]> rows = ticketRepository.countByCategoryInRange(
                getStartDateTime(filter), getEndDateTime(filter));
        Map<Long, Long> counts = new HashMap<>();
        long total = 0;
        for (Object[] row : rows) {
            long count = ((Number) row[1]).longValue();
            counts.put(((Number) row[0]).longValue(), count);
            total += count;
        }

        List<Category> categories = categoryRepository.findAll();
        List<ChartDataResponse> results = new ArrayList<>();

        for (Category cat : categories) {
            long count = counts.getOrDefault(cat.getId(), 0L);
            double percentage = total > 0 ? Math.round((count * 100.0 / total) * 10.0) / 10.0 : 0.0;
            results.add(ChartDataResponse.builder()
                    .key(cat.getCode())
                    .label(cat.getName())
                    .count(count)
                    .percentage(percentage)
                    .build());
        }
        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StaffPerformanceResponse> getReportByStaff(ReportFilterRequest filter) {
        List<Ticket> assignedTickets = ticketRepository.findAssignedTicketsInRange(
                getStartDateTime(filter), getEndDateTime(filter));
        LocalDateTime now = LocalDateTime.now();

        Map<Long, List<Ticket>> ticketsByStaff = assignedTickets.stream()
                .collect(Collectors.groupingBy(t -> t.getAssignedTo().getId()));

        List<User> staffs = userRepository.findByRoleCodeAndOptionalStatus("ROLE_IT_STAFF", null);
        List<StaffPerformanceResponse> results = new ArrayList<>();

        for (User staff : staffs) {
            List<Ticket> staffTickets = ticketsByStaff.getOrDefault(staff.getId(), Collections.emptyList());

            long totalAssigned = staffTickets.size();
            long totalResolved = staffTickets.stream()
                    .filter(t -> t.getStatus() == TicketStatus.RESOLVED || t.getStatus() == TicketStatus.CLOSED)
                    .count();
            long totalClosed = staffTickets.stream()
                    .filter(t -> t.getStatus() == TicketStatus.CLOSED)
                    .count();

            // Tính thời gian xử lý trung bình theo giờ
            List<Ticket> resolvedList = staffTickets.stream()
                    .filter(t -> t.getResolvedAt() != null)
                    .collect(Collectors.toList());

            double avgHours = 0.0;
            if (!resolvedList.isEmpty()) {
                double totalHours = resolvedList.stream()
                        .mapToDouble(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toMinutes() / 60.0)
                        .sum();
                avgHours = Math.round((totalHours / resolvedList.size()) * 10.0) / 10.0;
            }

            // Tính số ticket bị quá hạn SLA
            long slaBreaches = staffTickets.stream()
                    .filter(t -> t.getDueAt() != null)
                    .filter(t -> t.getResolvedAt() != null
                            ? t.getResolvedAt().isAfter(t.getDueAt())
                            : now.isAfter(t.getDueAt()))
                    .count();

            results.add(StaffPerformanceResponse.builder()
                    .staffId(staff.getId())
                    .staffName(staff.getFullName())
                    .staffEmail(staff.getEmail())
                    .totalAssigned(totalAssigned)
                    .totalResolved(totalResolved)
                    .totalClosed(totalClosed)
                    .avgResolutionHours(avgHours)
                    .slaBreaches(slaBreaches)
                    .build());
        }

        return results;
    }

    private <E extends Enum<E>> Map<E, Long> toEnumCountMap(List<Object[]> rows, Class<E> enumClass) {
        Map<E, Long> map = new EnumMap<>(enumClass);
        for (Object[] row : rows) {
            map.put(enumClass.cast(row[0]), ((Number) row[1]).longValue());
        }
        return map;
    }

    private LocalDateTime getStartDateTime(ReportFilterRequest filter) {
        return filter != null && filter.getFromDate() != null ? filter.getFromDate().atStartOfDay() : null;
    }

    private LocalDateTime getEndDateTime(ReportFilterRequest filter) {
        return filter != null && filter.getToDate() != null ? filter.getToDate().atTime(LocalTime.MAX) : null;
    }
}
