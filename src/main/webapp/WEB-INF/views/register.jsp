<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Register"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="auth-card card">
    <h1>Voter registration</h1>
    <p class="muted">Create your account to take part in elections.</p>

    <form method="post" action="${pageContext.request.contextPath}/register" class="form" data-match-passwords>
        <input type="hidden" name="csrf" value="${sessionScope.csrfToken}">

        <label for="fullName">Full name</label>
        <input type="text" id="fullName" name="fullName" required minlength="2" maxlength="100"
               value="<c:out value='${fullName}'/>" autocomplete="name">

        <label for="email">Email</label>
        <input type="email" id="email" name="email" required maxlength="120"
               value="<c:out value='${email}'/>" autocomplete="email">

        <label for="password">Password</label>
        <input type="password" id="password" name="password" required minlength="6" maxlength="100"
               autocomplete="new-password">

        <label for="confirmPassword">Confirm password</label>
        <input type="password" id="confirmPassword" name="confirmPassword" required minlength="6"
               maxlength="100" autocomplete="new-password">

        <button type="submit" class="btn btn-primary btn-block">Register</button>
    </form>

    <p class="center muted">Already registered? <a href="${pageContext.request.contextPath}/login">Log in</a></p>
</section>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
