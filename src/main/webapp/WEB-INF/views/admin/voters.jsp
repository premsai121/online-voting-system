<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Manage Voters"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<h1>Voters</h1>

<div class="grid-2 grid-wide-right">
    <section class="card">
        <h2>Add voter</h2>
        <form method="post" action="${ctx}/admin/voters" class="form">
            <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="add">

            <label for="fullName">Full name</label>
            <input type="text" id="fullName" name="fullName" required minlength="2" maxlength="100">

            <label for="email">Email</label>
            <input type="email" id="email" name="email" required maxlength="120">

            <label for="password">Temporary password</label>
            <input type="password" id="password" name="password" required minlength="6" maxlength="100"
                   autocomplete="new-password">

            <button type="submit" class="btn btn-primary">Add voter</button>
        </form>
    </section>

    <section class="card">
        <h2>Registered voters (${voters.size()})</h2>
        <c:choose>
            <c:when test="${empty voters}">
                <p class="muted">No voters have registered yet.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <thead><tr><th>Name</th><th>Email</th><th>Joined</th><th>Status</th><th></th></tr></thead>
                        <tbody>
                        <c:forEach var="v" items="${voters}">
                            <tr>
                                <td><c:out value="${v.fullName}"/></td>
                                <td><c:out value="${v.email}"/></td>
                                <td><fmt:formatDate value="${v.createdAt}" pattern="dd MMM yyyy"/></td>
                                <td>
                                    <span class="badge ${v.active ? 'badge-ACTIVE' : 'badge-CLOSED'}">
                                        ${v.active ? 'Active' : 'Deactivated'}
                                    </span>
                                </td>
                                <td>
                                    <form method="post" action="${ctx}/admin/voters" class="inline">
                                        <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="userId" value="${v.id}">
                                        <input type="hidden" name="action" value="${v.active ? 'deactivate' : 'activate'}">
                                        <button type="submit" class="btn btn-small btn-light">
                                            ${v.active ? 'Deactivate' : 'Activate'}
                                        </button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
