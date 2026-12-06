<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Dashboard"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<h1>Admin dashboard</h1>

<div class="stats">
    <div class="stat card"><span class="stat-value">${elections.size()}</span><span class="stat-label">Elections</span></div>
    <div class="stat card"><span class="stat-value">${activeCount}</span><span class="stat-label">Active now</span></div>
    <div class="stat card"><span class="stat-value">${voterCount}</span><span class="stat-label">Active voters</span></div>
    <div class="stat card"><span class="stat-value">${totalVotes}</span><span class="stat-label">Votes cast</span></div>
</div>

<div class="grid-2">
    <section class="card">
        <h2>Create election</h2>
        <form method="post" action="${pageContext.request.contextPath}/admin/election" class="form">
            <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="create">

            <label for="title">Title</label>
            <input type="text" id="title" name="title" required maxlength="150"
                   placeholder="e.g. Student Council President 2026">

            <label for="description">Description</label>
            <textarea id="description" name="description" rows="3" maxlength="1000"
                      placeholder="What is this election for?"></textarea>

            <button type="submit" class="btn btn-primary">Create election</button>
        </form>
    </section>

    <section class="card">
        <h2>How it works</h2>
        <ol class="steps">
            <li>Create an election. It starts as <span class="badge badge-UPCOMING">UPCOMING</span>.</li>
            <li>Add at least two candidates.</li>
            <li>Start it. It becomes <span class="badge badge-ACTIVE">ACTIVE</span> and voters can vote once each.</li>
            <li>Watch the live tally, then close it. Results are published to voters.</li>
        </ol>
    </section>
</div>

<section class="card">
    <h2>All elections</h2>
    <c:choose>
        <c:when test="${empty elections}">
            <p class="muted">No elections yet. Create your first one above.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                    <tr><th>Title</th><th>Status</th><th>Candidates</th><th>Votes</th><th>Created</th><th></th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="e" items="${elections}">
                        <tr>
                            <td><c:out value="${e.title}"/></td>
                            <td><span class="badge badge-${e.status}">${e.status}</span></td>
                            <td>${e.candidateCount}</td>
                            <td>${e.totalVotes}</td>
                            <td><fmt:formatDate value="${e.createdAt}" pattern="dd MMM yyyy"/></td>
                            <td><a class="btn btn-small" href="${pageContext.request.contextPath}/admin/election?id=${e.id}">Manage</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
