package com.myminicas.controller;

import com.myminicas.model.LoanApplication;
import com.myminicas.model.User;
import com.myminicas.service.CheckerService;
import org.example.exceptions.LoanNotApprovedException;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public  class CheckerServlet extends HttpServlet {
    private CheckerService checkerService = new CheckerService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || !"CHECKER".equalsIgnoreCase(user.getRole())) {
            response.sendRedirect("index.jsp");
            return;
        }

        String action = request.getParameter("action");
        if("checkStatus".equalsIgnoreCase(action)) {
            int loanId = Integer.parseInt(request.getParameter("loanId"));
            LoanApplication loan = checkerService.getLoanById(loanId);
            String report = checkerService.getEligibilityReport(loan);

            response.setContentType("text/html");
            response.getWriter().write(report);
            return;
        }

        request.setAttribute("loans", checkerService.getPendingLoans());
        RequestDispatcher rd = request.getRequestDispatcher("loanList.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {


        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        String loanIdParam=request.getParameter("loanId");
        System.out.println("Rececived loan id "+loanIdParam);

        if (user == null || !"CHECKER".equalsIgnoreCase(user.getRole())) {
            response.sendRedirect("index.jsp");
            return;
        }

        int loanId = Integer.parseInt(request.getParameter("loanId"));
        LoanApplication loan = checkerService.getLoanById(loanId);

        if (loan == null) {
            session.setAttribute("error", "Loan not found in DB.");
            response.sendRedirect("CheckerServlet");
            return;
        }

        try {
            String action = request.getParameter("action");
            if ("approve".equalsIgnoreCase(action)) {
                boolean approved = checkerService.processLoanApproval(loan);
                if (approved) {
                    session.setAttribute("message", "Loan " + loan.getLoanNumber() + " approved.");
                }
            } else if ("reject".equalsIgnoreCase(action)) {
                String reason = request.getParameter("rejectionReason");
                checkerService.rejectLoan(loan, reason);
                session.setAttribute("message", "Loan " + loan.getLoanNumber() + " rejected.");
            }

        } catch (LoanNotApprovedException ex) {
            // This is the correct logic to catch the exception and save the rejection reason
            checkerService.rejectLoan(loan, ex.getMessage());
            session.setAttribute("message", "Loan " + loan.getLoanNumber() + " was rejected. Reason: " + ex.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "Something went wrong: " + e.getMessage());
        }

        response.sendRedirect("CheckerServlet");
    }
}


