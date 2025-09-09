import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.io.*;

public class CollegeAdmissionSystem extends JFrame {
    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/admission_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Mahesh@17";
    
    private Connection connection;
    private JTabbedPane tabbedPane;
    private JTable studentsTable, coursesTable, applicationsTable;
    private DefaultTableModel studentsModel, coursesModel, applicationsModel;
    
    public CollegeAdmissionSystem() {
        super("College Admission Management System");
        initializeDatabase();
        createUI();
        loadData();
    }
    
    private void initializeDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            createTables();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage());
            System.exit(1);
        }
    }
    
    private void createTables() {
        try (Statement stmt = connection.createStatement()) {
            // Create Students table
            String studentsTableSQL = "CREATE TABLE IF NOT EXISTS Students (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "email VARCHAR(100) UNIQUE NOT NULL, " +
                "phone VARCHAR(15), " +
                "address TEXT, " +
                "marks DOUBLE NOT NULL, " +
                "category VARCHAR(20))";
            stmt.execute(studentsTableSQL);
            
            // Create Courses table
            String coursesTableSQL = "CREATE TABLE IF NOT EXISTS Courses (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "code VARCHAR(10) UNIQUE NOT NULL, " +
                "duration INT, " +
                "fee DOUBLE, " +
                "seats INT, " +
                "cutoff DOUBLE)";
            stmt.execute(coursesTableSQL);
            
            // Create Applications table
            String applicationsTableSQL = "CREATE TABLE IF NOT EXISTS Applications (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "student_id INT, " +
                "course_id INT, " +
                "status VARCHAR(20) DEFAULT 'PENDING', " +
                "application_date DATE, " +
                "FOREIGN KEY (student_id) REFERENCES Students(id), " +
                "FOREIGN KEY (course_id) REFERENCES Courses(id))";
            stmt.execute(applicationsTableSQL);
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Table creation failed: " + e.getMessage());
        }
    }
    
    private void createUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 750);
        setLocationRelativeTo(null);
        
        tabbedPane = new JTabbedPane();
        
        // Student Registration Panel
        tabbedPane.addTab("Student Registration", createStudentPanel());
        
        // Course Management Panel
        tabbedPane.addTab("Course Management", createCoursePanel());
        
        // Application Processing Panel
        tabbedPane.addTab("Applications", createApplicationPanel());
        
        // Merit List Panel
        tabbedPane.addTab("Merit List", createMeritListPanel());
        
        add(tabbedPane);
        
        // Menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem exportItem = new JMenuItem("Export to CSV");
        exportItem.addActionListener(e -> exportToCSV());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exportItem);
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }
    
    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField marksField = new JTextField();
        JComboBox<String> categoryCombo = new JComboBox<>(new String[]{"General", "OBC", "SC", "ST"});
        
        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);
        formPanel.add(new JLabel("Marks:"));
        formPanel.add(marksField);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryCombo);
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add Student");
        addButton.addActionListener(e -> {
            try {
                addStudent(
                    nameField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    addressField.getText(),
                    Double.parseDouble(marksField.getText()),
                    (String) categoryCombo.getSelectedItem()
                );
                clearFields(nameField, emailField, phoneField, addressField, marksField);
                loadStudentData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid marks");
            }
        });
        buttonPanel.add(addButton);
        
        // Table
        studentsModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Phone", "Marks", "Category"}, 0
        );
        studentsTable = new JTable(studentsModel);
        JScrollPane scrollPane = new JScrollPane(studentsTable);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createCoursePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        JTextField nameField = new JTextField();
        JTextField codeField = new JTextField();
        JTextField durationField = new JTextField();
        JTextField feeField = new JTextField();
        JTextField seatsField = new JTextField();
        JTextField cutoffField = new JTextField();
        
        formPanel.add(new JLabel("Course Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Course Code:"));
        formPanel.add(codeField);
        formPanel.add(new JLabel("Duration (years):"));
        formPanel.add(durationField);
        formPanel.add(new JLabel("Fee:"));
        formPanel.add(feeField);
        formPanel.add(new JLabel("Seats:"));
        formPanel.add(seatsField);
        formPanel.add(new JLabel("Cutoff:"));
        formPanel.add(cutoffField);
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add Course");
        addButton.addActionListener(e -> {
            try {
                addCourse(
                    nameField.getText(),
                    codeField.getText(),
                    Integer.parseInt(durationField.getText()),
                    Double.parseDouble(feeField.getText()),
                    Integer.parseInt(seatsField.getText()),
                    Double.parseDouble(cutoffField.getText())
                );
                clearFields(nameField, codeField, durationField, feeField, seatsField, cutoffField);
                loadCourseData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric values");
            }
        });
        buttonPanel.add(addButton);
        
        // Table
        coursesModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Code", "Duration", "Fee", "Seats", "Cutoff"}, 0
        );
        coursesTable = new JTable(coursesModel);
        JScrollPane scrollPane = new JScrollPane(coursesTable);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createApplicationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Control panel
        JPanel controlPanel = new JPanel(new GridLayout(1, 4, 5, 5));
        
        // Student selection
        JComboBox<String> studentCombo = new JComboBox<>();
        loadStudentCombo(studentCombo);
        
        // Course selection
        JComboBox<String> courseCombo = new JComboBox<>();
        loadCourseCombo(courseCombo);
        
        JButton applyButton = new JButton("Apply");
        applyButton.addActionListener(e -> {
            String studentInfo = (String) studentCombo.getSelectedItem();
            String courseInfo = (String) courseCombo.getSelectedItem();
            
            if (studentInfo != null && courseInfo != null) {
                int studentId = Integer.parseInt(studentInfo.split(":")[0]);
                int courseId = Integer.parseInt(courseInfo.split(":")[0]);
                createApplication(studentId, courseId);
                loadApplicationData();
            }
        });
        
        controlPanel.add(new JLabel("Select Student:"));
        controlPanel.add(studentCombo);
        controlPanel.add(new JLabel("Select Course:"));
        controlPanel.add(courseCombo);
        controlPanel.add(applyButton);
        
        // Action buttons
        JPanel actionPanel = new JPanel();
        JButton approveButton = new JButton("Approve");
        JButton rejectButton = new JButton("Reject");
        
        approveButton.addActionListener(e -> updateApplicationStatus("APPROVED"));
        rejectButton.addActionListener(e -> updateApplicationStatus("REJECTED"));
        
        actionPanel.add(approveButton);
        actionPanel.add(rejectButton);
        
        // Table
        applicationsModel = new DefaultTableModel(
            new String[]{"ID", "Student", "Course", "Status", "Application Date"}, 0
        );
        applicationsTable = new JTable(applicationsModel);
        JScrollPane scrollPane = new JScrollPane(applicationsTable);
        
        panel.add(controlPanel, BorderLayout.NORTH);
        panel.add(actionPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createMeritListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JComboBox<String> courseCombo = new JComboBox<>();
        loadCourseCombo(courseCombo);
        
        JButton generateButton = new JButton("Generate Merit List");
        JTable meritTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(meritTable);
        
        generateButton.addActionListener(e -> {
            String courseInfo = (String) courseCombo.getSelectedItem();
            if (courseInfo != null) {
                int courseId = Integer.parseInt(courseInfo.split(":")[0]);
                generateMeritList(meritTable, courseId);
            }
        });
        
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Select Course:"));
        topPanel.add(courseCombo);
        topPanel.add(generateButton);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void addStudent(String name, String email, String phone, String address, double marks, String category) {
        try (PreparedStatement stmt = connection.prepareStatement(
            "INSERT INTO Students (name, email, phone, address, marks, category) VALUES (?, ?, ?, ?, ?, ?)")) {
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, phone);
            stmt.setString(4, address);
            stmt.setDouble(5, marks);
            stmt.setString(6, category);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student added successfully");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding student: " + e.getMessage());
        }
    }
    
    private void addCourse(String name, String code, int duration, double fee, int seats, double cutoff) {
        try (PreparedStatement stmt = connection.prepareStatement(
            "INSERT INTO Courses (name, code, duration, fee, seats, cutoff) VALUES (?, ?, ?, ?, ?, ?)")) {
            stmt.setString(1, name);
            stmt.setString(2, code);
            stmt.setInt(3, duration);
            stmt.setDouble(4, fee);
            stmt.setInt(5, seats);
            stmt.setDouble(6, cutoff);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Course added successfully");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error adding course: " + e.getMessage());
        }
    }
    
    private void createApplication(int studentId, int courseId) {
        try (PreparedStatement stmt = connection.prepareStatement(
            "INSERT INTO Applications (student_id, course_id, application_date) VALUES (?, ?, CURDATE())")) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, courseId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Application submitted successfully");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error submitting application: " + e.getMessage());
        }
    }
    
    private void updateApplicationStatus(String status) {
        int row = applicationsTable.getSelectedRow();
        if (row >= 0) {
            int appId = (Integer) applicationsModel.getValueAt(row, 0);
            try (PreparedStatement stmt = connection.prepareStatement(
                "UPDATE Applications SET status = ? WHERE id = ?")) {
                stmt.setString(1, status);
                stmt.setInt(2, appId);
                stmt.executeUpdate();
                loadApplicationData();
                JOptionPane.showMessageDialog(this, "Application " + status.toLowerCase());
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error updating application: " + e.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an application");
        }
    }
    
    private void loadStudentData() {
        studentsModel.setRowCount(0);
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Students")) {
            while (rs.next()) {
                studentsModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getDouble("marks"),
                    rs.getString("category")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage());
        }
    }
    
    private void loadCourseData() {
        coursesModel.setRowCount(0);
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Courses")) {
            while (rs.next()) {
                coursesModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("code"),
                    rs.getInt("duration"),
                    rs.getDouble("fee"),
                    rs.getInt("seats"),
                    rs.getDouble("cutoff")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading courses: " + e.getMessage());
        }
    }
    
    private void loadApplicationData() {
        applicationsModel.setRowCount(0);
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT a.id, s.name as student, c.name as course, a.status, a.application_date " +
                 "FROM Applications a " +
                 "JOIN Students s ON a.student_id = s.id " +
                 "JOIN Courses c ON a.course_id = c.id")) {
            while (rs.next()) {
                applicationsModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("student"),
                    rs.getString("course"),
                    rs.getString("status"),
                    rs.getDate("application_date")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading applications: " + e.getMessage());
        }
    }
    
    private void loadStudentCombo(JComboBox<String> combo) {
        combo.removeAllItems();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, marks FROM Students")) {
            while (rs.next()) {
                combo.addItem(rs.getInt("id") + ": " + rs.getString("name") + 
                             " (" + rs.getDouble("marks") + "%)");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage());
        }
    }
    
    private void loadCourseCombo(JComboBox<String> combo) {
        combo.removeAllItems();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, cutoff FROM Courses")) {
            while (rs.next()) {
                combo.addItem(rs.getInt("id") + ": " + rs.getString("name") + 
                             " (Cutoff: " + rs.getDouble("cutoff") + "%)");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading courses: " + e.getMessage());
        }
    }
    
    private void generateMeritList(JTable table, int courseId) {
        try (PreparedStatement stmt = connection.prepareStatement(
            "SELECT s.id, s.name, s.marks, s.category, " +
            "CASE WHEN s.category = 'General' THEN s.marks " +
            "     WHEN s.category = 'OBC' THEN s.marks * 1.05 " +
            "     WHEN s.category = 'SC' THEN s.marks * 1.10 " +
            "     WHEN s.category = 'ST' THEN s.marks * 1.15 " +
            "END AS adjusted_marks " +
            "FROM Students s " +
            "JOIN Applications a ON s.id = a.student_id " +
            "WHERE a.course_id = ? AND a.status = 'APPROVED' " +
            "ORDER BY adjusted_marks DESC")) {
            stmt.setInt(1, courseId);
            
            ResultSet rs = stmt.executeQuery();
            
            DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Name", "Marks", "Category", "Adjusted Marks", "Status"}, 0);
            
            // Get course cutoff and seats
            double cutoff = 0;
            int seats = 0;
            try (PreparedStatement courseStmt = connection.prepareStatement(
                "SELECT cutoff, seats FROM Courses WHERE id = ?")) {
                courseStmt.setInt(1, courseId);
                ResultSet courseRs = courseStmt.executeQuery();
                if (courseRs.next()) {
                    cutoff = courseRs.getDouble("cutoff");
                    seats = courseRs.getInt("seats");
                }
            }
            
            int rank = 0;
            while (rs.next()) {
                double adjustedMarks = rs.getDouble("adjusted_marks");
                String status = (adjustedMarks >= cutoff && rank < seats) ? "SELECTED" : "WAITLISTED";
                if (adjustedMarks >= cutoff && rank < seats) rank++;
                
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("marks"),
                    rs.getString("category"),
                    String.format("%.2f", adjustedMarks),
                    status
                });
            }
            
            table.setModel(model);
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error generating merit list: " + e.getMessage());
        }
    }
    
    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Merit List as CSV");
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileChooser.getSelectedFile() + ".csv"))) {
                // Export approved applications
                writer.println("Student ID,Student Name,Course,Status,Marks,Category");
                
                try (Statement stmt = connection.createStatement();
                     ResultSet rs = stmt.executeQuery(
                         "SELECT s.id, s.name, c.name as course, a.status, s.marks, s.category " +
                         "FROM Applications a " +
                         "JOIN Students s ON a.student_id = s.id " +
                         "JOIN Courses c ON a.course_id = c.id " +
                         "WHERE a.status = 'APPROVED'")) {
                    while (rs.next()) {
                        writer.println(
                            rs.getInt("id") + "," +
                            rs.getString("name") + "," +
                            rs.getString("course") + "," +
                            rs.getString("status") + "," +
                            rs.getDouble("marks") + "," +
                            rs.getString("category")
                        );
                    }
                }
                
                JOptionPane.showMessageDialog(this, "Data exported successfully to CSV");
            } catch (IOException | SQLException e) {
                JOptionPane.showMessageDialog(this, "Error exporting data: " + e.getMessage());
            }
        }
    }
    
    private void loadData() {
        loadStudentData();
        loadCourseData();
        loadApplicationData();
    }
    
    private void clearFields(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CollegeAdmissionSystem().setVisible(true);
        });
    }
}