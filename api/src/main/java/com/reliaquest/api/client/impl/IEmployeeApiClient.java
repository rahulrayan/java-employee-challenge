package com.reliaquest.api.client.impl;

import com.reliaquest.api.response.CreateEmployeeResponse;
import com.reliaquest.api.response.GetAllEmployeesResponse;
import com.reliaquest.api.response.GetEmployeeResponse;

public interface IEmployeeApiClient {

    GetAllEmployeesResponse getAllEmployees();

    CreateEmployeeResponse createEmployee(String name, int salary, int age, String title);

    GetEmployeeResponse getEmployeeById(String id);

    GetAllEmployeesResponse getEmployeesByNameSearch(String name);

    GetAllEmployeesResponse getHighestSalaryOfEmployees();

    GetAllEmployeesResponse getTopTenHighestEarningEmployeeNames();

    void deleteEmployee(String name);
}
