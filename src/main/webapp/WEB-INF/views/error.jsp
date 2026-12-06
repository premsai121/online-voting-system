<%@ page isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Error"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="card center">
    <h1><c:out value="${requestScope['jakarta.servlet.error.status_code']}"/></h1>
    <c:choose>
        <c:when test="${requestScope['jakarta.servlet.error.status_code'] == 403}">
            <p><c:out value="${empty requestScope['jakarta.servlet.error.message']
                    ? 'You do not have permission to view this page.'
                    : requestScope['jakarta.servlet.error.message']}"/></p>
        </c:when>
        <c:when test="${requestScope['jakarta.servlet.error.status_code'] == 404}">
            <p>The page you are looking for does not exist.</p>
        </c:when>
        <c:otherwise>
            <p>Something went wrong. Please try again in a moment.</p>
        </c:otherwise>
    </c:choose>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/login">Go to home</a>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
