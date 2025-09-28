package com.myminicas.dao;

import java.sql.*;
import com.myminicas.model.User;
import com.myminicas.util.DBConnection;

public class UserDAO {
    public User validateUser(String username, String password) {
        User user = null;
        String sql = "SELECT USER_ID, USERNAME, ROLE FROM MY_USER_TABLE WHERE USERNAME=? AND PASSWORD=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("--------"+rs.toString());
                while(rs.next()) {
                    user = new User();
                    user.setUserId(rs.getInt("USER_ID"));
                    user.setUsername(rs.getString("USERNAME"));
                    user.setRole(rs.getString("ROLE"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return user;
    }
}

