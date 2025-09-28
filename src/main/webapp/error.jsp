<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page isErrorPage="true" %>
<html>
<head>
 <title>Error</title>
 <link rel="stylesheet" type="text/css" href="css/style.css">
</head>
<body>
<div class="container">
 <h2 class="error">Something went wrong!</h2>

 <p class="error">
 <%
 // show detailed message if available
 String errMsg = (String) request.getAttribute("error");
 if (errMsg != null) {
 out.print(errMsg);
 } else if (exception != null) {
 out.print(exception.getMessage());
 } else {
 out.print("An unexpected error occurred. Please try again.");
 }
 %>
 </p>

 <br>
 <a href="index.jsp" class="button">Go to Login</a>
</div>
</body>
</html>

