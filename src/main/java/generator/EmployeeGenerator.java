package generator;

import com.github.javafaker.Faker;
import db.DatabaseManager;
import model.Education;
import model.Gender;

import java.sql.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class EmployeeGenerator {

    private static final int TOTAL = 1_000_000;
    private static final int BATCH_SIZE = 5_000;

    public static void generate() throws SQLException {
        Faker faker = new Faker();
        Random random = new Random();
        Education[] educations = Education.values();
        Gender[] genders = Gender.values();

        String sql = """
                INSERT INTO employees
                (id, first_name, last_name, gender, birth_date,
                 hire_date, salary, education, monthly_hours)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        Connection conn = DatabaseManager.getConnection();
        conn.setAutoCommit(false);

        System.out.println("Генерація " + TOTAL + " записів...");
        long start = System.currentTimeMillis();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= TOTAL; i++) {

                // Дата народження: від 22 до 65 років тому
                LocalDate birthDate = faker.date()
                      .birthday(22, 65)
                      .toInstant()
                      .atZone(ZoneId.systemDefault())
                      .toLocalDate();

                // Дата найму: від 1 до 20 років тому
                LocalDate hireDate = LocalDate.now()
                      .minusDays(random.nextInt(365 * 20));

                double salary = 15000 + random.nextInt(135000); // 15k - 150k
                Gender gender = genders[random.nextInt(2)];
                Education education = educations[random.nextInt(educations.length)];
                int monthlyHours = 100 + random.nextInt(80); // 100-180 год/міс

                ps.setInt(1, i);
                ps.setString(2, faker.name().firstName());
                ps.setString(3, faker.name().lastName());
                ps.setString(4, gender.name());
                ps.setDate(5, Date.valueOf(birthDate));
                ps.setDate(6, Date.valueOf(hireDate));
                ps.setDouble(7, salary);
                ps.setString(8, education.name());
                ps.setInt(9, monthlyHours);

                ps.addBatch();

                if (i % BATCH_SIZE == 0) {
                    ps.executeBatch();
                    conn.commit();
                    System.out.printf("\r  Вставлено: %,d / %,d", i, TOTAL);
                }
            }
            ps.executeBatch();
            conn.commit();
        }

        conn.setAutoCommit(true);
        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("%n✓ Генерацію завершено за %.2f сек.%n", elapsed / 1000.0);
    }
}