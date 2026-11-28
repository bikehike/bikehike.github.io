package action.ui;

import com.google.common.collect.ImmutableList;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;
import dao.Database;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import model.Ticket;
import org.apache.struts2.interceptor.ServletRequestAware;
import service.TicketServiceSpring;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Slf4j
public class EditController extends ActionSupport implements ServletRequestAware {

    private HttpServletRequest request;

    @Getter
    @Setter
    private Ticket ticket;

    @Getter
    @Setter
    private Ticket updated = new Ticket();

    @Getter
    @Setter
    private Long id;

    @Getter
    @Setter
    private String status;

    @Getter
    @Setter
    private List<String> statusOptions = ImmutableList.of("Open", "In-Progress", "Resolved", "Re-opened", "Deployed", "Closed");

    @Getter
    @Setter
    private List<String> assigneeOptions = ImmutableList.of("Robert", "Scott", "John", "Sandy", "Brian", "Billy");

    @Setter
    private TicketServiceSpring service;

    public EditController(TicketServiceSpring service) {
        this.service = service;
    }


    @Override
    public String execute() {

        log.info("execute");
        
        String result = "success";

        try {
            request.setCharacterEncoding("UTF-8");

            initializeDatabase();

            String method = request.getMethod();

            log.info("method={} id={} ticket={}", method, id, ticket);

            if (id == null || id <= 0) {
                throw new IllegalArgumentException("id is required");
            }

            loadTicket(id);

            log.info("method={} ticket={}", method, ticket);

            switch (method) {

                case "GET":
                    break;

                case "POST":
                	Ticket posted;
                    String actionName = ActionContext.getContext().getActionInvocation().getProxy().getActionName();
                    log.info("actionName={} request-status={}",actionName, request.getParameter("status"));
                    if (actionName.startsWith("save-status")) {
                        ticket.setStatus(status);
                        posted = ticket;
                    } else {                    	
                        posted = new Ticket();
                        updateTicket(posted);
                        result = "redirect";
                    }
                    service.updateTicket(id, posted);
                    break;

                case "DELETE":
                    service.deleteTicket(id);
                    break;

                default:
                    return "error";
            }

        } catch (Exception e) {
            log.error("{}",e.getMessage(),e);
            return "error";
        }

        log.info("ticket={}",ticket);

        return result;
    }

    private void updateTicket(Ticket updated) {
        String summary = request.getParameter("summary");
        if (summary != null && !summary.equals(updated.getSummary())) {
            log.info("summary changed");
            updated.setSummary(summary);
        }
        String assignee = request.getParameter("assignee");
        if (assignee != null && !assignee.equals(updated.getAssignee())) {
            log.info("assignee changed");
            updated.setAssignee(assignee);
        }
        String status = request.getParameter("status");
        if (status != null && !status.equals(updated.getStatus())) {
            log.info("status changed");
            updated.setStatus(status);
        }
    }

    protected void initializeDatabase() {
        Database.initialize();
    }

    private void loadTicket(long id) throws Exception {
        log.info("loadTicket b4 ticket={}", ticket);
        ticket = service.getTicket(id);
    }

    private Long extractId() {

        String path = request.getRequestURI();

        if (path == null) {
            return null;
        }

        String[] parts = path.split("/");

        String last = parts[parts.length - 1];

        if ("tickets".equals(last) || last.isEmpty()) {
            return null;
        }

        try {
            long id = Long.parseLong(last);

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "Ticket ID must be positive"
                );
            }

            return id;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid ticket ID"
            );
        }
    }

    @Override
    public void setServletRequest(HttpServletRequest request) {
        this.request = request;
    }


}
