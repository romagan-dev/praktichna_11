package tasks;

import model.Education;
import model.Employee;
import model.Gender;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class EmployeeTasks {

    // Кількість потоків = кількість ядер процесора
    private static final int THREADS = Runtime.getRuntime().availableProcessors();

    // Розбиття списку на рівні частини
    private static <T> List<List<T>> partition(List<T> list, int parts) {
        List<List<T>> result = new ArrayList<>();
        int size = list.size();
        int chunk = (int) Math.ceil((double) size / parts);
        for (int i = 0; i < size; i += chunk) {
            result.add(list.subList(i, Math.min(i + chunk, size)));
        }
        return result;
    }

    // ─────────────────────────────────────────────────────────────
    // 3.1 Середня ЗП за певний період (за датою найму)
    // ─────────────────────────────────────────────────────────────
    public static void avgSalaryForPeriod(List<Employee> employees,
          LocalDate from, LocalDate to) throws Exception {
        long start = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<List<Employee>> parts = partition(employees, THREADS);
        List<Future<double[]>> futures = new ArrayList<>();

        for (List<Employee> part : parts) {
            futures.add(executor.submit(() -> {
                double sum = 0;
                long count = 0;
                for (Employee e : part) {
                    LocalDate h = e.getHireDate();
                    if (!h.isBefore(from) && !h.isAfter(to)) {
                        sum += e.getSalary();
                        count++;
                    }
                }
                return new double[]{sum, count};
            }));
        }

        double totalSum = 0;
        long totalCount = 0;
        for (Future<double[]> f : futures) {
            double[] r = f.get();
            totalSum += r[0];
            totalCount += (long) r[1];
        }
        executor.shutdown();

        double avg = totalCount == 0 ? 0 : totalSum / totalCount;
        long elapsed = System.currentTimeMillis() - start;

        System.out.printf("[3.1] Середня ЗП (%s — %s): %.2f грн  | Потоки: %d мс%n",
              from, to, avg, elapsed);

        // Порівняння з parallelStream
        long ps = System.currentTimeMillis();
        double avgPs = employees.parallelStream()
              .filter(e -> !e.getHireDate().isBefore(from) && !e.getHireDate().isAfter(to))
              .mapToDouble(Employee::getSalary)
              .average().orElse(0);
        System.out.printf("[3.1] parallelStream результат: %.2f | %d мс%n",
              avgPs, System.currentTimeMillis() - ps);

        // Однопоточна версія
        long st = System.currentTimeMillis();
        double avgSingle = employees.stream()
              .filter(e -> !e.getHireDate().isBefore(from) && !e.getHireDate().isAfter(to))
              .mapToDouble(Employee::getSalary)
              .average().orElse(0);
        System.out.printf("[3.1] Однопотокова: %.2f | %d мс%n%n",
              avgSingle, System.currentTimeMillis() - st);
    }

    // ─────────────────────────────────────────────────────────────
    // 3.2 Кількість працівників з досвідом > N років
    // ─────────────────────────────────────────────────────────────
    public static void countByExperience(List<Employee> employees, int years) throws Exception {
        long start = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<List<Employee>> parts = partition(employees, THREADS);
        List<Future<Long>> futures = new ArrayList<>();
        LocalDate now = LocalDate.now();

        for (List<Employee> part : parts) {
            futures.add(executor.submit(() -> part.stream()
                  .filter(e -> Period.between(e.getHireDate(), now).getYears() > years)
                  .count()));
        }

        long total = 0;
        for (Future<Long> f : futures) total += f.get();
        executor.shutdown();

        System.out.printf("[3.2] Досвід > %d років: %,d працівників | %d мс%n%n",
              years, total, System.currentTimeMillis() - start);
    }

    // ─────────────────────────────────────────────────────────────
    // 3.3 Найвища та найнижча ЗП
    // ─────────────────────────────────────────────────────────────
    public static void minMaxSalary(List<Employee> employees) throws Exception {
        long start = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<List<Employee>> parts = partition(employees, THREADS);
        List<Future<double[]>> futures = new ArrayList<>();

        for (List<Employee> part : parts) {
            futures.add(executor.submit(() -> {
                double min = Double.MAX_VALUE, max = Double.MIN_VALUE;
                for (Employee e : part) {
                    if (e.getSalary() < min) min = e.getSalary();
                    if (e.getSalary() > max) max = e.getSalary();
                }
                return new double[]{min, max};
            }));
        }

        double min = Double.MAX_VALUE, max = Double.MIN_VALUE;
        for (Future<double[]> f : futures) {
            double[] r = f.get();
            if (r[0] < min) min = r[0];
            if (r[1] > max) max = r[1];
        }
        executor.shutdown();

        System.out.printf("[3.3] Мін ЗП: %.2f грн | Макс ЗП: %.2f грн | %d мс%n%n",
              min, max, System.currentTimeMillis() - start);
    }

    // ─────────────────────────────────────────────────────────────
    // 3.4 Кількість за освітою
    // ─────────────────────────────────────────────────────────────
    public static void countByEducation(List<Employee> employees, Education education) throws Exception {
        long start = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<List<Employee>> parts = partition(employees, THREADS);
        List<Future<Long>> futures = new ArrayList<>();

        for (List<Employee> part : parts) {
            futures.add(executor.submit(() -> part.stream()
                  .filter(e -> e.getEducation() == education)
                  .count()));
        }

        long total = 0;
        for (Future<Long> f : futures) total += f.get();
        executor.shutdown();

        System.out.printf("[3.4] Освіта %s: %,d працівників | %d мс%n%n",
              education, total, System.currentTimeMillis() - start);
    }

    // ─────────────────────────────────────────────────────────────
    // 3.5 Кількість чоловіків та жінок
    // ─────────────────────────────────────────────────────────────
    public static void countByGender(List<Employee> employees) throws Exception {
        long start = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<List<Employee>> parts = partition(employees, THREADS);
        List<Future<long[]>> futures = new ArrayList<>(); // [male, female]

        for (List<Employee> part : parts) {
            futures.add(executor.submit(() -> {
                long male = 0, female = 0;
                for (Employee e : part) {
                    if (e.getGender() == Gender.MALE) male++;
                    else female++;
                }
                return new long[]{male, female};
            }));
        }

        long male = 0, female = 0;
        for (Future<long[]> f : futures) {
            long[] r = f.get();
            male += r[0];
            female += r[1];
        }
        executor.shutdown();

        System.out.printf("[3.5] Чоловіків: %,d | Жінок: %,d | %d мс%n%n",
              male, female, System.currentTimeMillis() - start);
    }

    // ─────────────────────────────────────────────────────────────
    // 3.6 Загальна кількість годин за період
    // ─────────────────────────────────────────────────────────────
    public static void totalHoursForPeriod(List<Employee> employees,
          LocalDate from, LocalDate to) throws Exception {
        long start = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<List<Employee>> parts = partition(employees, THREADS);
        List<Future<Long>> futures = new ArrayList<>();

        // Кількість місяців у періоді
        long months = from.until(to, java.time.temporal.ChronoUnit.MONTHS) + 1;

        for (List<Employee> part : parts) {
            futures.add(executor.submit(() -> {
                long total = 0;
                for (Employee e : part) {
                    LocalDate h = e.getHireDate();
                    if (!h.isAfter(to)) {
                        total += e.getMonthlyHours() * months;
                    }
                }
                return total;
            }));
        }

        long totalHours = 0;
        for (Future<Long> f : futures) totalHours += f.get();
        executor.shutdown();

        System.out.printf("[3.6] Загальна кількість годин (%s — %s): %,d год | %d мс%n%n",
              from, to, totalHours, System.currentTimeMillis() - start);
    }

    // ─────────────────────────────────────────────────────────────
    // 3.7 Середній вік працівників за певний період
    // ─────────────────────────────────────────────────────────────
    public static void avgAgeForPeriod(List<Employee> employees,
          LocalDate from, LocalDate to) throws Exception {
        long start = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(THREADS);
        List<List<Employee>> parts = partition(employees, THREADS);
        List<Future<long[]>> futures = new ArrayList<>(); // [sumAge, count]
        LocalDate now = LocalDate.now();

        for (List<Employee> part : parts) {
            futures.add(executor.submit(() -> {
                long sumAge = 0, count = 0;
                for (Employee e : part) {
                    LocalDate h = e.getHireDate();
                    if (!h.isBefore(from) && !h.isAfter(to)) {
                        sumAge += Period.between(e.getBirthDate(), now).getYears();
                        count++;
                    }
                }
                return new long[]{sumAge, count};
            }));
        }

        long sumAge = 0, count = 0;
        for (Future<long[]> f : futures) {
            long[] r = f.get();
            sumAge += r[0];
            count += r[1];
        }
        executor.shutdown();

        double avgAge = count == 0 ? 0 : (double) sumAge / count;
        System.out.printf("[3.7] Середній вік (%s — %s): %.1f років | %d мс%n%n",
              from, to, avgAge, System.currentTimeMillis() - start);
    }
}