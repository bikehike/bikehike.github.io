<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ include file="/WEB-INF/jsp/head.jsp" %>
<%-- using ModelDriven<Ticket> so can use unqualified variable names --%>
<s:url var="contextUrl" value="/"/>
<form id="el-form" class="p-3 mb-3" data-edit-id="<s:property value="id" />" 
        method="POST" action="<s:property value="id" />">
    <div class="mb-2">
        <label for="el-summary" class="form-label"><strong>Summary</strong></label>
        <input id="el-summary" name="summary" class="form-control" maxlength="50" required
                value="<s:property value="ticket.summary" />">
    </div>
    <div class="mb-3">
        <label for="assignee" class="form-label"><strong>Assignee</strong></label>
        <s:select name="assignee" list="assigneeOptions" value="%{ticket.assignee}" theme="simple"
                    class="form-select form-select-sm d-inline-block w-auto el-status-change"/>
    </div>
    <div class="mb-3">
        <label for="status" class="form-label"><strong>Status</strong></label>
        <s:select name="status" list="statusOptions" value="%{ticket.status}" theme="simple"
                    class="form-select form-select-sm d-inline-block w-auto el-status-change"/>
    </div>
    <button type="submit" id="el-save-btn" class="btn btn-success me-2">Save</button>
    <button type="button" id="el-cancel-btn" class="btn btn-light">Cancel</button>
</form>

<script>
	const contextUrl = '<s:property value="#contextUrl"/>';
    function saveTicket(ticket) {
        $.ajax({
            url: `${contextUrl}edit-ticket/` + encodeURIComponent(id),
            method: 'PUT',
            success: (response) => {
              // Save the item from the UI or redirect
              console.log('Saved:', response);
              window.location.href = contextUrl;
            },
            error: (xhr, status, err) => {
              console.error('Saved failed:', xhr.status, err);
            }
          });
    }

    $('#el-cancel-btn').off('click').on('click', (e) => {
        if (e) e.preventDefault();
		window.location.href = contextUrl;
    });
</script>
<s:debug />