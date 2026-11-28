<%@ taglib prefix="s" uri="/struts-tags" %>
<tr>
	<td><s:property value="id" /></td>
	<td><s:property value="summary" /></td>
    <td><s:property value="assignee" /></td>
    <td><s:select name="status-%{id}" list="statusOptions" value="%{status}" theme="simple"
            data-id="%{id}"
            class="form-select form-select-sm d-inline-block w-auto el-status-change"/>
    </td>
    <td>
        <button class="btn btn-sm btn-link el-edit" data-id="<s:property value="id" />">Edit</button>
        <button class="btn btn-sm btn-link text-danger el-del" data-id="<s:property value="id" />">Delete</button>
    </td>
</tr>