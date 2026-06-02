package phonebook;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;

public class ViewCompaniesFrame extends JFrame {

    private JTable companyTable;
    private JScrollPane scrollPane;
    private JButton deleteButton;

    public ViewCompaniesFrame() {
        Font font = new Font("Abyssinica SIL" ,Font.PLAIN, 12);
        setTitle("የኩባንያዎች ዝርዝር ተመልከት");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        companyTable = new JTable();
        
        companyTable.setFont(font);
        
        scrollPane = new JScrollPane(companyTable);
        
        add(scrollPane, BorderLayout.CENTER);

        deleteButton = new JButton("የተመረጡትን ደምስስ");
        
        deleteButton.setFont(font);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(deleteButton);
        add(buttonPanel, BorderLayout.SOUTH);

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = companyTable.getSelectedRow();
                if (selectedRow != -1) {
                    String companyName = (String) companyTable.getModel().getValueAt(selectedRow, 0);
                    deleteCompanyFromDatabase(companyName, selectedRow);
                } else {
                    Font font = new Font("Abyssinica SIL" ,Font.PLAIN, 14);
                    UIManager.put("OptionPane.messageFont",font);
                    UIManager.put("OptionPane.buttonFont",font);
                    JOptionPane.showMessageDialog(ViewCompaniesFrame.this, "እባክዎን በመጀመሪያ በትክክል ማንፋት የፈለጉትን ረድፍ ይምረጡ!", "ምንም ረድፍ አልመረጡም", JOptionPane.WARNING_MESSAGE);
               
                }
            }
        });

        loadCompanyData();
    }

    private void loadCompanyData() {
        String connectionUrl = "jdbc:sqlserver://localhost:1433;databaseName=db1;user=myjavaapp;password=abcd1234;encrypt=true;trustServerCertificate=true;";
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;
        Font font = new Font("Abyssinica SIL" ,Font.BOLD, 12);
        

        try {
            con = DriverManager.getConnection(connectionUrl);
            stmt = con.createStatement();

            rs = stmt.executeQuery("SELECT name,phone,email,website,address,description FROM dbo.companies");

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            Vector<String> columnNames = new Vector<>();
            for (int i = 1; i <= columnCount; i++) {
                columnNames.add(metaData.getColumnName(i));
            }

            Vector<Vector<Object>> data = new Vector<>();
            while (rs.next()) {
                Vector<Object> vector = new Vector<>();
                for (int i = 1; i <= columnCount; i++) {
                    vector.add(rs.getObject(i));
                }
                data.add(vector);
            }

            DefaultTableModel model = new DefaultTableModel(data, columnNames) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            companyTable.setModel(model);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage() + "\nCheck database connection and table name.", "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void deleteCompanyFromDatabase(String companyName, int rowToDelete) {
        String connectionUrl = "jdbc:sqlserver://localhost:1433;databaseName=db1;user=myjavaapp;password=abcd1234;encrypt=true;trustServerCertificate=true;";
        Connection con = null;
        PreparedStatement pstmt = null;
        
try {
            con = DriverManager.getConnection(connectionUrl);
            String sql = "DELETE FROM dbo.companies WHERE name = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, companyName);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                ((DefaultTableModel) companyTable.getModel()).removeRow(rowToDelete);
                Font font = new Font("Abyssinica SIL" ,Font.PLAIN, 14);
                    UIManager.put("OptionPane.messageFont",font);
                    UIManager.put("OptionPane.buttonFont",font);
                JOptionPane.showMessageDialog(this, companyName + " ኩባንያ"+ " በትክክል ጠፍቷል.", "ድምሰሳ በትክክል ተከናውኗል!", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, companyName +" ኩባንያን ማጥፋት አልተቻለም" , "ድምሰሳ አልተከናወነም!", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting company from database: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ViewCompaniesFrame().setVisible(true);
        });
    }
}