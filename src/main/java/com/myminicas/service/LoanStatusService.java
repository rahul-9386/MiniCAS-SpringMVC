package com.myminicas.service;

import com.myminicas.dao.LoanDAO;
import com.myminicas.model.LoanApplication;

public class LoanStatusService {
    private LoanDAO loanDAO = new LoanDAO();

    //Getting loan by its loan number.

    public LoanApplication getLoanByNumber(String loanNumber) {
        return loanDAO.getLoanByNumber(loanNumber);
    }
}