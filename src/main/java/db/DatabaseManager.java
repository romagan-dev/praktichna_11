package db;

import model.Education;
import model.Employee;
import model.Gender;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private static final String URL = "jdbc:h2:./employees_db;DB_CLOSE_DELAY=-1";
    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, "sa", "");
        }
        return connection;
    }

    public static void createTable() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS employees (
                    id INT PRIMARY KEY,
                    first_name VARCHAR(50),
                    last_name VARCHAR(50),
                    gender VARCHAR(10),
                    birth_date DATE,
                    hire_date DATE,
                    salary DOUBLE,
                    education VARCHAR(20),
                    monthly_hours INT
                )
                """;
        try (Statement stmt = getConnection().createStatement()) {
            stmt.execute(sql);
            System.out.println("Таблицю створено.");
        }
    }

    public static void clearTable() throws SQLException {
        try (Statement stmt = getConnection().createStatement()) {
            stmt.execute("DELETE FROM employees");
        }
    }

    public static List<Employee> loadAll() throws SQLException {
        List<Employee> list = new ArrayList<>(1_000_000);
        String sql = "SELECT * FROM employees";
        try (Statement stmt = getConnection().createStatement();
              ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private static Employee mapRow(ResultSet rs) throws SQLException {
        return new Employee(
              rs.getInt("id"),
              rs.getString("first_name"),
              rs.getString("last_name"),
              Gender.valueOf(rs.getString("gender")),
              rs.getDate("birth_date").toLocalDate(),
              rs.getDate("hire_date").toLocalDate(),
              rs.getDouble("salary"),
              Education.valueOf(rs.getString("education")),
              rs.getInt("monthly_hours")
        );
    }
}