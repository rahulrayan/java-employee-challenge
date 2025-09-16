package client;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.reliaquest.api.client.impl.EmployeeApiClient;
import com.reliaquest.api.configuration.EmployeeUrlConfig;
import com.reliaquest.api.dto.Employee;
import com.reliaquest.api.dto.EmployeeInputData;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.RateLimitException;
import com.reliaquest.api.response.CreateEmployeeResponse;
import com.reliaquest.api.response.DeleteEmployeeResponse;
import com.reliaquest.api.response.GetAllEmployeesResponse;
import com.reliaquest.api.response.GetEmployeeResponse;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

public class EmployeeApiClientTest {

    private final String baseUrl = "http://fake-api.com/employees";

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private EmployeeUrlConfig employeeUrlConfigs;

    @InjectMocks
    private EmployeeApiClient employeeApiClient;

    @BeforeEach
    void initTestData() {
        MockitoAnnotations.openMocks(this);
        when(employeeUrlConfigs.getBaseUrl()).thenReturn(baseUrl);
        when(employeeUrlConfigs.getEmployeeResource()).thenReturn("/employee");
    }

    @Test
    void createEmployeeSuccessTest() {
        String url = baseUrl + "/employee";
        EmployeeInputData input = new EmployeeInputData("Natasha Romanoff", 95000, 32, "Lead Engineer");
        CreateEmployeeResponse mockResponse = new CreateEmployeeResponse(
                "success",
                new Employee(
                        UUID.randomUUID().toString(),
                        "Natasha Romanoff",
                        95000,
                        32,
                        "Lead Engineer",
                        "natasha.romanoff@example.com"));

        when(restTemplate.postForEntity(eq(url), any(), eq(CreateEmployeeResponse.class)))
                .thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        CreateEmployeeResponse response =
                employeeApiClient.createEmployee("Natasha Romanoff", 95000, 32, "Lead Engineer");

        assertNotNull(response);
        assertEquals("Natasha Romanoff", response.getData().getEmployeeName());
    }

    @Test
    void getAllEmployeesTooManyRequestsTest() {
        String url = baseUrl + "/employee";

        when(restTemplate.exchange(eq(url), eq(HttpMethod.GET), isNull(), eq(GetAllEmployeesResponse.class)))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.TOO_MANY_REQUESTS, "Too Many Requests", HttpHeaders.EMPTY, null, null));

        RateLimitException exception =
                assertThrows(RateLimitException.class, () -> employeeApiClient.getAllEmployees());

        assertEquals("Too many requests. Please try again later.", exception.getMessage());
    }

    @Test
    void deleteEmployeeSuccessTest() {
        String url = baseUrl + "/employee";

        DeleteEmployeeResponse mockResponse = new DeleteEmployeeResponse("success", true);

        when(restTemplate.exchange(eq(url), eq(HttpMethod.DELETE), any(), eq(DeleteEmployeeResponse.class)))
                .thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        assertDoesNotThrow(() -> employeeApiClient.deleteEmployee("Bruce Banner"));
    }

    @Test
    void getAllEmployeesSuccessTest() {
        String url = baseUrl + "/employee";
        GetAllEmployeesResponse mockResponse = new GetAllEmployeesResponse(List.of(new Employee(
                UUID.randomUUID().toString(), "Lara Croft", 85000, 29, "Architect", "lara.croft@example.com")));

        when(restTemplate.exchange(eq(url), eq(HttpMethod.GET), isNull(), eq(GetAllEmployeesResponse.class)))
                .thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        GetAllEmployeesResponse response = employeeApiClient.getAllEmployees();

        assertNotNull(response);
        assertEquals(1, response.getData().size());
        assertEquals("Lara Croft", response.getData().get(0).getEmployeeName());
    }

    @Test
    void getEmployeeByIdSuccessTest() {
        String id = UUID.randomUUID().toString();
        String url = baseUrl + "/employee/" + id;

        GetEmployeeResponse mockResponse = new GetEmployeeResponse(
                "success", new Employee(id, "Tony Stark", 120000, 40, "Engineer", "tony.stark@example.com"));

        when(restTemplate.exchange(eq(url), eq(HttpMethod.GET), isNull(), eq(GetEmployeeResponse.class)))
                .thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        GetEmployeeResponse response = employeeApiClient.getEmployeeById(id);

        assertNotNull(response);
        assertEquals("Tony Stark", response.getData().getEmployeeName());
    }

    @Test
    void createEmployeeTooManyRequestsTest() {
        String url = baseUrl + "/employee";
        EmployeeInputData input = new EmployeeInputData("Clint Barton", 70000, 33, "Specialist");

        when(restTemplate.postForEntity(eq(url), any(), eq(CreateEmployeeResponse.class)))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.TOO_MANY_REQUESTS, "Too Many Requests", HttpHeaders.EMPTY, null, null));

        RateLimitException exception = assertThrows(
                RateLimitException.class,
                () -> employeeApiClient.createEmployee("Clint Barton", 70000, 33, "Specialist"));

        assertEquals("Too many requests. Please try again later.", exception.getMessage());
    }

    @Test
    void getEmployeeByIdNotFoundTest() {
        String employeeId = UUID.randomUUID().toString();
        String url = baseUrl + "/employee/" + employeeId;

        when(restTemplate.exchange(eq(url), eq(HttpMethod.GET), isNull(), eq(GetEmployeeResponse.class)))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.NOT_FOUND, "Not Found", HttpHeaders.EMPTY, null, null));

        EmployeeNotFoundException exception =
                assertThrows(EmployeeNotFoundException.class, () -> employeeApiClient.getEmployeeById(employeeId));

        assertEquals("Employee not found. Please provide valid id.", exception.getMessage());
    }
}
