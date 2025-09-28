package com.myminicas.dao;

import com.myminicas.model.LoanApplication;
import com.myminicas.util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {

    public List<LoanApplication> getLoansByMaker(int makerId) {
        List<LoanApplication> list = new ArrayList<>();
        String sql = "SELECT LOAN_ID, LOAN_NUMBER, CUSTOMER_ID, LOAN_TYPE, AMOUNT, TENURE_MONTHS, EDUCATION_LEVEL, EMPLOYMENT_STATUS, MONTHLY_INCOME, MONTHLY_DEBT, ASSET_VALUE, COURSE_FEE, STATUS, CREATED_BY, FINAL_RESULT_MSG " +
                "FROM MY_LOAN_APPLICATION_TABLE WHERE CREATED_BY=? ORDER BY LOAN_ID DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, makerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<LoanApplication> getPendingLoans() {
        List<LoanApplication> list = new ArrayList<>();
        String sql = "SELECT LOAN_ID, LOAN_NUMBER, CUSTOMER_ID, LOAN_TYPE, AMOUNT, TENURE_MONTHS, EDUCATION_LEVEL, EMPLOYMENT_STATUS, MONTHLY_INCOME, MONTHLY_DEBT, ASSET_VALUE, COURSE_FEE, STATUS, CREATED_BY, FINAL_RESULT_MSG " +
                "FROM MY_LOAN_APPLICATION_TABLE WHERE STATUS='PENDING' ORDER BY LOAN_ID DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public LoanApplication getLoanByNumber(String loanNumber) {
        LoanApplication loan = null;
        String sql = "SELECT LOAN_ID, LOAN_NUMBER, CUSTOMER_ID, LOAN_TYPE, AMOUNT, TENURE_MONTHS, EDUCATION_LEVEL, EMPLOYMENT_STATUS, MONTHLY_INCOME, MONTHLY_DEBT, ASSET_VALUE, COURSE_FEE, STATUS, CREATED_BY, FINAL_RESULT_MSG " +
                "FROM MY_LOAN_APPLICATION_TABLE WHERE LOAN_NUMBER = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, loanNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    loan = mapRow(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return loan;
    }

    public LoanApplication getLoanById(int loanId) {
        LoanApplication loan = null;
        String sql = "SELECT LOAN_ID, LOAN_NUMBER, CUSTOMER_ID, LOAN_TYPE, AMOUNT, TENURE_MONTHS, EDUCATION_LEVEL, EMPLOYMENT_STATUS, MONTHLY_INCOME, MONTHLY_DEBT, ASSET_VALUE, COURSE_FEE, STATUS, CREATED_BY, FINAL_RESULT_MSG " +
                "FROM MY_LOAN_APPLICATION_TABLE WHERE LOAN_ID = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    loan = mapRow(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return loan;
    }

    public int addLoan(LoanApplication loan) {
        int generatedId = 0;
        String sql = "INSERT INTO MY_LOAN_APPLICATION_TABLE (LOAN_NUMBER, CUSTOMER_ID, LOAN_TYPE, AMOUNT, TENURE_MONTHS, EDUCATION_LEVEL, EMPLOYMENT_STATUS, MONTHLY_INCOME, MONTHLY_DEBT, ASSET_VALUE, COURSE_FEE, STATUS, CREATED_BY) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[]{"LOAN_ID"})) {

            String loanNo = "LOAN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            ps.setString(1, loanNo);
            ps.setInt(2, loan.getCustomerId());
            ps.setString(3, loan.getLoanType());
            ps.setDouble(4, loan.getAmount());
            ps.setInt(5, loan.getTenureMonths());
            ps.setString(6, loan.getEducationLevel());
            ps.setString(7, loan.getEmploymentStatus());
            ps.setDouble(8, loan.getMonthlyIncome());
            ps.setDouble(9, loan.getMonthlyDebt());
            ps.setDouble(10, loan.getAssetValue());
            ps.setDouble(11, loan.getCourseFee());
            ps.setString(12, loan.getStatus());
            ps.setInt(13, loan.getCreatedBy());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs != null && rs.next()) {
                        generatedId = rs.getInt(1);
                        loan.setLoanId(generatedId);
                        loan.setLoanNumber(loanNo);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return generatedId;
    }

    public void updateStatus(int loanId, String status) {
        String sql = "UPDATE MY_LOAN_APPLICATION_TABLE SET STATUS=? WHERE LOAN_ID=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, loanId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateStatusWithReason(int loanId, String status, String reason) {
        String sql = "UPDATE MY_LOAN_APPLICATION_TABLE SET STATUS=?, FINAL_RESULT_MSG=? WHERE LOAN_ID=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, reason);
            ps.setInt(3, loanId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteLoan(int loanId) {
        String sql = "DELETE FROM MY_LOAN_APPLICATION_TABLE WHERE LOAN_ID=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private LoanApplication mapRow(ResultSet rs) throws SQLException {
        LoanApplication loan = new LoanApplication();
        loan.setLoanId(rs.getInt("LOAN_ID"));
        loan.setLoanNumber(rs.getString("LOAN_NUMBER"));
        loan.setCustomerId(rs.getInt("CUSTOMER_ID"));
        loan.setLoanType(rs.getString("LOAN_TYPE"));
        loan.setAmount(rs.getDouble("AMOUNT"));
        loan.setTenureMonths(rs.getInt("TENURE_MONTHS"));
        loan.setEducationLevel(rs.getString("EDUCATION_LEVEL"));
        loan.setEmploymentStatus(rs.getString("EMPLOYMENT_STATUS"));
        loan.setMonthlyIncome(rs.getDouble("MONTHLY_INCOME"));
        loan.setMonthlyDebt(rs.getDouble("MONTHLY_DEBT"));
        loan.setAssetValue(rs.getDouble("ASSET_VALUE"));
        loan.setCourseFee(rs.getDouble("COURSE_FEE"));
        loan.setStatus(rs.getString("STATUS"));
        loan.setCreatedBy(rs.getInt("CREATED_BY"));
        loan.setFinalResultMsg(rs.getString("FINAL_RESULT_MSG"));
        return loan;
    }
}
