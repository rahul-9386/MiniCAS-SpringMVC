<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
 <title>Register New Customer</title>
 <link rel="stylesheet" type="text/css" href="css/style.css">
</head>
<body>
<div class="container">
 <h2>Register New Customer</h2>

 <!--  Show error/success messages -->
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
 <input type="hidden" name="action" value="saveCustomer"/>

 <label>First Name</label>
 <input type="text" name="firstName" required/>

 <label>Last Name</label>
 <input type="text" name="lastName" required/>

 <label>Date of Birth</label>
 <input type="date" name="dob" required/>

 <label>Email</label>
 <input type="email" name="email" required/>

 <label>Phone</label>
 <input type="text" name="phone" required/>

 <label>Address</label>
 <textarea name="address" rows="3"></textarea>

 <button type="submit">Save Customer</button>
 </form>

 <p><a href="MakerServlet" class="button">Back to Dashboard</a></p>
</div>
</body>
</html>

