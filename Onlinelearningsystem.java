package onlinelearningsystem;

import java.sql.*;
import java.util.Scanner;

public class Onlinelearningsystem {

    static final String DB_URL = "jdbc:mysql://localhost:3306/OnlineLearning?useSSL=false&serverTimezone=UTC";
    static final String USER = "root";
    static final String PASS = "dbms";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {

            while (true) {
                System.out.println("\n======================================");
                System.out.println("     ONLINE LEARNING SYSTEM");
                System.out.println("======================================");
                System.out.println("1. View Students");
                System.out.println("2. Add Student");
                System.out.println("3. Update Student");
                System.out.println("4. Delete Student");
                System.out.println("5. View Courses");
                System.out.println("6. Add Course");
                System.out.println("7. Update Course");
                System.out.println("8. Delete Course");
                System.out.println("9. View Enrollments");
                System.out.println("10. Add Enrollment");
                System.out.println("11. Update Enrollment");
                System.out.println("12. Delete Enrollment");
                System.out.println("13. Exit");
                System.out.print("Enter choice: ");

                int ch = sc.nextInt();

                switch (ch) {

                    // ================= STUDENTS =================
                    case 1 -> {
                        ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM Students");
                        System.out.println("\nID | Name | Email | Course");
                        while (rs.next()) {
                            System.out.println(rs.getInt(1) + " | " +
                                    rs.getString(2) + " | " +
                                    rs.getString(3) + " | " +
                                    rs.getString(4));
                        }
                    }

                    case 2 -> {
                        PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO Students VALUES (?,?,?,?)");

                        System.out.print("Student ID: "); ps.setInt(1, sc.nextInt());
                        System.out.print("Name: "); ps.setString(2, sc.next());
                        System.out.print("Email: "); ps.setString(3, sc.next());
                        System.out.print("Course: "); ps.setString(4, sc.next());

                        ps.executeUpdate();
                        System.out.println("✅ Student Added");
                    }

                    case 3 -> {
                        System.out.print("Enter Student ID: ");
                        int id = sc.nextInt();

                        PreparedStatement ps = conn.prepareStatement(
                                "UPDATE Students SET name=?, email=?, course_enrolled=? WHERE student_id=?");

                        System.out.print("New Name: "); ps.setString(1, sc.next());
                        System.out.print("New Email: "); ps.setString(2, sc.next());
                        System.out.print("New Course: "); ps.setString(3, sc.next());
                        ps.setInt(4, id);

                        int rows = ps.executeUpdate();
                        System.out.println(rows > 0 ? "✅ Student Updated" : "❌ Student Not Found");
                    }

                    case 4 -> {
                        System.out.print("Enter Student ID: ");
                        int id = sc.nextInt();

                        PreparedStatement ps = conn.prepareStatement(
                                "DELETE FROM Students WHERE student_id=?");
                        ps.setInt(1, id);

                        int rows = ps.executeUpdate();
                        System.out.println(rows > 0 ? "❌ Student Deleted" : "⚠ No Record Found");
                    }

                    // ================= COURSES =================
                    case 5 -> {
                        ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM Courses");
                        System.out.println("\nID | Name | Instructor | Duration");
                        while (rs.next()) {
                            System.out.println(rs.getInt(1) + " | " +
                                    rs.getString(2) + " | " +
                                    rs.getString(3) + " | " +
                                    rs.getString(4));
                        }
                    }

                    case 6 -> {
                        PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO Courses VALUES (?,?,?,?)");

                        System.out.print("Course ID: "); ps.setInt(1, sc.nextInt());
                        System.out.print("Course Name: "); ps.setString(2, sc.next());
                        System.out.print("Instructor: "); ps.setString(3, sc.next());
                        System.out.print("Duration: "); ps.setString(4, sc.next());

                        ps.executeUpdate();
                        System.out.println("✅ Course Added");
                    }

                    case 7 -> {
                        System.out.print("Enter Course ID: ");
                        int id = sc.nextInt();

                        PreparedStatement ps = conn.prepareStatement(
                                "UPDATE Courses SET course_name=?, instructor=?, duration=? WHERE course_id=?");

                        System.out.print("New Name: "); ps.setString(1, sc.next());
                        System.out.print("New Instructor: "); ps.setString(2, sc.next());
                        System.out.print("New Duration: "); ps.setString(3, sc.next());
                        ps.setInt(4, id);

                        int rows = ps.executeUpdate();
                        System.out.println(rows > 0 ? "✅ Course Updated" : "❌ Course Not Found");
                    }

                    case 8 -> {
                        System.out.print("Enter Course ID: ");
                        int id = sc.nextInt();

                        PreparedStatement ps = conn.prepareStatement(
                                "DELETE FROM Courses WHERE course_id=?");
                        ps.setInt(1, id);

                        int rows = ps.executeUpdate();
                        System.out.println(rows > 0 ? "❌ Course Deleted" : "⚠ No Record Found");
                    }

                    // ================= ENROLLMENTS =================
                    case 9 -> {
                        ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM Enrollments");
                        System.out.println("\nID | StudentID | CourseID | Date");
                        while (rs.next()) {
                            System.out.println(rs.getInt(1) + " | " +
                                    rs.getInt(2) + " | " +
                                    rs.getInt(3) + " | " +
                                    rs.getDate(4));
                        }
                    }

                    case 10 -> {
                        PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO Enrollments VALUES (?,?,?,?)");

                        System.out.print("Enrollment ID: "); ps.setInt(1, sc.nextInt());
                        System.out.print("Student ID: "); ps.setInt(2, sc.nextInt());
                        System.out.print("Course ID: "); ps.setInt(3, sc.nextInt());
                        System.out.print("Date (YYYY-MM-DD): "); ps.setDate(4, Date.valueOf(sc.next()));

                        ps.executeUpdate();
                        System.out.println("✅ Enrollment Added");
                    }

                    case 11 -> {
                        System.out.print("Enter Enrollment ID: ");
                        int id = sc.nextInt();

                        PreparedStatement ps = conn.prepareStatement(
                                "UPDATE Enrollments SET student_id=?, course_id=?, enrollment_date=? WHERE enrollment_id=?");

                        System.out.print("New Student ID: "); ps.setInt(1, sc.nextInt());
                        System.out.print("New Course ID: "); ps.setInt(2, sc.nextInt());
                        System.out.print("New Date: "); ps.setDate(3, Date.valueOf(sc.next()));
                        ps.setInt(4, id);

                        int rows = ps.executeUpdate();
                        System.out.println(rows > 0 ? "✅ Enrollment Updated" : "❌ Not Found");
                    }

                    case 12 -> {
                        System.out.print("Enter Enrollment ID: ");
                        int id = sc.nextInt();

                        PreparedStatement ps = conn.prepareStatement(
                                "DELETE FROM Enrollments WHERE enrollment_id=?");
                        ps.setInt(1, id);

                        int rows = ps.executeUpdate();
                        System.out.println(rows > 0 ? "❌ Enrollment Deleted" : "⚠ No Record Found");
                    }

                    case 13 -> {
                        System.out.println("Exiting...");
                        return;
                    }

                    default -> System.out.println("Invalid choice!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}