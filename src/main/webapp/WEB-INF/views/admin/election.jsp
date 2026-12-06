<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Manage Election"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<p><a href="${ctx}/admin/dashboard">&larr; All elections</a></p>

<section class="card">
    <div class="card-head">
        <div>
            <h1><c:out value="${election.title}"/></h1>
            <p class="muted"><c:out value="${election.description}"/></p>
        </div>
        <span class="badge badge-${election.status} badge-large">${election.status}</span>
    </div>

    <div class="actions">
        <c:if test="${election.upcoming}">
            <form method="post" action="${ctx}/admin/election" class="inline"
                  data-confirm="Start this election? Candidates can no longer be changed after it starts.">
                <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="start">
                <input type="hidden" name="id" value="${election.id}">
                <button type="submit" class="btn btn-success">Start election</button>
            </form>
        </c:if>
        <c:if test="${election.active}">
            <form method="post" action="${ctx}/admin/election" class="inline"
                  data-confirm="Close this election? Voting stops and results are published.">
                <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="close">
                <input type="hidden" name="id" value="${election.id}">
                <button type="submit" class="btn btn-warning">Close election</button>
            </form>
        </c:if>
        <c:if test="${not election.active}">
            <form method="post" action="${ctx}/admin/election" class="inline"
                  data-confirm="Delete this election and all its votes? This cannot be undone.">
                <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="${election.id}">
                <button type="submit" class="btn btn-danger">Delete</button>
            </form>
        </c:if>
    </div>
</section>

<div class="grid-2">
    <section class="card">
        <h2>Candidates</h2>
        <c:choose>
            <c:when test="${empty candidates}">
                <p class="muted">No candidates yet.</p>
            </c:when>
            <c:otherwise>
                <ul class="candidate-list">
                    <c:forEach var="c" items="${candidates}">
                        <li>
                            <div>
                                <strong><c:out value="${c.name}"/></strong>
                                <c:if test="${not empty c.party}"><span class="muted"> &middot; <c:out value="${c.party}"/></span></c:if>
                                <c:if test="${not empty c.manifesto}"><p class="small muted"><c:out value="${c.manifesto}"/></p></c:if>
                            </div>
                            <c:if test="${election.upcoming}">
                                <form method="post" action="${ctx}/admin/candidates" class="inline"
                                      data-confirm="Remove this candidate?">
                                    <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="electionId" value="${election.id}">
                                    <input type="hidden" name="candidateId" value="${c.id}">
                                    <button type="submit" class="btn btn-small btn-light">Remove</button>
                                </form>
                            </c:if>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>

        <c:if test="${election.upcoming}">
            <h3>Add candidate</h3>
            <form method="post" action="${ctx}/admin/candidates" class="form">
                <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="add">
                <input type="hidden" name="electionId" value="${election.id}">

                <label for="name">Name</label>
                <input type="text" id="name" name="name" required maxlength="100">

                <label for="party">Party / group (optional)</label>
                <input type="text" id="party" name="party" maxlength="100">

                <label for="manifesto">Manifesto (optional)</label>
                <textarea id="manifesto" name="manifesto" rows="2" maxlength="1000"></textarea>

                <button type="submit" class="btn btn-primary">Add candidate</button>
            </form>
        </c:if>
    </section>

    <section class="card">
        <div class="card-head">
            <h2>Results</h2>
            <c:if test="${election.active}"><span class="live-dot" title="Updates automatically">LIVE</span></c:if>
        </div>
        <p class="muted small" id="tally-summary">Total votes: ${election.totalVotes}</p>

        <%-- Rendered on the server first; app.js then refreshes it every few seconds while ACTIVE --%>
        <div id="live-results"
             data-api="${ctx}/admin/api/results?electionId=${election.id}"
             data-live="${election.active}">
            <c:forEach var="c" items="${candidates}">
                <div class="result-row">
                    <div class="result-label">
                        <span><c:out value="${c.name}"/></span>
                        <span>${c.voteCount}</span>
                    </div>
                    <div class="bar">
                        <div class="bar-fill" style="width: ${election.totalVotes == 0 ? 0 : c.voteCount * 100 / election.totalVotes}%"></div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </section>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
