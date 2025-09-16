package com.reliaquest.api.service;

import com.reliaquest.api.dto.Employee;
import java.util.List;

public interface IEmployeeService {

    List<Employee> getAllEmployees();

    Employee createEmployee(String name, int salary, int age, String title);

    Employee getEmployeeById(String id);

    List<Employee> getEmployeesByNameSearch(String searchString);

    Integer getHighestSalaryOfEmployees();

    List<String> getTopTenHighestEarningEmployeeNames();

    String deleteEmployeeById(String id);
}
