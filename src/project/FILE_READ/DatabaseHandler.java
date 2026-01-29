/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package project.FILE_READ;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import project.connectionprovider;

/**
 *
 * @author KIIT
 */
class DatabaseHandler {
     public static void insertProductData(String productId, String productName, double rate, String description, String activate, int quantity, String mfgDate, String expDate) {
        // Get connection from connectionprovider class
        Connection conn = connectionprovider.getCon();
        
        // If the connection is null, return from method
        if (conn == null) {
            System.out.println("Failed to connect to the database.");
            return;
        }

        // SQL query to insert data into the product table
        String query = "INSERT INTO product (pId, pName, rate, description, activate, quantity, mfgDate, expDate) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = conn.prepareStatement(query)) {
            // Set values for the prepared statement
            statement.setString(1, productId);
            statement.setString(2, productName);
            statement.setDouble(3, rate);
            statement.setString(4, description);
            statement.setString(5, activate);
            statement.setInt(6, quantity);
            statement.setString(7, mfgDate);
            statement.setString(8, expDate);
            
            

            // Execute the update to insert the data
            statement.executeUpdate();
            System.out.println("Inserting data into database...");
//TESTING            
//System.out.println("Product ID: " + productId);
//System.out.println("Product Name: " + productName);
//System.out.println("Rate: " + rate);
//System.out.println("Description: " + description);

            System.out.println("Product data inserted successfully");

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
