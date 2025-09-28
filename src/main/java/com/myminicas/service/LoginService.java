package com.myminicas.service;

import com.myminicas.dao.UserDAO;
import com.myminicas.model.User;

public class LoginService {
    private UserDAO userDAO = new UserDAO();

    //Validate user credentials.

    public User validateUser(String username, String password) {
        return userDAO.validateUser(username, password);
    }
}