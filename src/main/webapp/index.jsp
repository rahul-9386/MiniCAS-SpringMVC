<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
 <title>Login- MyMiniCAS</title>
 <link rel="stylesheet" type="text/css" href="css/style.css">
</head>
<body>
<div class="container">
 <h2>Login</h2>
 <form action="login" method="post">
 <label>Username</label>
 <input type="text" name="username" required>

 <label>Password</label>
 <input type="password" name="password" required>

 <label class="checkbox">
 <input type="checkbox" name="rememberMe"> Keep me signed in
 </label>

 <button type="submit">Login</button>
 </form>

 <!-- Error message block -->
 <c:if test="${not empty requestScope.error}">
 <p class="error">${requestScope.error}</p>
 </c:if>
 <c:if test="${not empty sessionScope.message}">
 <p class="success">${sessionScope.message}</p>
 </c:if>
 <%
 session.removeAttribute("message");
 session.removeAttribute("error");
 %>

 <p><a href="loanStatus" class="button">Check Loan Application Status</a></p>
</div>
</body>
</html>

