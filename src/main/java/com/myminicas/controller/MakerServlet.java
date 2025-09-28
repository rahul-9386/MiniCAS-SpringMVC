package com.myminicas.controller;

import com.myminicas.model.Customer;
import com.myminicas.model.LoanApplication;
import com.myminicas.model.User;
import com.myminicas.service.MakerService;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public class MakerServlet extends HttpServlet {
    private MakerService makerService = new MakerService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || !"MAKER".equalsIgnoreCase(user.getRole())) {
            response.sendRedirect("index.jsp");
            return;
        }

        request.setAttribute("loans", makerService.getLoansByMaker(user.getUserId()));
        RequestDispatcher rd = request.getRequestDispatcher("loanList.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || !"MAKER".equalsIgnoreCase(user.getRole())) {
            response.sendRedirect("index.jsp");
            return;
        }

        String action = request.getParameter("action");

        try {
            if ("createCustomer".equalsIgnoreCase(action)) {
                request.getRequestDispatcher("customerForm.jsp").forward(request, response);

            } else if ("saveCustomer".equalsIgnoreCase(action)) {
                Customer customer = new Customer();
                customer.setFirstName(request.getParameter("firstName"));
                customer.setLastName(request.getParameter("lastName"));
                customer.setDob(request.getParameter("dob"));
                customer.setEmail(request.getParameter("email"));
                customer.setPhone(request.getParameter("phone"));
                customer.setAddress(request.getParameter("address"));

                try {
                    int newId = makerService.saveCustomer(customer);
                    if (newId > 0) {
                        customer.setCustomerId(newId);
                        request.setAttribute("customer", customer);
                        request.getRequestDispatcher("loanDetailsForm.jsp").forward(request, response);
                    } else {
                        request.setAttribute("error", "Unable to save customer. Please check logs.");
                        request.getRequestDispatcher("customerForm.jsp").forward(request, response);
                    }
                } catch (Exception ex) {
                    request.setAttribute("error", ex.getMessage());
                    request.getRequestDispatcher("customerForm.jsp").forward(request, response);
                }

            } else if ("saveLoanDetails".equalsIgnoreCase(action)) {
                int customerId = Integer.parseInt(request.getParameter("customerId"));
                String loanType = request.getParameter("loanType");
                double amount = Double.parseDouble(request.getParameter("amount"));
                int tenure = Integer.parseInt(request.getParameter("tenure"));

                String educationLevel = request.getParameter("educationLevel");
                String employmentStatus = request.getParameter("employmentStatus");

                double monthlyIncome = 0.0;
                double monthlyDebt = 0.0;
                double assetValue = 0.0;
                double courseFee = 0.0;

                // Set monthly income and debt to 0 for education loans only
                if (!"EDUCATION_LOAN".equalsIgnoreCase(loanType)) {
                    if (request.getParameter("monthlyIncome") != null && !request.getParameter("monthlyIncome").isEmpty()) {
                        monthlyIncome = Double.parseDouble(request.getParameter("monthlyIncome"));
                    }
                    if (request.getParameter("monthlyDebt") != null && !request.getParameter("monthlyDebt").isEmpty()) {
                        monthlyDebt = Double.parseDouble(request.getParameter("monthlyDebt"));
                    }
                }

                if (request.getParameter("assetValue") != null && !request.getParameter("assetValue").isEmpty()) {
                    assetValue = Double.parseDouble(request.getParameter("assetValue"));
                }

                if (request.getParameter("courseFee") != null && !request.getParameter("courseFee").isEmpty()) {
                    courseFee = Double.parseDouble(request.getParameter("courseFee"));
                }

                LoanApplication loan = new LoanApplication();
                loan.setCustomerId(customerId);
                loan.setLoanType(loanType);
                loan.setAmount(amount);
                loan.setTenureMonths(tenure);
                loan.setEducationLevel(educationLevel);
                loan.setEmploymentStatus(employmentStatus);
                loan.setMonthlyIncome(monthlyIncome);
                loan.setMonthlyDebt(monthlyDebt);
                loan.setAssetValue(assetValue);
                loan.setCourseFee(courseFee);
                loan.setCreatedBy(user.getUserId());
                loan.setStatus("PENDING");

                int loanId = makerService.saveLoan(loan);
                if (loanId > 0) {
                    session.setAttribute("message", "Loan application created successfully.");
                } else {
                    session.setAttribute("error", "Unable to save loan.");
                }
                response.sendRedirect("MakerServlet");

            } else if ("delete".equalsIgnoreCase(action)) {
                int loanId = Integer.parseInt(request.getParameter("loanId"));
                makerService.deleteLoan(loanId);
                session.setAttribute("message", "Loan deleted successfully.");
                response.sendRedirect("MakerServlet");

            } else {
                response.sendRedirect("MakerServlet");
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Something went wrong: " + e.getMessage());
            request.getRequestDispatcher("error.jsp").forward(request, response);
        }
    }
}






