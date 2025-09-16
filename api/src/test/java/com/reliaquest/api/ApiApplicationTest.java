package com.reliaquest.api;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.reliaquest.api.client.impl.EmployeeApiClient;
import com.reliaquest.api.controller.impl.EmployeeController;
import com.reliaquest.api.service.impl.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ApiApplicationTest {

    @Autowired
    private EmployeeController employeeController;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeApiClient employeeApiClient;

    @Test
    void contextLoads() {
        assertNotNull(employeeController, "EmployeeController should be loaded in context");
        assertNotNull(employeeService, "EmployeeService should be loaded in context");
        assertNotNull(employeeApiClient, "employeeApiClient should be loaded in context");
    }
}
