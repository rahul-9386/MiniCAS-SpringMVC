package com.myminicas.controller;

import com.myminicas.model.User;
import com.myminicas.service.LoginService;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public class LoginServlet extends HttpServlet {

    private LoginService loginService = new LoginService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String rememberMe = request.getParameter("rememberMe");
        System.out.println("Username "+username+"password "+password);

        User user = loginService.validateUser(username, password);
        System.out.println(user);

        if (user != null) {
            // Store user in session
            HttpSession session = request.getSession();
            session.setAttribute("user", user);

            // Handle "remember me" with cookie
            if (rememberMe != null) {
                Cookie cookie = new Cookie("username", username);
                cookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
                response.addCookie(cookie);
            }

            // Redirect based on role
            if ("MAKER".equalsIgnoreCase(user.getRole())) {
                response.sendRedirect("MakerServlet");
            } else if ("CHECKER".equalsIgnoreCase(user.getRole())) {
                response.sendRedirect("CheckerServlet");
            } else {
                request.setAttribute("error", "Invalid role assigned.");
                request.getRequestDispatcher("index.jsp").forward(request, response);
            }

        } else {
            request.setAttribute("error", "Invalid username or password");
            request.getRequestDispatcher("index.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("index.jsp");
    }
}