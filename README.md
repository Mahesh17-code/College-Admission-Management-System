College Admission Management System
A complete desktop application built with Core Java that automates and streamlines the entire university admission process.
It replaces error-prone manual systems with a secure, efficient, and user-friendly platform for applicants and administrators.

✨ Features
Role-Based Access Control

Administrators: Full system access; can manage courses, view all applications, and generate reports.

Admission Staff: Review applicant details, update application status, and add notes.

Applicants: Register account, fill out application forms, and check their admission status.

Applicant Management

User registration and secure login.

Dynamic application form with field validation.

Ability for applicants to view their application status.

Administrative Control

Comprehensive CRUD (Create, Read, Update, Delete) operations for managing courses and users.

Dashboard with statistics and overviews.

Secure authentication and authorization.

Data Persistence

All data is persistently stored in a MySQL database.

JDBC is used for reliable and efficient database connectivity.

🛠️ Tech Stack
Frontend: Java Swing (for the Graphical User Interface)

Backend: Core Java

Database Connectivity: JDBC API

Database: MySQL

Driver: MySQL Connector/J

📋 Prerequisites
Before you run this application, ensure you have the following installed on your machine:

Java Development Kit (JDK) version 8 or later

MySQL Server (e.g., MySQL Community Server 8.0+)

MySQL Connector/J (the JDBC driver for MySQL)

🗄️ Database Setup
Start your MySQL server.

Create a Database:

sql
CREATE DATABASE admission_system;
USE admission_system;
Create Tables: Execute the following SQL commands to create the necessary tables:

sql
-- Table for storing user login credentials
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL, -- Store hashed passwords
    role ENUM('admin', 'staff', 'applicant') NOT NULL
);

-- Table for storing applicant personal information
CREATE TABLE applicants (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    date_of_birth DATE,
    phone VARCHAR(15),
    address TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Table for storing available courses
CREATE TABLE courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(10) UNIQUE NOT NULL,
    duration INT,
    capacity INT
);

-- Table for storing applications
CREATE TABLE applications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    applicant_id INT,
    course_id INT,
    application_date DATE DEFAULT (CURRENT_DATE),
    status ENUM('Submitted', 'Under Review', 'Accepted', 'Rejected') DEFAULT 'Submitted',
    notes TEXT,
    FOREIGN KEY (applicant_id) REFERENCES applicants(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id)
);
Insert Default Admin User:

sql
-- Insert a default admin user (password should be hashed in a real application)
INSERT INTO users (username, password, role) VALUES
('admin', 'admin123', 'admin'); 
-- IMPORTANT: In the final code, passwords must be hashed using BCrypt or similar.
🔧 Installation & Setup
Clone the Repository:

bash
git clone https://github.com/your-username/college-admission-system.git
cd college-admission-system
Import the Project:

Open your preferred Java IDE (Eclipse, IntelliJ IDEA, NetBeans).

Import the project as an existing Java project.

Add MySQL Connector/J to Build Path:

Download the mysql-connector-java-8.0.x.jar file.

In your IDE, right-click on the project -> Build Path -> Configure Build Path -> Libraries -> Add External JARs -> Select the downloaded JAR file.

Configure Database Connection:

Locate the Java class responsible for database connection (e.g., DatabaseConnection.java).

Update the database URL, username, and password to match your local MySQL setup:

java
String url = "jdbc:mysql://localhost:3306/admission_system";
String user = "your_mysql_username"; // e.g., 'root'
String password = "your_mysql_password";
Run the Application:

Compile and run the Main.java or LoginWindow.java file.

🚀 How to Use
Launch the application.

Login:

Use the default admin credentials: Username: admin, Password: admin123

Or, register a new applicant account.

Navigate the Dashboard:

As an admin, you can add/view courses and manage applications.

As an applicant, you can fill out your profile and submit a new application.

📁 Project Structure
text
src/
│
├── main/
│   ├── DatabaseConnection.java  // Handles DB connection logic
│   ├── LoginWindow.java         // GUI for user login
│   ├── AdminDashboard.java      // Main dashboard for administrators
│   ├── ApplicantDashboard.java  // Dashboard for applicants
│   ├── ApplicationForm.java     // Form for submitting applications
│   ├── User.java                // Model class for User entity
│   ├── Applicant.java           // Model class for Applicant entity
│   └── ...
│
└── README.md
🤝 Contributing
Contributions, issues, and feature requests are welcome! Feel free to check the issues page.

Fork the Project

Create your Feature Branch (git checkout -b feature/AmazingFeature)

Commit your Changes (git commit -m 'Add some AmazingFeature')

Push to the Branch (git push origin feature/AmazingFeature)

Open a Pull Request

📄 License
This project is licensed under the MIT License - see the LICENSE file for details.

👨‍💻 Developer
Developed by Kamusani Mahesh.

