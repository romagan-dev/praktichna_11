import db.DatabaseManager;
import generator.EmployeeGenerator;
import model.Education;
import model.Employee;
import tasks.EmployeeTasks;

import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {

        System.out.println("Доступних потоків: " +
              Runtime.getRuntime().availableProcessors());

        // 1. Підготовка БД
        DatabaseManager.createTable();
        DatabaseManager.clearTable();

        // 2. Генерація 1 млн записів
        EmployeeGenerator.generate();

        // 3. Завантаження в пам'ять
        System.out.println("Завантаження даних із БД...");
        long loadStart = System.currentTimeMillis();
        List<Employee> employees = DatabaseManager.loadAll();
        System.out.printf("✓ Завантажено %,d записів за %d мс%n%n",
              employees.size(), System.currentTimeMillis() - loadStart);

        LocalDate from = LocalDate.of(2020, 1, 1);
        LocalDate to   = LocalDate.of(2024, 12, 31);

        // Виконання завдань
        EmployeeTasks.avgSalaryForPeriod(employees, from, to);      // 3.1
        EmployeeTasks.countByExperience(employees, 5);              // 3.2
        EmployeeTasks.minMaxSalary(employees);                      // 3.3
        EmployeeTasks.countByEducation(employees, Education.MASTER);// 3.4
        EmployeeTasks.countByGender(employees);                     // 3.5
        EmployeeTasks.totalHoursForPeriod(employees, from, to);     // 3.6
        EmployeeTasks.avgAgeForPeriod(employees, from, to);         // 3.7
    }
}