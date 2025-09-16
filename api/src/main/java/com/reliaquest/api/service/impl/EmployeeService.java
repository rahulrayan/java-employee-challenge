package com.reliaquest.api.service.impl;

import com.reliaquest.api.client.impl.IEmployeeApiClient;
import com.reliaquest.api.dto.Employee;
import com.reliaquest.api.exception.EmployeeApiClientException;
import com.reliaquest.api.exception.EmployeeCreationException;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.EmployeeServiceException;
import com.reliaquest.api.response.CreateEmployeeResponse;
import com.reliaquest.api.response.GetAllEmployeesResponse;
import com.reliaquest.api.response.GetEmployeeResponse;
import com.reliaquest.api.service.IEmployeeService;
import com.reliaquest.api.validation.InputValidationUtil;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService implements IEmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    @Autowired
    private IEmployeeApiClient employeeApiClient;

    @Override
    public List<Employee> getAllEmployees() {

        logger.info("Received request to get all the employees.");
        try {
            GetAllEmployeesResponse getEmployeeResponse = employeeApiClient.getAllEmployees();
            return getEmployeeResponse.getData();
        } catch (EmployeeApiClientException e) {
            logger.error("Error occurred while fetching all the employees. {}", e.getMessage());
            throw new EmployeeServiceException("Error fetching all employees", e);
        }
    }

    @Override
    public Employee createEmployee(String name, int salary, int age, String title) {
        logger.info(" received  a request to create new  createEmployee .");
        InputValidationUtil.validateEmployeeData(name, salary, age, title);
        try {
            CreateEmployeeResponse employeeResponse = employeeApiClient.createEmployee(name, salary, age, title);
            return employeeResponse.getData();
        } catch (EmployeeApiClientException e) {
            logger.error("Unable to create employee with name : {}", name);
            throw new EmployeeCreationException("Error creating employee", e);
        }
    }

    @Override
    public Employee getEmployeeById(String id) {
        logger.info(" received  a request to get employee by id ." + id);
        InputValidationUtil.validateInput(id, "Employee ID");

        try {
            GetEmployeeResponse employeeResponse = employeeApiClient.getEmployeeById(id);
            if (employeeResponse.getData() == null) {
                throw new EmployeeNotFoundException("Employee not found with id: " + id);
            }
            return employeeResponse.getData();
        } catch (EmployeeApiClientException e) {
            throw new EmployeeNotFoundException("Employee not found. Please provide valid id");
        }
    }

    @Override
    public List<Employee> getEmployeesByNameSearch(String empName) {

        logger.info(" received  a request to get employee by name ." + empName);
        InputValidationUtil.validateInput(empName, "Search name");
        try {
            GetAllEmployeesResponse employees = employeeApiClient.getEmployeesByNameSearch(empName);
            List<Employee> matchedEmployees = List.of();
            if (!employees.getData().isEmpty()) {
                matchedEmployees = employees.getData().stream()
                        .filter(employee ->
                                employee.getEmployeeName().toLowerCase().contains(empName.toLowerCase()))
                        .collect(Collectors.toList());
            }

            if (matchedEmployees.isEmpty()) {
                throw new EmployeeNotFoundException("No employees found for name: " + empName);
            }
            return matchedEmployees;
        } catch (EmployeeApiClientException e) {
            throw new EmployeeNotFoundException("Employee not found. Please provide valid name");
        }
    }

    @Override
    public Integer getHighestSalaryOfEmployees() {
        logger.info(" received  a request to get highest salary of employee .");
        try {
            GetAllEmployeesResponse highestSalaryOfEmployees = employeeApiClient.getHighestSalaryOfEmployees();

            Optional<Integer> highestSalary = highestSalaryOfEmployees.getData().stream()
                    .map(Employee::getEmployeeSalary)
                    .max(Integer::compareTo);
            return highestSalary.orElseThrow(() ->
                    new EmployeeServiceException("Employee list is empty, unable to determine the highest salary."));
        } catch (EmployeeApiClientException e) {
            logger.error("Error occurred while getting  highest salary of employees. {}", e.getMessage());
            throw new EmployeeServiceException("Error occurred while getting  highest salary of employees", e);
        }
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {

        logger.info(" received  a request to get highest salary of top 10 employee .");
        try {
            GetAllEmployeesResponse empResponse = employeeApiClient.getTopTenHighestEarningEmployeeNames();

            return empResponse.getData().stream()
                    .sorted((e1, e2) -> Integer.compare(e2.getEmployeeSalary(), e1.getEmployeeSalary()))
                    .limit(10)
                    .map(Employee::getEmployeeName)
                    .collect(Collectors.toList());
        } catch (EmployeeApiClientException e) {
            logger.error(
                    "Error occurred while getting  highest salary of top 10 employees with name. {}", e.getMessage());
            throw new EmployeeServiceException(
                    "Error occurred while getting  highest salary of top 10 employees with name.", e);
        }
    }

    @Override
    public String deleteEmployeeById(String id) {
        InputValidationUtil.validateInput(id, "Employee ID");
        try {
            GetEmployeeResponse employeeResponse = employeeApiClient.getEmployeeById(id);
            Employee employee = employeeResponse.getData();
            if (employee == null) {
                throw new EmployeeNotFoundException("Employee with given id cant be found");
            }

            employeeApiClient.deleteEmployee(employee.getEmployeeName());
            return employee.getEmployeeName();
        } catch (EmployeeNotFoundException e) {
            logger.error("Unable to find employee with id : {}", id);
            throw new EmployeeNotFoundException("Employee with given id cant be found");
        } catch (EmployeeApiClientException e) {
            logger.error("Error occurred while fetching employee with id");
            throw new EmployeeServiceException("Unable to find employee with id ", e);
        }
    }
}
