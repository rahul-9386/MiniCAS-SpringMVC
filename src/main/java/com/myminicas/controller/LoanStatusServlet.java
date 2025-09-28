package com.myminicas.controller;

import com.myminicas.model.LoanApplication;
import com.myminicas.service.LoanStatusService;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public class LoanStatusServlet extends HttpServlet {
    private LoanStatusService loanStatusService = new LoanStatusService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Just show status check form
        RequestDispatcher rd = request.getRequestDispatcher("statusCheck.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String loanNumber = request.getParameter("loanNumber");

        if (loanNumber == null || loanNumber.trim().isEmpty()) {
            request.setAttribute("error", "Application Id is mandatory");
            request.getRequestDispatcher("statusCheck.jsp").forward(request, response);
            return;
        }

        LoanApplication loan = loanStatusService.getLoanByNumber(loanNumber.trim());

        if (loan == null) {
            request.setAttribute("error", "Application Number is invalid/not available");
        } else {
            request.setAttribute("loan", loan);
        }

        request.getRequestDispatcher("statusCheck.jsp").forward(request, response);
    }
}

