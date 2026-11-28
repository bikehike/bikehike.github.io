<%@ taglib prefix="s" uri="/struts-tags" %>
<%@ include file="/WEB-INF/jsp/head.jsp" %>
<button class="btn btn-primary mb-3" id="el-add-btn">Add Ticket</button>
<table id="el-table" class="table align-middle">
    <thead><tr><th>ID</th><th>Summary</th><th>Assignee</th><th>Status</th><th>Actions</th></tr></thead>
    <tbody id="el-tbody">
        <s:iterator value="tickets" status="rowStatus">
            <s:include value="/WEB-INF/jsp/row.jsp" />
        </s:iterator>
    </tbody>
</table>

<s:include value="/WEB-INF/jsp/globalConfirmDelete.jsp" />

<s:url var="contextUrl" value="/"/>
<script>
	const contextUrl = '<s:property value="#contextUrl"/>';
	
    function deleteTicket(id) {
        $.ajax({
            url: `${contextUrl}api/v4/ticket/` + encodeURIComponent(id),
            method: 'DELETE',
            success: (response) => {
              // Remove the item from the UI or redirect
              console.log('Deleted:', response);
			  window.location.href=contextUrl;
            },
            error: (xhr, status, err) => {
              console.error('Delete failed:', xhr.status, err);
            }
          });
    }
 
    function saveStatus(id, status) {
        $.ajax({
            url: `${contextUrl}api/v4/ticket/` + encodeURIComponent(id) + '/status/' + encodeURIComponent(status),
            method: 'PATCH',
            success: (response) => {
              // Remove the item from the UI or redirect
              console.log('Patched:', response);
              window.location.href=contextUrl;
            },
            error: (xhr, status, err) => {
              console.error('Patched failed:', xhr.status, err);
            }
          });
    }

    $('#el-add-btn').off('click').on('click', (e) => {
        if (e) e.preventDefault();
        window.location.href = '${contextUrl}api/v4/ticket';
    });

    $('.el-edit').off('click').on('click', (e) => {
        if (e) e.preventDefault();
        const id = $(e.currentTarget).data('id');
        window.location.href = '${contextUrl}api/v4/ticket/' + encodeURIComponent(id);
    });

    $('.el-status-change').off('change').on('change', (e) => {
        if (e) e.preventDefault();
        const id = $(e.currentTarget).data('id');
        saveStatus(id, e.currentTarget.value);
    });

    $('.el-del').off('click').on('click', (e) => {
        const id = $(e.currentTarget).data('id');
        const modal = new bootstrap.Modal('#deleteModal');
        $('#globalConfirmDelete').off('click').on('click', () => {
            modal.hide();
            deleteTicket(id);
        });
        modal.show();
    });
</script>
<%@ include file="/WEB-INF/jsp/footer.jsp" %>