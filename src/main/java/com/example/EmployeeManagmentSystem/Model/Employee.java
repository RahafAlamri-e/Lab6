package com.example.EmployeeManagmentSystem.Model;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class Employee {
    @NotEmpty(message = "ID should not be empty!")
    @Size(min = 3, message = "ID should be more than 2 characters!")
    private String ID;

    @NotEmpty(message = "name should not be empty!")
    @Size(min = 5, message = "name should be more than 4 characters!")
    @Pattern(regexp = "^[a-zA-Z]+$", message = "name Should be characters only")
    private String name;

    @Email(message = "Email not correct!")
    private String email;

    @Pattern(regexp = "^05\\d{8}$", message = "Phone Number Should start with 05 and consists of 10 digits only")
    private String phoneNumber;

    @PositiveOrZero
    @Min(value = 26, message = "Age should be more than 25 years")
    private int age;

    @NotEmpty(message = "Position should not be Empty!")
    @Pattern(regexp = "^(supervisor|coordinator)$", message = "Position should be either supervisor or coordinator")
    private String position;

    @AssertFalse(message = "On Leave should be false")
    private boolean onLeave;

    @NotNull(message = "Hire Date should not be empty!")
    @PastOrPresent(message = "Hire Date should be past or precent")
    private LocalDate hireDate;

    @PositiveOrZero(message = "Annual leave should be positive number")
    private int AnnualLeave;
}
