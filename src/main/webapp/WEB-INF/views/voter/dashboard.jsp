<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My Elections"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<h1>My elections</h1>
<p class="muted">You can vote once in each active election. Results appear here when an election closes.</p>

<c:choose>
    <c:when test="${empty elections}">
        <section class="card center">
            <p>There are no open elections right now. Please check back later.</p>
        </section>
    </c:when>
    <c:otherwise>
        <div class="election-grid">
            <c:forEach var="e" items="${elections}">
                <article class="card election-card">
                    <div class="card-head">
                        <h2><c:out value="${e.title}"/></h2>
                        <span class="badge badge-${e.status}">${e.status}</span>
                    </div>
                    <p class="muted"><c:out value="${e.description}"/></p>
                    <p class="small muted">${e.candidateCount} candidates</p>

                    <c:choose>
                        <c:when test="${e.active and e.voted}">
                            <span class="badge badge-voted">&#10003; You have voted</span>
                        </c:when>
                        <c:when test="${e.active}">
                            <a class="btn btn-primary" href="${ctx}/voter/vote?electionId=${e.id}">Vote now</a>
                        </c:when>
                        <c:otherwise>
                            <a class="btn" href="${ctx}/voter/results?electionId=${e.id}">View results</a>
                            <c:if test="${e.voted}"><span class="small muted"> You took part</span></c:if>
                        </c:otherwise>
                    </c:choose>
                </article>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
