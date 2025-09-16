package service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.client.impl.IEmployeeApiClient;
import com.reliaquest.api.dto.Employee;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.EmployeeServiceException;
import com.reliaquest.api.response.CreateEmployeeResponse;
import com.reliaquest.api.response.GetAllEmployeesResponse;
import com.reliaquest.api.response.GetEmployeeResponse;
import com.reliaquest.api.service.impl.EmployeeService;
import com.reliaquest.api.validation.InputValidationUtil;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private IEmployeeApiClient employeeApiClient;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee1;
    private Employee employee2;
    private List<Employee> employeeList;

    @BeforeEach
    void initTestData() {
        employee1 = new Employee(
                UUID.randomUUID().toString(),
                "Michael Johnson",
                95000,
                31,
                "Backend Developer",
                "michael.johnson@company.com");
        employee2 = new Employee(
                UUID.randomUUID().toString(),
                "Laura Williams",
                130000,
                29,
                "Lead Architect",
                "laura.williams@company.com");

        employeeList = Arrays.asList(employee1, employee2);
    }

    @Test
    void getEmployeeByIdSuccessTest() {
        String employeeId = UUID.randomUUID().toString();
        Employee expectedEmployee =
                new Employee(employeeId, "Samantha Green", 115000, 33, "Project Manager", "samantha.green@company.com");
        GetEmployeeResponse responseDto = new GetEmployeeResponse("success", expectedEmployee);

        when(employeeApiClient.getEmployeeById(employeeId)).thenReturn(responseDto);

        Employee result = employeeService.getEmployeeById(employeeId);

        assertNotNull(result);
        assertEquals(employeeId, result.getId());
        assertEquals("Samantha Green", result.getEmployeeName());
        assertEquals("samantha.green@company.com", result.getEmployeeEmail());

        verify(employeeApiClient, times(1)).getEmployeeById(employeeId);
    }

    @Test
    void getEmployeeByIdEmployeeNotFoundTest() {
        String employeeId = UUID.randomUUID().toString();

        when(employeeApiClient.getEmployeeById(employeeId))
                .thenThrow(new EmployeeNotFoundException("Employee not found"));

        EmployeeNotFoundException thrown =
                assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(employeeId));

        assertEquals("Employee not found", thrown.getMessage());

        verify(employeeApiClient, times(1)).getEmployeeById(employeeId);
    }

    @Test
    void getHighestSalaryOfEmployeesSuccessTest() {
        GetAllEmployeesResponse responseDto = new GetAllEmployeesResponse(employeeList);
        when(employeeApiClient.getHighestSalaryOfEmployees()).thenReturn(responseDto);

        Integer highestSalary = employeeService.getHighestSalaryOfEmployees();

        assertEquals(130000, highestSalary);
        verify(employeeApiClient, times(1)).getHighestSalaryOfEmployees();
    }

    @Test
    void getHighestSalaryOfEmployeesNoEmployeesTest() {
        GetAllEmployeesResponse responseDto = new GetAllEmployeesResponse(List.of());
        when(employeeApiClient.getHighestSalaryOfEmployees()).thenReturn(responseDto);

        assertThrows(EmployeeServiceException.class, () -> employeeService.getHighestSalaryOfEmployees());
        verify(employeeApiClient, times(1)).getHighestSalaryOfEmployees();
    }

    @Test
    void getTopTenHighestEarningEmployeeNamesSuccessTest() {
        GetAllEmployeesResponse responseDto = new GetAllEmployeesResponse(employeeList);
        when(employeeApiClient.getTopTenHighestEarningEmployeeNames()).thenReturn(responseDto);

        List<String> topEarningEmployees = employeeService.getTopTenHighestEarningEmployeeNames();

        assertNotNull(topEarningEmployees);
        assertEquals(2, topEarningEmployees.size());
        assertEquals("Laura Williams", topEarningEmployees.get(0));
        verify(employeeApiClient, times(1)).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    void getAllEmployeesSuccessTest() {
        GetAllEmployeesResponse responseDto = new GetAllEmployeesResponse(employeeList);
        when(employeeApiClient.getAllEmployees()).thenReturn(responseDto);

        List<Employee> result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(employeeApiClient, times(1)).getAllEmployees();
    }

    @Test
    void getAllEmployeesIntegrationFailureTest() {
        when(employeeApiClient.getAllEmployees()).thenThrow(new EmployeeServiceException("Integration error"));

        assertThrows(EmployeeServiceException.class, () -> employeeService.getAllEmployees());
        verify(employeeApiClient, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameSearchSuccessTest() {
        String searchName = "Mi";
        String employeeId1 = UUID.randomUUID().toString();
        String employeeId2 = UUID.randomUUID().toString();

        List<Employee> employees = List.of(
                new Employee(
                        employeeId1, "Michael Johnson", 95000, 31, "Backend Developer", "michael.johnson@company.com"),
                new Employee(employeeId2, "Mikey Brown", 88000, 27, "Fullstack Developer", "mikey.brown@company.com"));

        GetAllEmployeesResponse responseDto = new GetAllEmployeesResponse(employees);

        when(employeeApiClient.getEmployeesByNameSearch(searchName)).thenReturn(responseDto);

        List<Employee> result = employeeService.getEmployeesByNameSearch(searchName);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.get(0).getEmployeeName().toLowerCase().contains(searchName.toLowerCase()));
        assertTrue(result.get(1).getEmployeeName().toLowerCase().contains(searchName.toLowerCase()));

        verify(employeeApiClient, times(1)).getEmployeesByNameSearch(searchName);
    }

    @Test
    void getEmployeesByNameSearchNoMatchTest() {
        String searchName = "Nonexistent";

        when(employeeApiClient.getEmployeesByNameSearch(searchName))
                .thenThrow(new EmployeeNotFoundException("No employees found for name"));

        EmployeeNotFoundException thrown = assertThrows(
                EmployeeNotFoundException.class, () -> employeeService.getEmployeesByNameSearch(searchName));
        assertEquals("No employees found for name", thrown.getMessage());
    }

    @Test
    void getTopTenHighestEarningEmployeeNamesEmptyListTest() {
        GetAllEmployeesResponse responseDto = new GetAllEmployeesResponse(Collections.emptyList());

        when(employeeApiClient.getTopTenHighestEarningEmployeeNames()).thenReturn(responseDto);

        List<String> result = employeeService.getTopTenHighestEarningEmployeeNames();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(employeeApiClient, times(1)).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    void createEmployeeSuccessTest() {
        String employeeId = UUID.randomUUID().toString();

        Employee newEmployee =
                new Employee(employeeId, "Olivia Parker", 98000, 30, "QA Lead", "olivia.parker@company.com");
        CreateEmployeeResponse response = new CreateEmployeeResponse("success", newEmployee);

        when(employeeApiClient.createEmployee("Olivia Parker", 98000, 30, "QA Lead"))
                .thenReturn(response);

        try (MockedStatic<InputValidationUtil> mockedValidation = mockStatic(InputValidationUtil.class)) {
            mockedValidation
                    .when(() -> InputValidationUtil.validateEmployeeData(anyString(), anyInt(), anyInt(), anyString()))
                    .thenAnswer(invocation -> null);

            Employee createdEmployee = employeeService.createEmployee("Olivia Parker", 98000, 30, "QA Lead");

            assertNotNull(createdEmployee);
            assertEquals("Olivia Parker", createdEmployee.getEmployeeName());
            assertEquals("olivia.parker@company.com", createdEmployee.getEmployeeEmail());
            assertNotNull(createdEmployee.getId());

            verify(employeeApiClient, times(1)).createEmployee("Olivia Parker", 98000, 30, "QA Lead");
        }
    }

    @Test
    void createEmployeeInvalidNameTest() {
        assertThrows(IllegalArgumentException.class, () -> employeeService.createEmployee("", 50000, 25, "Developer"));
    }

    @Test
    void deleteEmployeeByIdSuccessTest() {
        String employeeId = employee1.getId();

        when(employeeApiClient.getEmployeeById(employeeId)).thenReturn(new GetEmployeeResponse("", employee1));
        doNothing().when(employeeApiClient).deleteEmployee(employee1.getEmployeeName());

        String deletedEmployeeName = employeeService.deleteEmployeeById(employeeId);

        assertEquals(employee1.getEmployeeName(), deletedEmployeeName);
        verify(employeeApiClient, times(1)).deleteEmployee(employee1.getEmployeeName());
    }

    @Test
    void deleteEmployeeByIdNotFoundTest() {
        String nonExistentId = UUID.randomUUID().toString();

        when(employeeApiClient.getEmployeeById(nonExistentId))
                .thenThrow(new EmployeeServiceException("Employee not found"));

        assertThrows(EmployeeServiceException.class, () -> employeeService.deleteEmployeeById(nonExistentId));
        verify(employeeApiClient, times(1)).getEmployeeById(nonExistentId);
    }
}
