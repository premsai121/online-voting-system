<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Results"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<p><a href="${ctx}/voter/dashboard">&larr; Back</a></p>

<section class="card">
    <div class="card-head">
        <h1><c:out value="${election.title}"/></h1>
        <span class="badge badge-CLOSED">FINAL RESULTS</span>
    </div>
    <p class="muted">Total votes: ${election.totalVotes}</p>

    <c:if test="${not empty candidates and election.totalVotes > 0}">
        <c:set var="top" value="${candidates[0].voteCount}"/>
        <c:set var="winners" value="0"/>
        <c:forEach var="c" items="${candidates}">
            <c:if test="${c.voteCount == top}"><c:set var="winners" value="${winners + 1}"/></c:if>
        </c:forEach>
        <div class="alert alert-success">
            <c:choose>
                <c:when test="${winners > 1}">The election ended in a tie.</c:when>
                <c:otherwise>Winner: <strong><c:out value="${candidates[0].name}"/></strong> with ${top} votes.</c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <c:forEach var="c" items="${candidates}">
        <div class="result-row">
            <div class="result-label">
                <span><c:out value="${c.name}"/><c:if test="${not empty c.party}"><span class="muted"> &middot; <c:out value="${c.party}"/></span></c:if></span>
                <span>${c.voteCount}
                    (<fmt:formatNumber value="${election.totalVotes == 0 ? 0 : c.voteCount * 100 / election.totalVotes}" maxFractionDigits="1"/>%)</span>
            </div>
            <div class="bar">
                <div class="bar-fill" style="width: ${election.totalVotes == 0 ? 0 : c.voteCount * 100 / election.totalVotes}%"></div>
            </div>
        </div>
    </c:forEach>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
