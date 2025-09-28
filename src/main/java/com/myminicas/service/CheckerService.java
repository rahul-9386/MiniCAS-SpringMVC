package com.myminicas.service;

import com.myminicas.dao.LoanDAO;
import com.myminicas.dao.CustomerDAO;

import com.myminicas.model.Customer;
import com.myminicas.model.LoanApplication;
import org.example.fundamentals.Bank;
import org.example.exceptions.LoanNotApprovedException;

public class CheckerService {
    private static LoanDAO loanDAO = new LoanDAO();
    private static CustomerDAO customerDAO = new CustomerDAO();
    private static Bank bank = new Bank();

    public LoanApplication getLoanById(int loanId) {
        return loanDAO.getLoanById(loanId);
    }

    public static boolean processLoanApproval(LoanApplication loan) throws LoanNotApprovedException {
        String reason = checkEligibility(loan);

        if (reason != null) {
            throw new LoanNotApprovedException(reason);
        }

        boolean approved = bank.approveRejectLoan(loan.getLoanNumber());
        if (approved) {
            String msg = "Eligibility matches. Loan approved.";
            loanDAO.updateStatusWithReason(loan.getLoanId(), "APPROVED", msg);
            loan.setFinalResultMsg(msg);
            return true;
        }

        return false;
    }

    public void rejectLoan(LoanApplication loan, String reason) {
        loanDAO.updateStatusWithReason(loan.getLoanId(), "REJECTED", reason);
        loan.setFinalResultMsg(reason);
    }

    public java.util.List<LoanApplication> getPendingLoans() {
        return loanDAO.getPendingLoans();
    }

    public String getEligibilityReport(LoanApplication loan) {
        StringBuilder report = new StringBuilder();
        report.append("<h3>Eligibility Report for Loan: ").append(loan.getLoanNumber()).append("</h3>");
        report.append("<ul>");

        Customer customer = customerDAO.getCustomerById(loan.getCustomerId());
        int age = customer != null ? customer.getAge() : -1;

        double dbr = (loan.getMonthlyIncome() > 0) ? (loan.getMonthlyDebt() / loan.getMonthlyIncome()) : -1;
        double ltv = (loan.getAssetValue() > 0) ? (loan.getAmount() / loan.getAssetValue()) : -1;

        report.append("<li>Age: ").append(age != -1 ? age : "N/A").append("</li>");
        report.append("<li>LTV (Loan-to-Value): ").append(ltv >= 0 ? String.format("%.2f", ltv * 100) + "%" : "N/A").append("</li>");
        report.append("<li>DBR (Debt Burden Ratio): ").append(dbr >= 0 ? String.format("%.2f", dbr * 100) + "%" : "N/A").append("</li>");

        switch (loan.getLoanType()) {
            case "HOME_LOAN":
                report.append("<li>DBR < 40%: ").append(dbr >= 0 && dbr <= 0.4 ? " Passed" : " Failed").append("</li>");
                report.append("<li>LTV < 90%: ").append(ltv >= 0 && ltv <= 0.9 ? "Passed" : " Failed - Max. LTV 90%").append("</li>");
                report.append("<li>Age <= 60: ").append(age <= 60 ? " Passed" : " Failed - Max. age 60").append("</li>");
                report.append("<li>Employment Status: ").append("EMPLOYED".equalsIgnoreCase(loan.getEmploymentStatus()) ? " Passed" : " Failed - Must be Employed").append("</li>");
                report.append("<li>Monthly Income: ").append(loan.getMonthlyIncome() >= 50000 ? " Passed" : " Failed - Min. 50,000").append("</li>");
                break;

            case "VEHICLE_LOAN":
                report.append("<li>DBR < 40%: ").append(dbr >= 0 && dbr <= 0.4 ? " Passed" : " Failed").append("</li>");
                report.append("<li>LTV < 80%: ").append(ltv >= 0 && ltv <= 0.8 ? " Passed" : " Failed - Max. LTV 80%").append("</li>");
                report.append("<li>Tenure <= 7 years: ").append(loan.getTenureMonths() <= 84 ? " Passed" : "Failed - Max. 7 years (84 months)").append("</li>");
                report.append("<li>Employment Status: ").append(("EMPLOYED".equalsIgnoreCase(loan.getEmploymentStatus()) || "SELF_EMPLOYED".equalsIgnoreCase(loan.getEmploymentStatus())) ? " Passed" : " Failed - Must be Employed or Self-Employed").append("</li>");
                report.append("<li>Monthly Income: ").append(loan.getMonthlyIncome() >= 25000 ? " Passed" : " Failed - Min. 25,000").append("</li>");
                break;

            case "EDUCATION_LOAN":
                report.append("<li>Age > 18: ").append(age > 18 ? " Passed" : "Failed - Min. age 18").append("</li>");
                report.append("<li>Employment Status: ").append("STUDENT".equalsIgnoreCase(loan.getEmploymentStatus()) ? " Passed" : " Failed - Must be a Student").append("</li>");
                report.append("<li>Loan Amount <= Course Fee: ").append(loan.getAmount() <= loan.getCourseFee() ? " Passed" : " Failed - Loan amount must be less than or equal to course fee.").append("</li>");
                if ("POST_GRADUATE".equalsIgnoreCase(loan.getEducationLevel())) {
                    report.append("<li>Post Graduate Limit: ").append(loan.getAmount() <= 1500000 ? " Passed" : " Failed - Max. 15,00,000").append("</li>");
                }
                if ("DOCTORATE".equalsIgnoreCase(loan.getEducationLevel())) {
                    report.append("<li>Doctarate Limit: ").append(loan.getAmount() <= 2000000 ? " Passed" : " Failed - Max. 20,00,000").append("</li>");
                }
                break;
            default:
                report.append("<li>No eligibility rules found for this loan type.</li>");
        }
        report.append("</ul>");
        return report.toString();
    }

    private static String checkEligibility(LoanApplication loan) {
        Customer customer = customerDAO.getCustomerById(loan.getCustomerId());
        int age = customer != null ? customer.getAge() : 0;
        double ltv = (loan.getAssetValue() > 0) ? (loan.getAmount() / loan.getAssetValue()) : 1;
        double dbr = (loan.getMonthlyIncome() > 0) ? (loan.getMonthlyDebt() / loan.getMonthlyIncome()) : 1;

        if (dbr > 0.4) return "DBR (Debt Burden Ratio) exceeds 40% limit.";

        switch (loan.getLoanType()) {
            case "HOME_LOAN":
                if (age > 60) return "Home loan requires age to be 60 or less.";
                if (ltv > 0.9) return "LTV (Loan-to-Value) exceeds 90% limit.";
                if (!"EMPLOYED".equalsIgnoreCase(loan.getEmploymentStatus())) return "Home loan requires 'Employed' status.";
                if (loan.getMonthlyIncome() < 50000) return "Home loan requires minimum monthly income of 50,000.";
                break;
            case "VEHICLE_LOAN":
                if (ltv > 0.8) return "LTV (Loan-to-Value) exceeds 80% limit.";
                if (loan.getTenureMonths() > 84) return "Vehicle loan tenure exceeds 7 years (84 months).";
                if (!"EMPLOYED".equalsIgnoreCase(loan.getEmploymentStatus()) && !"SELF_EMPLOYED".equalsIgnoreCase(loan.getEmploymentStatus())) return "Vehicle loan requires 'Employed' or 'Self-Employed' status.";
                if (loan.getMonthlyIncome() < 25000) return "Vehicle loan requires minimum monthly income of 25,000.";
                break;
            case "EDUCATION_LOAN":
                if (age <= 18) return "Education loan requires age to be greater than 18.";
                if (!"STUDENT".equalsIgnoreCase(loan.getEmploymentStatus())) return "Education loan is only for students.";
                if (loan.getAmount() > loan.getCourseFee()) return "Loan amount must be less than or equal to the course fee.";
                if ("POST_GRADUATE".equalsIgnoreCase(loan.getEducationLevel()) && loan.getAmount() > 1500000) return "Post Graduate loan amount exceeds maximum limit of 15,00,000.";
                if ("DOCTORATE".equalsIgnoreCase(loan.getEducationLevel()) && loan.getAmount() > 2000000) return "Doctarate loan amount exceeds maximum limit of 20,00,000.";
                break;
            default:
                return "Invalid loan type selected.";
        }
        return null;
    }
}




