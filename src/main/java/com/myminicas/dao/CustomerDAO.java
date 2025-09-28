package com.myminicas.dao;

import java.sql.*;
import com.myminicas.model.Customer;
import com.myminicas.util.DBConnection;

public class CustomerDAO {

    public Customer getCustomerById(int customerId) {
        Customer customer = null;
        String sql = "SELECT CUSTOMER_ID, FIRST_NAME, LAST_NAME, DOB, EMAIL, PHONE, ADDRESS FROM MY_CUSTOMER_TABLE WHERE CUSTOMER_ID = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    customer = new Customer();
                    customer.setCustomerId(rs.getInt("CUSTOMER_ID"));
                    customer.setFirstName(rs.getString("FIRST_NAME"));
                    customer.setLastName(rs.getString("LAST_NAME"));

                    Date dob = rs.getDate("DOB");
                    if (dob != null) {
                        customer.setDob(dob.toString());
                    } else {
                        customer.setDob(null);
                    }

                    customer.setEmail(rs.getString("EMAIL"));
                    customer.setPhone(rs.getString("PHONE"));
                    customer.setAddress(rs.getString("ADDRESS"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return customer;
    }

    public int addCustomer(Customer customer) throws Exception {
        int generatedId = 0;
        String sql = "INSERT INTO MY_CUSTOMER_TABLE (FIRST_NAME, LAST_NAME, DOB, EMAIL, PHONE, ADDRESS) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, new String[] {"CUSTOMER_ID"})) {

            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());

            if (customer.getDob() != null && !customer.getDob().trim().isEmpty()) {
                java.sql.Date dob = java.sql.Date.valueOf(customer.getDob().trim());
                ps.setDate(3, dob);
            } else {
                ps.setNull(3, Types.DATE);
            }

            ps.setString(4, customer.getEmail());
            ps.setString(5, customer.getPhone());
            ps.setString(6, customer.getAddress());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs != null && rs.next()) {
                        generatedId = rs.getInt(1);
                    }
                }
            }
        }
        catch(SQLIntegrityConstraintViolationException e){
            String msg=e.getMessage();
            if(msg.contains("EMAIL")){
                throw new Exception("This email is already registered.Please use another email.");
            } else if (msg.contains("PHONE")) {
                throw new Exception("This phone number is already registered.Please use another number.");
            }
            else {
                throw new Exception("Duplicate value error: "+msg);
            }
        } catch (Exception e) {
            throw new Exception("Error while saving customer: "+e.getMessage());
        }
        return generatedId;
    }
}

