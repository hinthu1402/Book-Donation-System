/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package bookdonationsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;


//CREATE GUI
public class BookDonationSystem extends JFrame {
    //CREATE VARIABLE FOR LABELS AND TEXT FIELD
     JLabel titleLabel, authorLabel, yearLabel, descLabel;
     JTextField titleField, authorField, yearField, descField;
     JButton addButton, updateButton, viewButton, deleteButton;
    
    Connection con;
    Statement stmt;
    
    
//create GUI
    public BookDonationSystem() {
        //TITLE OF GUI
        super("Book Donation Record System");

        //CREATE LABEL
        titleLabel = new JLabel("Title:");
        authorLabel = new JLabel("Author:");
        yearLabel = new JLabel("Publication Year:");
        descLabel = new JLabel("Description:");

        //ADD TEXT FIELD
        titleField = new JTextField(20);
        authorField = new JTextField(20);
        yearField = new JTextField(10);
        descField = new JTextField(30);

        //ADD BUTTON
        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        viewButton = new JButton("View Donated Books");
        deleteButton = new JButton("Delete");

        //LAYOUT
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        
        //ADD INTO GUI
        inputPanel.add(titleLabel);
        inputPanel.add(titleField);
        inputPanel.add(authorLabel);
        inputPanel.add(authorField);
        inputPanel.add(yearLabel);
        inputPanel.add(yearField);
        inputPanel.add(descLabel);
        inputPanel.add(descField);

        //LAYOUT UTK BUTTON
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(deleteButton);

        setLayout(new BorderLayout());
        add(inputPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        //EVENT HANDLING FOR EACH BUTTON
        addButton.addActionListener(e -> addBook());
        updateButton.addActionListener(e -> updateBook());
        viewButton.addActionListener(e -> viewBooks());
        deleteButton.addActionListener(e -> deleteBook());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    //DB CONNECT
    private void connectDatabase() {
        try {
            Class.forName("com.mysql.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/bookdonation","root","");
            stmt = con.createStatement();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //ADD 
    private void addBook() {
        String title = titleField.getText();
        String author = authorField.getText();
        int year = Integer.parseInt(yearField.getText());
        String desc = descField.getText();

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/bookdonation","root","")) {
            String sql = "INSERT INTO books (title, author, publication_year, description) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, title);
                stmt.setString(2, author);
                stmt.setInt(3, year);
                stmt.setString(4, desc);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Book added successfully!");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding book: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //UPDATE
    private void updateBook() {
        String title = titleField.getText();
        String author = authorField.getText();
        int year = Integer.parseInt(yearField.getText());
        String desc = descField.getText();
         //DB
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/bookdonation","root","")) {
            String sql = "UPDATE books SET author = ?, publication_year = ?, description = ? WHERE title = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, author);
                stmt.setInt(2, year);
                stmt.setString(3, desc);
                stmt.setString(4, title);
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    //EVENT HANDLING
                    JOptionPane.showMessageDialog(this, "Book updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Book not found!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating book: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //VIEW
    private void viewBooks() {
        StringBuilder sb = new StringBuilder();
        //DB CONNECTION
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/bookdonation","root","")) {
            //SELECT QUERY
            String sql = "SELECT * FROM books";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) { // DISPLAY ALL THE INFORMATION
                    sb.append("Title: ").append(rs.getString("title")).append("\n");
                    sb.append("Author: ").append(rs.getString("author")).append("\n");
                    sb.append("Publication Year: ").append(rs.getInt("publication_year")).append("\n");
                    sb.append("Description: ").append(rs.getString("description")).append("\n\n");
                }
                if (sb.length() == 0) {
                    JOptionPane.showMessageDialog(this, "No books found!"); //EVENT HANDLING
                } else {
                    JTextArea textArea = new JTextArea(sb.toString(), 20, 50);
                    textArea.setEditable(false);
                    JScrollPane scrollPane = new JScrollPane(textArea);
                    JOptionPane.showMessageDialog(this, scrollPane, "Donated Books", JOptionPane.PLAIN_MESSAGE);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error viewing books: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    //DELETE
    private void deleteBook() {
        String title = titleField.getText();
    //DB CONNECTION
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/bookdonation","root","")) {
            //DELETE QUERY
            String sql = "DELETE FROM books WHERE title = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, title);
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) { //EVENT HANDLING
                    JOptionPane.showMessageDialog(this, "Book deleted successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Book not found!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting book: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        BookDonationSystem jv = new BookDonationSystem();
            jv.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}