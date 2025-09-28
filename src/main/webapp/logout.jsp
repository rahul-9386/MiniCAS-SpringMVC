<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
 if (session != null) {
 session.invalidate();
 }
%>
<!DOCTYPE html>
<html>
<head>
 <meta charset="UTF-8">
 <title>Logout - MyMiniCAS</title>
 <meta http-equiv="refresh" content="3;URL=index.jsp">
 <style>
 body {
 font-family: Arial, sans-serif;
 display: flex;
 justify-content: center;
 align-items: center;
 height: 100vh;
 margin: 0;
 background: linear-gradient(135deg, #74ebd5, #ACB6E5);
 }
 .message {
 background: #fff;
 padding: 40px 60px;
 border-radius: 12px;
 box-shadow: 0px 6px 18px rgba(0,0,0,0.2);
 text-align: center;
 animation: fadeIn 1s ease-in-out;
 }
 .message h2 {
 color: #28a745;
 margin-bottom: 15px;
 }
 .message p {
 color: #555;
 font-size: 14px;
 margin-bottom: 20px;
 }
 .button {
 display: inline-block;
 padding: 10px 20px;
 background: #007BFF;
 color: #fff;
 text-decoration: none;
 border-radius: 6px;
 transition: background 0.3s ease;
 }
 .button:hover {
 background: #0056b3;
 }
 @keyframes fadeIn {
 from { opacity: 0; transform: translateY(-20px); }
 to { opacity: 1; transform: translateY(0); }
 }
 </style>
</head>
<body>
 <div class="message">
 <h2>✅ Logged Out Successfully!</h2>
 <p>You will be redirected to the login page in 3 seconds...</p>
 <a href="index.jsp" class="button">Go to Login</a>
 </div>
</body>
</html>