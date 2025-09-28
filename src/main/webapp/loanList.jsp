<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="com.myminicas.model.User" %>
<%
 User u = (User) session.getAttribute("user");
 if (u == null) {
 response.sendRedirect("index.jsp");
 return;
 }
%>
<html>
<head>
 <title>Loan Dashboard</title>
 <link rel="stylesheet" type="text/css" href="css/style.css">
 <style>
 /* Styles for the modal */
 .modal {
 display: none;
 position: fixed;
 z-index: 1;
 left: 0;
 top: 0;
 width: 100%;
 height: 100%;
 overflow: auto;
 background-color: rgb(0,0,0);
 background-color: rgba(0,0,0,0.4);
 }
 .modal-content {
 background-color: #fefefe;
 margin: 15% auto;
 padding: 20px;
 border: 1px solid #888;
 width: 80%;
 max-width: 600px;
 border-radius: 8px;
 }
 .close {
 color: #aaa;
 float: right;
 font-size: 28px;
 font-weight: bold;
 }
 .close:hover, .close:focus {
 color: black;
 text-decoration: none;
 cursor: pointer;
 }
 </style>
</head>
<body>
<div class="container">
 <h2>Welcome, <%= u.getUsername() %> (<%= u.getRole() %>)</h2>

 <c:if test="${not empty sessionScope.message}">
 <p class="success">${sessionScope.message}</p>
 </c:if>
 <c:if test="${not empty sessionScope.error}">
 <p class="error">${sessionScope.error}</p>
 </c:if>
 <%
 session.removeAttribute("message");
 session.removeAttribute("error");
 %>

 <% if ("MAKER".equalsIgnoreCase(u.getRole())) { %>
 <form action="MakerServlet" method="post">
 <input type="hidden" name="action" value="createCustomer"/>
 <button type="submit">Register New Customer</button>
 </form>
 <% } %>

 <h3>Loan Applications</h3>
 <table>
 <tr>
 <th>Loan Number</th>
 <th>Customer ID</th>
 <th>Amount</th>
 <th>Tenure</th>
 <th>Status</th>
 <th>Actions</th>
 </tr>
 <c:forEach var="loan" items="${loans}">
 <tr>
 <td>${loan.loanNumber}</td>
 <td>${loan.customerId}</td>
 <td>${loan.amount}</td>
 <td>${loan.tenureMonths}</td>
 <td>${loan.status}</td>
 <td id="actions-${loan.loanId}">
 <% if ("CHECKER".equalsIgnoreCase(u.getRole())) { %>
 <button onclick="checkStatus(${loan.loanId})">Status</button>
 <form action="CheckerServlet" method="post" style="display:inline;">
 <input type="hidden" name="action" value="approve"/>
 <input type="hidden" name="loanId" value="${loan.loanId}"/>
 <button type="submit" class="approve-btn" disabled>Approve</button>
 </form>
 <form action="CheckerServlet" method="post" style="display:inline;">
 <input type="hidden" name="action" value="reject"/>
 <input type="hidden" name="loanId" value="${loan.loanId}"/>
 <button type="submit" class="reject-btn" disabled>Reject</button>
 </form>
 <% } else if ("MAKER".equalsIgnoreCase(u.getRole())) { %>
 <form action="MakerServlet" method="post" style="display:inline;">
 <input type="hidden" name="action" value="delete"/>
 <input type="hidden" name="loanId" value="${loan.loanId}"/>
 <button type="submit">Delete</button>
 </form>
 <% } %>
 </td>
 </tr>
 </c:forEach>
 </table>
 <br>
 <a href="logout.jsp" class="button">Logout</a>
</div>

<div id="statusModal" class="modal">
 <div class="modal-content">
 <span class="close" onclick="closeModal()">&times;</span>
 <div id="modalContentBody"></div>
 <button onclick="enableButtons()">OK</button>
 </div>
</div>

<script>
 var currentLoanId = null;

 function checkStatus(loanId) {
 currentLoanId = loanId;
 var modal = document.getElementById("statusModal");
 var modalContent = document.getElementById("modalContentBody");
 modalContent.innerHTML = "Loading...";

 var xhr = new XMLHttpRequest();
 xhr.open("GET", "CheckerServlet?action=checkStatus&loanId=" + loanId, true);
 xhr.onload = function () {
 if (xhr.status === 200) {
 modalContent.innerHTML = xhr.responseText;
 modal.style.display = "block";
 } else {
 modalContent.innerHTML = "Error loading status.";
 }
 };
 xhr.send();
 }

 function enableButtons() {
 var actionsDiv = document.getElementById("actions-" + currentLoanId);
 var approveBtn = actionsDiv.querySelector(".approve-btn");
 var rejectBtn = actionsDiv.querySelector(".reject-btn");

 if (approveBtn) approveBtn.disabled = false;
 if (rejectBtn) rejectBtn.disabled = false;

 closeModal();
 }

 function closeModal() {
 var modal = document.getElementById("statusModal");
 modal.style.display = "none";
 }

 window.onclick = function(event) {
 var modal = document.getElementById("statusModal");
 if (event.target === modal) {
 closeModal();
 }
 }
</script>
</body>
</html>

