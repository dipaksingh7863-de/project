import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AppGUI extends JFrame implements ActionListener {

    private final JLabel studentIdLabel, firstNameLabel, lastNameLabel, majorLabel, phoneLabel, gpaLabel, dobLabel;
    private final JTextField studentIdField, firstNameField, lastNameField, majorField, phoneField, gpaField, dobField;
    private final JButton addButton, displayButton, sortButton, searchButton, modifyButton;
    private Statement stmt;

    public AppGUI() {
        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null); // Center on screen

        // Initialize labels
        studentIdLabel = new JLabel("Student ID:");
        firstNameLabel = new JLabel("First Name:");
        lastNameLabel = new JLabel("Last Name:");
        majorLabel = new JLabel("Major:");
        phoneLabel = new JLabel("Phone:");
        gpaLabel = new JLabel("GPA:");
        dobLabel = new JLabel("Date of Birth (yyyy-mm-dd):");

        // Initialize text fields
        studentIdField = new JTextField(15);
        firstNameField = new JTextField(15);
        lastNameField = new JTextField(15);
        majorField = new JTextField(15);
        phoneField = new JTextField(15);
        gpaField = new JTextField(15);
        dobField = new JTextField(15);

        // Initialize buttons
        addButton = new JButton("Add");
        displayButton = new JButton("Display");
        sortButton = new JButton("Sort");
        searchButton = new JButton("Search");
        modifyButton = new JButton("Modify");

        addButton.addActionListener(this);
        displayButton.addActionListener(this);
        sortButton.addActionListener(this);
        searchButton.addActionListener(this);
        modifyButton.addActionListener(this);

        // Main panel with padding
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Add labels and fields in a grid
        gbc.gridx = 0; gbc.gridy = 0; panel.add(studentIdLabel, gbc);
        gbc.gridx = 1; panel.add(studentIdField, gbc);

        gbc.gridx = 0; gbc.gridy++; panel.add(firstNameLabel, gbc);
        gbc.gridx = 1; panel.add(firstNameField, gbc);

        gbc.gridx = 0; gbc.gridy++; panel.add(lastNameLabel, gbc);
        gbc.gridx = 1; panel.add(lastNameField, gbc);

        gbc.gridx = 0; gbc.gridy++; panel.add(majorLabel, gbc);
        gbc.gridx = 1; panel.add(majorField, gbc);

        gbc.gridx = 0; gbc.gridy++; panel.add(phoneLabel, gbc);
        gbc.gridx = 1; panel.add(phoneField, gbc);

        gbc.gridx = 0; gbc.gridy++; panel.add(gpaLabel, gbc);
        gbc.gridx = 1; panel.add(gpaField, gbc);

        gbc.gridx = 0; gbc.gridy++; panel.add(dobLabel, gbc);
        gbc.gridx = 1; panel.add(dobField, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.add(addButton);
        buttonPanel.add(displayButton);
        buttonPanel.add(sortButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(modifyButton);

        // Add everything to frame
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(panel, BorderLayout.CENTER);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        dbConnect db = new dbConnect();
        Connection conn;
        try {
            conn = db.getConnection();
            stmt = conn.createStatement();
        } catch (SQLException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
            return;
        }

        Table tb = new Table(); // Assuming you have this class for building JTable
        try {
            if (e.getSource() == addButton) {
                String sql = "INSERT INTO sdata VALUES('" + studentIdField.getText() + "', '"
                        + firstNameField.getText() + "', '" + lastNameField.getText() + "', '" + majorField.getText()
                        + "', '" + phoneField.getText() + "', '" + gpaField.getText() + "', '" + dobField.getText() + "')";
                stmt.executeUpdate(sql);
                JOptionPane.showMessageDialog(this, "Student added successfully.");
            } else if (e.getSource() == displayButton) {
                ResultSet rs = stmt.executeQuery("SELECT * FROM sdata");
                JTable table = new JTable(tb.buildTableModel(rs));
                JOptionPane.showMessageDialog(this, new JScrollPane(table));
            } else if (e.getSource() == sortButton) {
                String[] options = {"First Name", "Last Name", "Major"};
                int choice = JOptionPane.showOptionDialog(this, "Sort by:", "Sort", JOptionPane.DEFAULT_OPTION,
                        JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
                String column = switch (choice) {
                    case 0 -> "first_name";
                    case 1 -> "last_name";
                    case 2 -> "major";
                    default -> "";
                };
                if (!column.isEmpty()) {
                    ResultSet rs = stmt.executeQuery("SELECT * FROM sdata ORDER BY " + column);
                    JTable table = new JTable(tb.buildTableModel(rs));
                    JOptionPane.showMessageDialog(this, new JScrollPane(table));
                }
            } else if (e.getSource() == searchButton) {
                String[] options = {"Student ID", "Last Name", "Major"};
                int choice = JOptionPane.showOptionDialog(this, "Search by:", "Search", JOptionPane.DEFAULT_OPTION,
                        JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
                String column = switch (choice) {
                    case 0 -> "student_id";
                    case 1 -> "last_name";
                    case 2 -> "major";
                    default -> "";
                };
                String searchTerm = JOptionPane.showInputDialog("Enter search term:");
                if (!column.isEmpty() && searchTerm != null) {
                    ResultSet rs = stmt.executeQuery("SELECT * FROM sdata WHERE " + column + " LIKE '%" + searchTerm + "%'");
                    JTable table = new JTable(tb.buildTableModel(rs));
                    JOptionPane.showMessageDialog(this, new JScrollPane(table));
                }
            } else if (e.getSource() == modifyButton) {
                String studentId = JOptionPane.showInputDialog("Enter student ID:");
                ResultSet rs = stmt.executeQuery("SELECT * FROM sdata WHERE student_id = '" + studentId + "'");
                if (rs.next()) {
                    String[] options = {"First Name", "Last Name", "Major", "Phone", "GPA", "Date of Birth"};
                    int choice = JOptionPane.showOptionDialog(this, "Select field to modify:", "Modify",
                            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
                    String column = switch (choice) {
                        case 0 -> "first_name";
                        case 1 -> "last_name";
                        case 2 -> "major";
                        case 3 -> "phone";
                        case 4 -> "gpa";
                        case 5 -> "date_of_birth";
                        default -> "";
                    };
                    String newValue = JOptionPane.showInputDialog("Enter new value:");
                    if (!column.isEmpty() && newValue != null) {
                        stmt.executeUpdate("UPDATE sdata SET " + column + " = '" + newValue + "' WHERE student_id = '" + studentId + "'");
                        JOptionPane.showMessageDialog(this, "Student data updated successfully.");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Student not found.");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AppGUI::new);
    }
}