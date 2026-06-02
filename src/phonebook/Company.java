package phonebook;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Company extends JFrame {
    private static final Font font = new Font ("Abyssinica SIL", Font.PLAIN, 14);
    private JTextField nameField, phoneField, emailField, websiteField, addressField, descriptionField;
    private JButton addcompany;

    
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=db1;user=myjavaapp;password=abcd1234;encrypt = true;trustServerCertificate = true;";
    

    public Company() {
        setTitle("መረጃ ማስገቢያ");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(7, 2, 10, 10));
        Font font = new Font("Abyssinica SIL" ,Font.BOLD, 12);

        initializeFields();
        addComponents();
        setupSaveButton();

        setLocationRelativeTo(null); 
    }

    private void initializeFields() {
        Font font = new Font("Abyssinica SIL" ,Font.PLAIN, 18);
        nameField = new JTextField();
        nameField.setFont(font);
        phoneField = new JTextField();
        phoneField.setFont(font);
        emailField = new JTextField();
        emailField.setFont(font);
        websiteField = new JTextField();
        websiteField.setFont(font);
        addressField = new JTextField();
        addressField.setFont(font);
        descriptionField = new JTextField();
        descriptionField.setFont(font);
        addcompany = new JButton("አስገባ");
        
        addcompany.setFont(font);
        
    }

   private void addComponents() {
    Font font = new Font("Abyssinica SIL", Font.PLAIN, 18);

    JLabel nameLabel = new JLabel("ስም:");
    nameLabel.setFont(font);
    add(nameLabel);
    add(nameField);

    JLabel phoneLabel = new JLabel("ስልክ ቁጥር:");
    phoneLabel.setFont(font);
    add(phoneLabel);
    add(phoneField);

    JLabel emailLabel = new JLabel("ኢ - ሜይል:");
    emailLabel.setFont(font);
    add(emailLabel);
    add(emailField);

    JLabel websiteLabel = new JLabel("ድህረ ገፅ:");
    websiteLabel.setFont(font);
    add(websiteLabel);
    add(websiteField);

    JLabel addressLabel = new JLabel("አድራሻ:");
    addressLabel.setFont(font);
    add(addressLabel);
    add(addressField);

    JLabel descriptionLabel = new JLabel("ዝርዝር:");
    descriptionLabel.setFont(font);
    add(descriptionLabel);
    add(descriptionField);
    add(new JLabel());

    add(addcompany);
}

    private void setupSaveButton() {
        
        addcompany.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                
                try {
                  
                    String name = nameField.getText();
                    String phone = phoneField.getText();
                    String email = emailField.getText();
                    String website = websiteField.getText();
                    String address = addressField.getText();
                    String description = descriptionField.getText();
                    if (name.isEmpty() || phone.isEmpty() || email.isEmpty()||  
                        website.isEmpty() || address.isEmpty() || description.isEmpty()) {
                    
                    Font font = new Font("Abyssinica SIL" ,Font.PLAIN, 14);
                    UIManager.put("OptionPane.messageFont",font);
                    JOptionPane.showMessageDialog(Company.this, "ሙሉ ወረጃ በትክክል ያስገቡ!");
                    return ;
                }
                    

                    saveCompanyToDatabase(name, phone, email, website, address, description);

                    clearFields();

                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
                }
            }
        });
    }

    private void saveCompanyToDatabase(String name, String phone, String email,
                                       String website, String address, String description) throws SQLException {
        
        String sql = "INSERT INTO companies (name, phone, email, website, address, description) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, phone);
            pstmt.setString(3, email);
            pstmt.setString(4, website);
            pstmt.setString(5, address);
            pstmt.setString(6, description);

            
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                Font font = new Font("Abyssinica SIL" ,Font.PLAIN, 14);
                    UIManager.put("OptionPane.messageFont",font);
                JOptionPane.showMessageDialog(this, "ኩባንያ በትክክል ተመዝግቧል!");
            }
           
        }
       catch (SQLException e) {
    e.printStackTrace(); 
    JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
}
    }

    private void clearFields() {
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        websiteField.setText("");
        addressField.setText("");
        descriptionField.setText("");
    }
    

    
    public static void main(String[] args) {
            SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new welcome().setVisible(true);
     }
        });
    }
    
}