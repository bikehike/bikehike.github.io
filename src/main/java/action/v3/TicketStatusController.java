package action.v3;

import java.util.List;

import org.apache.struts2.rest.DefaultHttpHeaders;
import org.apache.struts2.rest.HttpHeaders;

import com.google.common.collect.Lists;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.ModelDriven;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;	

@Slf4j
public class TicketStatusController extends ActionSupport implements ModelDriven<List<String>> {

	@Getter
	private static List<String> statusOptions = Lists.newArrayList("Open", "In-Progress", "Resolved", "Re-opened", "Deployed",
			"Closed");

	// GET /api/tickets/statuses.json
	public HttpHeaders index() {
		return new DefaultHttpHeaders(NONE).disableCaching();
    }

	@Override
	public List<String> getModel() {
		return statusOptions;
	}


}
