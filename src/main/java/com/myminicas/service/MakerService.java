package com.myminicas.service;

import com.myminicas.dao.CustomerDAO;
import com.myminicas.dao.LoanDAO;
import com.myminicas.model.Customer;
import com.myminicas.model.LoanApplication;

import java.util.List;

public class MakerService {
    private LoanDAO loanDAO = new LoanDAO();
    private CustomerDAO customerDAO = new CustomerDAO();

    public List<LoanApplication> getLoansByMaker(int makerId) {
        return loanDAO.getLoansByMaker(makerId);
    }

    public int saveCustomer(Customer customer) throws Exception {
        return customerDAO.addCustomer(customer);
    }

    public int saveLoan(LoanApplication loan) {
        return loanDAO.addLoan(loan);
    }

    public void deleteLoan(int loanId) {
        loanDAO.deleteLoan(loanId);
    }
}

