package controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.reliaquest.api.controller.impl.EmployeeController;
import com.reliaquest.api.dto.Employee;
import com.reliaquest.api.dto.EmployeeInputData;
import com.reliaquest.api.service.IEmployeeService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    private final String empId = UUID.randomUUID().toString();
    private MockMvc mockMvc;

    @Mock
    private IEmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    @BeforeEach
    void initTestData() {
        mockMvc = MockMvcBuilders.standaloneSetup(employeeController).build();
    }

    @Test
    void getEmployeeByIdTest() throws Exception {
        Employee employee = new Employee(empId, "Sophia Turner", 65000, 25, "Designer", "sophia.turner@example.com");
        when(employeeService.getEmployeeById(empId)).thenReturn(employee);

        mockMvc.perform(get("/employees/" + empId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(empId))
                .andExpect(jsonPath("$.employee_name").value("Sophia Turner"))
                .andExpect(jsonPath("$.employee_email").value("sophia.turner@example.com"));

        verify(employeeService, times(1)).getEmployeeById(empId);
    }

    @Test
    void createEmployeeTest() throws Exception {
        EmployeeInputData input = new EmployeeInputData("Noah Davis", 80000, 30, "Analyst");
        Employee employee = new Employee(empId, "Noah Davis", 80000, 30, "Analyst", "noah.davis@example.com");

        when(employeeService.createEmployee(anyString(), anyInt(), anyInt(), anyString()))
                .thenReturn(employee);

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Noah Davis\",\"salary\":80000,\"age\":30,\"title\":\"Analyst\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(empId))
                .andExpect(jsonPath("$.employee_name").value("Noah Davis"))
                .andExpect(jsonPath("$.employee_email").value("noah.davis@example.com"));

        verify(employeeService, times(1)).createEmployee(anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    void deleteEmployeeByIdTest() throws Exception {
        when(employeeService.deleteEmployeeById(empId)).thenReturn("Noah Davis");

        mockMvc.perform(delete("/employees/" + empId))
                .andExpect(status().isOk())
                .andExpect(content().string("Noah Davis"));

        verify(employeeService, times(1)).deleteEmployeeById(empId);
    }

    @Test
    void getAllEmployeesTest() throws Exception {
        List<Employee> employeeList =
                List.of(new Employee(empId, "Emma Watson", 75000, 28, "Developer", "emma.watson@example.com"));
        when(employeeService.getAllEmployees()).thenReturn(employeeList);

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(empId))
                .andExpect(jsonPath("$[0].employee_name").value("Emma Watson"))
                .andExpect(jsonPath("$[0].employee_email").value("emma.watson@example.com"));

        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    void getEmployeesByNameTest() throws Exception {
        List<Employee> employeeList =
                List.of(new Employee(empId, "Liam Neeson", 90000, 40, "Manager", "liam.neeson@example.com"));
        when(employeeService.getEmployeesByNameSearch("Liam")).thenReturn(employeeList);

        mockMvc.perform(get("/employees/search/Liam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(empId))
                .andExpect(jsonPath("$[0].employee_name").value("Liam Neeson"))
                .andExpect(jsonPath("$[0].employee_email").value("liam.neeson@example.com"));

        verify(employeeService, times(1)).getEmployeesByNameSearch("Liam");
    }

    @Test
    void getHighestSalaryTest() throws Exception {
        Integer highestSalary = 150000;
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(highestSalary);

        mockMvc.perform(get("/employees/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").value(highestSalary));

        verify(employeeService, times(1)).getHighestSalaryOfEmployees();
    }

    @Test
    void getTopTenHighestEarningEmployeeNamesTest() throws Exception {
        List<String> topNames =
                List.of("Olivia", "Ethan", "Ava", "Mason", "Isabella", "Logan", "Mia", "Lucas", "Amelia", "James");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(topNames);

        mockMvc.perform(get("/employees/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(10))
                .andExpect(jsonPath("$[0]").value("Olivia"))
                .andExpect(jsonPath("$[9]").value("James"));

        verify(employeeService, times(1)).getTopTenHighestEarningEmployeeNames();
    }
}
