<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.myminicas.model.Customer, com.myminicas.model.User" %>
<%
 User u = (User) session.getAttribute("user");
 if (u == null || !"MAKER".equalsIgnoreCase(u.getRole())) {
 response.sendRedirect("index.jsp");
 return;
 }
 Customer customer = (Customer) request.getAttribute("customer");
 if (customer == null) {
 response.sendRedirect("MakerServlet");
 return;
 }
%>
<html>
<head>
 <title>Create Loan Application</title>
 <link rel="stylesheet" type="text/css" href="css/style.css">
</head>
<body>
<div class="container">
 <h2>Create Loan for <%= customer.getFirstName() %> <%= customer.getLastName() %></h2>

 <!-- Show error/success messages -->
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

 <form action="MakerServlet" method="post">
 <input type="hidden" name="action" value="saveLoan"/>
 <input type="hidden" name="customerId" value="<%= customer.getCustomerId() %>"/>

 <label>Loan Amount</label>
 <input type="number" name="amount" step="0.01" required>

 <label>Tenure (Months)</label>
 <input type="number" name="tenure" required>

 <button type="submit">Submit Loan</button>
 </form>

 <br>
 <a href="MakerServlet" class="button">Back to Dashboard</a>
</div>
</body>
</html>