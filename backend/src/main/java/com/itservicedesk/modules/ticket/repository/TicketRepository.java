package com.itservicedesk.modules.ticket.repository;

import com.itservicedesk.modules.ticket.entity.Ticket;
import com.itservicedesk.modules.ticket.entity.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {

    Optional<Ticket> findByTicketCode(String ticketCode);

    boolean existsByTicketCode(String ticketCode);

    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT t FROM Ticket t LEFT JOIN FETCH t.assignedTo WHERE t.status NOT IN :completedStatuses AND t.dueAt IS NOT NULL AND t.dueAt < :deadline")
    List<Ticket> findActiveTicketsDueBefore(
            @Param("completedStatuses") Collection<TicketStatus> completedStatuses,
            @Param("deadline") LocalDateTime deadline);

    @Query("SELECT t.status, COUNT(t) FROM Ticket t WHERE (:start IS NULL OR t.createdAt >= :start) AND (:end IS NULL OR t.createdAt <= :end) GROUP BY t.status")
    List<Object[]> countByStatusInRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT t.priority, COUNT(t) FROM Ticket t WHERE (:start IS NULL OR t.createdAt >= :start) AND (:end IS NULL OR t.createdAt <= :end) GROUP BY t.priority")
    List<Object[]> countByPriorityInRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT t.category.id, COUNT(t) FROM Ticket t WHERE (:start IS NULL OR t.createdAt >= :start) AND (:end IS NULL OR t.createdAt <= :end) GROUP BY t.category.id")
    List<Object[]> countByCategoryInRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status NOT IN :completedStatuses AND t.dueAt IS NOT NULL AND t.dueAt < :now AND (:start IS NULL OR t.createdAt >= :start) AND (:end IS NULL OR t.createdAt <= :end)")
    long countOverdueInRange(
            @Param("completedStatuses") Collection<TicketStatus> completedStatuses,
            @Param("now") LocalDateTime now,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.resolvedAt IS NOT NULL AND (:start IS NULL OR t.createdAt >= :start) AND (:end IS NULL OR t.createdAt <= :end)")
    long countResolvedInRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.resolvedAt IS NOT NULL AND t.resolvedAt <= t.dueAt AND (:start IS NULL OR t.createdAt >= :start) AND (:end IS NULL OR t.createdAt <= :end)")
    long countOnTimeResolvedInRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT t FROM Ticket t JOIN FETCH t.assignedTo WHERE t.assignedTo IS NOT NULL AND (:start IS NULL OR t.createdAt >= :start) AND (:end IS NULL OR t.createdAt <= :end)")
    List<Ticket> findAssignedTicketsInRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
