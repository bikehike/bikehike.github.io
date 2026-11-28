package action.ui;

import com.google.common.collect.ImmutableList;
import com.opensymphony.xwork2.ActionSupport;
import dao.Database;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import model.Ticket;
import org.apache.struts2.interceptor.ServletRequestAware;
import org.apache.struts2.interceptor.ServletResponseAware;
import service.TicketServiceSpring;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Slf4j
public class IndexController extends ActionSupport
        implements ServletRequestAware, ServletResponseAware {

    private HttpServletRequest request;
    private HttpServletResponse response;

    @Getter
    @Setter
    private List<Ticket> tickets;

    @Getter
    @Setter
    private List<String> statusOptions = ImmutableList.of("Open", "In-Progress", "Resolved", "Re-opened", "Deployed", "Closed");

    @Setter
    private TicketServiceSpring service;

    public IndexController(TicketServiceSpring service) {
        this.service = service;
    }


    @Override
    public String execute() {

        log.info("execute");

        try {
            request.setCharacterEncoding("UTF-8");

            initializeDatabase();

            String method = request.getMethod();
            switch (method) {

                case "GET":
                    loadTickets();
                    Collections.sort(tickets, Comparator.comparing(Ticket::getId));
                    break;

                default:
                    return "error";
            }

        } catch (Exception e) {
            log.error("{}",e.getMessage(),e);
            return "error";
        }

        log.info("tickets={}",tickets);

        return "success";
    }

    protected void initializeDatabase() {
        Database.initialize();
    }

    private void loadTickets() throws Exception {
        tickets = service.getTickets();
    }

    @Override
    public void setServletRequest(HttpServletRequest request) {
        this.request = request;
    }

    @Override
    public void setServletResponse(HttpServletResponse response) {
        this.response = response;
    }
}
