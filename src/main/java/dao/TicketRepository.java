package dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import model.Ticket;

public interface TicketRepository
        extends JpaRepository<Ticket, Long> {

    List<Ticket> findByStatus(String status);

    List<Ticket> findByAssignee(String assignee);

    List<Ticket> findByStatusAndAssignee(
            String status,
            String assignee
    );
}