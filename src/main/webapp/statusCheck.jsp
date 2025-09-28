<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.myminicas.model.LoanApplication" %>
<html>
<head>
 <title>Loan Status</title>
 <link rel="stylesheet" type="text/css" href="css/style.css">
</head>
<body>
<div class="container">
 <h2>Check Loan Application Status</h2>

 <form action="loanStatus" method="post">
 <label>Enter Loan Application Number</label>
 <input type="text" name="loanNumber" required>
 <input type="submit" value="Check Status">
 </form>

 <% if (request.getAttribute("error") != null) { %>
 <p class="error"><%= request.getAttribute("error") %></p>
 <% } %>

 <%
 LoanApplication loan = (LoanApplication) request.getAttribute("loan");
 if (loan != null) {
 %>
 <h3>Application Details</h3>
 <p><b>Application Number:</b> <%= loan.getLoanNumber() %></p>
 <p><b>Customer ID:</b> <%= loan.getCustomerId() %></p>
 <p><b>Amount:</b> <%= loan.getAmount() %></p>
 <p><b>Tenure:</b> <%= loan.getTenureMonths() %> months</p>
 <p><b>Status:</b> <%= loan.getStatus() %></p>
 <p><b>Message:</b> <%= loan.getFinalResultMsg() %></p>
 <% } %>

 <a href="index.jsp" class="button">Back to Login</a>
</div>
</body>
</html>