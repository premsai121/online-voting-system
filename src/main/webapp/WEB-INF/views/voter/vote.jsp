<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Cast Your Vote"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<p><a href="${ctx}/voter/dashboard">&larr; Back</a></p>

<section class="card">
    <h1><c:out value="${election.title}"/></h1>
    <p class="muted"><c:out value="${election.description}"/></p>

    <div class="alert alert-info">Choose one candidate. You can vote only once and your vote cannot be changed.</div>

    <form method="post" action="${ctx}/voter/vote" class="ballot"
          data-confirm="Submit your vote? This cannot be undone.">
        <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">
        <input type="hidden" name="electionId" value="${election.id}">

        <c:forEach var="c" items="${candidates}">
            <label class="ballot-option">
                <input type="radio" name="candidateId" value="${c.id}" required>
                <span class="ballot-body">
                    <strong><c:out value="${c.name}"/></strong>
                    <c:if test="${not empty c.party}"><span class="muted"> &middot; <c:out value="${c.party}"/></span></c:if>
                    <c:if test="${not empty c.manifesto}"><span class="small muted block"><c:out value="${c.manifesto}"/></span></c:if>
                </span>
            </label>
        </c:forEach>

        <button type="submit" class="btn btn-primary btn-block">Submit vote</button>
    </form>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
