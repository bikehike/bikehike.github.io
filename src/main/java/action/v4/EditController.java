package action.v4;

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
	private List<String> statusOptions = ImmutableList.of("Open", "In-Progress", "Resolved", "Re-opened", "Deployed",
			"Closed");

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
			String actionName = ActionContext.getContext().getActionInvocation().getProxy().getActionName();

			log.info("method={} id={} actionName={} ticket={}", method, id, actionName, ticket);

			if ("GET".equals(method) && id == null) {
				return "success";
			} else if ("POST".equals(method) && id == null) {
				log.debug("add ticket POST id not required");
			} else {
				validateId();
			}

			switch (method) {

			case "GET":
				break;

			case "POST":
				Ticket posted;
				log.info("actionName={} request-status={}", actionName, request.getParameter("status"));
				if (actionName.startsWith("save-status")) {
					ticket.setStatus(status);
					posted = ticket;
					service.updateTicket(id, posted);
				} else {
					posted = new Ticket();
					updateTicket(posted);
					result = "redirect";
					if (id == null) {
						service.createTicket(posted);
					} else {
						service.updateTicket(id, posted);
					}
				}
				break;

			case "PATCH":
				log.info("actionName={} request-status={}", actionName, request.getParameter("status"));
				ticket.setStatus(status);
				service.updateTicket(id, ticket);
				break;

			case "DELETE":
				service.deleteTicket(id);
				result = "success-ajax";
				break;

			default:
				return "error";
			}

		} catch (Exception e) {
			log.error("{}", e.getMessage(), e);
			return "error";
		}

		log.info("result={} ticket={}", result, ticket);

		return result;
	}

	private void validateId() throws Exception {
		// validate id
		if (id == null || id <= 0) {
			throw new IllegalArgumentException("id is required");
		}

		loadTicket(id);

		log.info("loaded ticket={}", ticket);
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

	@Override
	public void setServletRequest(HttpServletRequest request) {
		this.request = request;
	}

}
