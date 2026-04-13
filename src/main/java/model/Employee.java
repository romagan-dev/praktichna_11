package model;

import java.time.LocalDate;

public class Employee {
    private int id;
    private String firstName;
    private String lastName;
    private Gender gender;
    private LocalDate birthDate;
    private LocalDate hireDate;
    private double salary;
    private Education education;
    private int monthlyHours;

    public Employee(int id, String firstName, String lastName, Gender gender,
          LocalDate birthDate, LocalDate hireDate,
          double salary, Education education, int monthlyHours) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.birthDate = birthDate;
        this.hireDate = hireDate;
        this.salary = salary;
        this.education = education;
        this.monthlyHours = monthlyHours;
    }

    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Gender getGender() { return gender; }
    public LocalDate getBirthDate() { return birthDate; }
    public LocalDate getHireDate() { return hireDate; }
    public double getSalary() { return salary; }
    public Education getEducation() { return education; }
    public int getMonthlyHours() { return monthlyHours; }
}