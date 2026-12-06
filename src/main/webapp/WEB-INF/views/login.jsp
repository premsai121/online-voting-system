<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Login"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="auth-card card">
    <h1>Welcome back</h1>
    <p class="muted">Log in to vote or manage elections.</p>

    <form method="post" action="${pageContext.request.contextPath}/login" class="form">
        <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">

        <label for="email">Email</label>
        <input type="email" id="email" name="email" required maxlength="120"
               value="<c:out value='${email}'/>" autocomplete="username" autofocus>

        <label for="password">Password</label>
        <input type="password" id="password" name="password" required autocomplete="current-password">

        <button type="submit" class="btn btn-primary btn-block">Log in</button>
    </form>

    <p class="center muted">New voter? <a href="${pageContext.request.contextPath}/register">Create an account</a></p>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
