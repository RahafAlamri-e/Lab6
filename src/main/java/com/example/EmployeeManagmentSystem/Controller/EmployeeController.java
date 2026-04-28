package com.example.EmployeeManagmentSystem.Controller;

import com.example.EmployeeManagmentSystem.Api.ApiResponse;
import com.example.EmployeeManagmentSystem.Model.Employee;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController {

    ArrayList<Employee> employees = new ArrayList<>();

    @GetMapping("/get")
    public ResponseEntity<?> getEmployees(){
        return ResponseEntity.status(200).body(employees);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addEmployee(@RequestBody @Valid Employee employee, Errors errors){
        if (errors.hasErrors()){
            String mass = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(mass);
        }
        employees.add(employee);
        return ResponseEntity.status(200).body(new ApiResponse("Employee Added Successfully"));
    }



    @PutMapping("/update/{ID}")
    public ResponseEntity<?> updateEmployee(@PathVariable String ID, @RequestBody @Valid Employee employee, Errors errors){
        if (errors.hasErrors()){
            String mass = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(mass);
        }
        for (int i = 0; i<employees.size(); i++){
            if (employees.get(i).getID().equalsIgnoreCase(ID)){
                employees.set(i,employee);
                return ResponseEntity.status(200).body(new ApiResponse("Employee Updated Successfully"));
            }
        }
        return ResponseEntity.status(400).body(new ApiResponse("Employee Not Found"));
    }



    @DeleteMapping("/delete/{ID}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String ID){
        for (int i = 0; i<employees.size(); i++){
            if (employees.get(i).getID().equalsIgnoreCase(ID)){
                employees.remove(i);
                return ResponseEntity.status(200).body(new ApiResponse("Employee Deleted Successfully"));
            }
        }
        return ResponseEntity.status(400).body(new ApiResponse("Employee Not Found"));
    }


    @GetMapping("/search-by-position/{position}")
    public ResponseEntity<?> searchByPosition(@PathVariable String position){
        ArrayList<Employee> emp = new ArrayList<>();
        if (!position.equals("supervisor") && !position.equals("coordinator")){
           return ResponseEntity.status(400).body(new ApiResponse("Position should be either supervisor or coordinator"));
        }

        for (Employee e: employees){
            if (e.getPosition().equals(position)){
                emp.add(e);
            }
        }

        if (emp.isEmpty()){
            return ResponseEntity.status(200).body(new ApiResponse("Employees with this position Not Found"));
        }

        return ResponseEntity.status(200).body(emp);
    }



    @GetMapping("/age-range/{minAge}/{maxAge}")
    public ResponseEntity<?> getByAge(@PathVariable int minAge, @PathVariable int maxAge){
        ArrayList<Employee> emp = new ArrayList<>();

        if (minAge <= 25 || maxAge <= 25 || minAge > maxAge) {
            return ResponseEntity.status(400)
                    .body(new ApiResponse("minAge and maxAge should be valid and more than 25"));
        }

        for (Employee employee : employees) {
            if (employee.getAge() >= minAge && employee.getAge() <= maxAge) {
                emp.add(employee);
            }
        }

        if (emp.isEmpty()){
            return ResponseEntity.status(200).body(new ApiResponse("Employees with this age range Not Found"));
        }

        return ResponseEntity.status(200).body(emp);
    }


    @PutMapping("/apply-for-annual-leave/{ID}")
    public ResponseEntity<?> applyForAnnualLeave(@PathVariable String ID){
        for (Employee employee : employees) {
            if (employee.getID().equalsIgnoreCase(ID)) {

                if (employee.isOnLeave()) {
                    return ResponseEntity.status(400).body(new ApiResponse("Employee is already on leave"));
                }

                if (employee.getAnnualLeave() < 1) {
                    return ResponseEntity.status(400).body(new ApiResponse("Employee does not have annual leave remaining"));
                }

                employee.setOnLeave(true);
                employee.setAnnualLeave(employee.getAnnualLeave() - 1);

                return ResponseEntity.status(200).body(new ApiResponse("Employee Applied for Annual Leave Successfully"));
            }
        }

        return ResponseEntity.status(400).body(new ApiResponse("Employee Not Found"));
    }


    @GetMapping("/no-annual-leave")
    public ResponseEntity<?> getEmployeeWithoutAnnualLeave(){
        ArrayList<Employee> employeeWithoutAnnualLeave = new ArrayList<>();
        for (Employee e: employees){
            if (e.getAnnualLeave() == 0){
                employeeWithoutAnnualLeave.add(e);
            }
        }
        if (employeeWithoutAnnualLeave.isEmpty()){
            return ResponseEntity.status(200).body(new ApiResponse("There is no Employee without Annual Leave"));
        }
        return ResponseEntity.status(200).body(employeeWithoutAnnualLeave);
    }


    @PutMapping("/promote/{employeeID}/{requesterID}")
    public ResponseEntity<?> promoteEmployee(@PathVariable String employeeID, @PathVariable String requesterID) {
        Employee employeeToPromote = null;
        Employee requester = null;

        for (Employee employee : employees) {
            if (employee.getID().equalsIgnoreCase(employeeID)) {
                employeeToPromote = employee;
            }

            if (employee.getID().equalsIgnoreCase(requesterID)) {
                requester = employee;
            }
        }

        if (employeeToPromote == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee Not Found"));
        }

        if (requester == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Requester Not Found"));
        }

        if (!requester.getPosition().equalsIgnoreCase("supervisor")) {
            return ResponseEntity.status(400).body(new ApiResponse("Requester must be a supervisor"));
        }

        if (employeeToPromote.getAge() < 30) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee age must be at least 30 years"));
        }

        if (employeeToPromote.isOnLeave()) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee must not be on leave"));
        }

        employeeToPromote.setPosition("supervisor");
        return ResponseEntity.status(200).body(new ApiResponse("Employee Promoted Successfully"));
    }

}
