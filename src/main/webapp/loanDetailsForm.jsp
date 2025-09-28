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
 <title>Loan Application Details</title>
 <link rel="stylesheet" type="text/css" href="css/style.css">
</head>
<body>
<div class="container">
 <h2>Loan Details for <%= customer.getFirstName() %> <%= customer.getLastName() %></h2>

 <form action="MakerServlet" method="post">
 <input type="hidden" name="action" value="saveLoanDetails"/>
 <input type="hidden" name="customerId" value="<%= customer.getCustomerId() %>"/>

 <h3>Loan Information</h3>
 <label>Loan Type</label>
 <select id="loanType" name="loanType" required onchange="showHideFields()">
 <option value="">Select a Loan Type</option>
 <option value="HOME_LOAN">Home Loan</option>
 <option value="VEHICLE_LOAN">Consumer Vehicle Loan</option>
 <option value="EDUCATION_LOAN">Education Loan</option>
 </select>

 <label>Loan Amount</label>
 <input type="number" name="amount" step="0.01" required>

 <label>Tenure (Months)</label>
 <input type="number" name="tenure" required>

 <div id="educationSection" style="display:none;">
 <h3>Education Details</h3>
 <label>Highest Education Level</label>
 <select name="educationLevel">
 <option value="">Select Level</option>
 <option value="GRADUATE">Graduate</option>
 <option value="POST_GRADUATE">Post Graduate</option>
 <option value="DOCTORATE">Doctorate</option>
 </select>
 <label>Course Fee</label>
 <input type="number" name="courseFee" step="0.01">
 </div>

 <div id="financialSection" style="display:none;">
 <h3>Financial Information</h3>
 <label>Employment Status</label>
 <select name="employmentStatus">
 <option value="">Select Status</option>
 <option value="EMPLOYED">Employed</option>
 <option value="SELF_EMPLOYED">Self-Employed</option>
 <option value="STUDENT">Student</option>
 </select>
 <label>Monthly Income</label>
 <input type="number" name="monthlyIncome" step="0.01">
 <label>Monthly Debt</label>
 <input type="number" name="monthlyDebt" step="0.01">
 </div>

 <div id="assetSection" style="display:none;">
 <h3>Asset Information</h3>
 <label>Asset Value (e.g., Vehicle/Property)</label>
 <input type="number" name="assetValue" step="0.01">
 </div>

 <button type="submit">Submit Loan Application</button>
 </form>

 <br>
 <a href="MakerServlet" class="button">Back to Dashboard</a>

 <script>
 function showHideFields() {
 var loanType = document.getElementById("loanType").value;
 var educationSection = document.getElementById("educationSection");
 var financialSection = document.getElementById("financialSection");
 var assetSection = document.getElementById("assetSection");

 educationSection.style.display = "none";
 financialSection.style.display = "none";
 assetSection.style.display = "none";

 // Reset fields on hide to avoid submitting empty data
 document.querySelector('#educationSection select').value = '';
 document.querySelector('#educationSection input[name="courseFee"]').value = '';
 document.querySelector('#financialSection select').value = '';
 document.querySelector('#financialSection input[name="monthlyIncome"]').value = '';
 document.querySelector('#financialSection input[name="monthlyDebt"]').value = '';
 document.querySelector('#assetSection input').value = '';

 if (loanType === "EDUCATION_LOAN") {
 educationSection.style.display = "block";
 financialSection.style.display = "block";
 document.querySelector('#financialSection select').value = 'STUDENT';
 } else if (loanType === "HOME_LOAN") {
 financialSection.style.display = "block";
 assetSection.style.display = "block";
 } else if (loanType === "VEHICLE_LOAN") {
 financialSection.style.display = "block";
 assetSection.style.display = "block";
 }
 }
 </script>
</div>
</body>
</html>