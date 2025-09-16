package com.reliaquest.api.controller.impl;

import com.reliaquest.api.controller.IEmployeeController;
import com.reliaquest.api.dto.Employee;
import com.reliaquest.api.dto.EmployeeInputData;
import com.reliaquest.api.service.IEmployeeService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employees")
public class EmployeeController implements IEmployeeController<Employee, EmployeeInputData> {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);

    @Autowired
    private IEmployeeService employeeService;

    @Override
    @GetMapping()
    public ResponseEntity<List<Employee>> getAllEmployees() {
        logger.info("Fetching all employees.");
        List<Employee> employees = employeeService.getAllEmployees();
        logger.info(" Total Number of Employee fetched.\t" + employees.size());
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }

    @Override
    @PostMapping()
    public ResponseEntity<Employee> createEmployee(@RequestBody EmployeeInputData createEmployee) {

        logger.info("creating  a new  employee.");
        Employee employeeResponse = employeeService.createEmployee(
                createEmployee.getName(),
                createEmployee.getSalary(),
                createEmployee.getAge(),
                createEmployee.getTitle());

        return new ResponseEntity<>(employeeResponse, HttpStatus.CREATED);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable String id) {
        logger.info("get Employee by id " + id);
        Employee employee = employeeService.getEmployeeById(id);
        return new ResponseEntity<>(employee, HttpStatus.OK);
    }

    @Override
    @GetMapping("/search/{searchString}")
    public ResponseEntity<List> getEmployeesByNameSearch(@PathVariable String searchString) {

        logger.info("get Employee by name " + searchString);
        List<Employee> employees = employeeService.getEmployeesByNameSearch(searchString);
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }

    @Override
    @GetMapping("/highestSalary")
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        logger.info("get Employee by highestSalary ");
        Integer salary = employeeService.getHighestSalaryOfEmployees();
        return new ResponseEntity<>(salary, HttpStatus.OK);
    }

    @Override
    @GetMapping("/topTenHighestEarningEmployeeNames")
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        logger.info("get topTenHighestEarningEmployeeNames ");
        List<String> empnames = employeeService.getTopTenHighestEarningEmployeeNames();
        return new ResponseEntity<>(empnames, HttpStatus.OK);
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployeeById(String id) {
        logger.info("got a request to deleteEmployeeById  " + id);
        String empName = employeeService.deleteEmployeeById(id);
        return new ResponseEntity<>(empName, HttpStatus.OK);
    }
}
