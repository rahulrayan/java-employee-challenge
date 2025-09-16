package com.reliaquest.api.client.impl;

import com.reliaquest.api.configuration.EmployeeUrlConfig;
import com.reliaquest.api.dto.Employee;
import com.reliaquest.api.dto.EmployeeDeleteRequestDto;
import com.reliaquest.api.dto.EmployeeInputData;
import com.reliaquest.api.exception.EmployeeApiClientException;
import com.reliaquest.api.exception.EmployeeDeletionException;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.RateLimitException;
import com.reliaquest.api.response.CreateEmployeeResponse;
import com.reliaquest.api.response.DeleteEmployeeResponse;
import com.reliaquest.api.response.GetAllEmployeesResponse;
import com.reliaquest.api.response.GetEmployeeResponse;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class EmployeeApiClient implements IEmployeeApiClient {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeApiClient.class);

    private final RestTemplate restTemplate;
    private final EmployeeUrlConfig employeeUrlConfigs;

    @Autowired
    public EmployeeApiClient(RestTemplate restTemplate, EmployeeUrlConfig employeeUrlConfigs) {
        this.restTemplate = restTemplate;
        this.employeeUrlConfigs = employeeUrlConfigs;
    }

    @Override
    public GetAllEmployeesResponse getAllEmployees() {

        logger.info("Received request to get all the employees.");
        try {
            String url = employeeUrlConfigs.getBaseUrl() + employeeUrlConfigs.getEmployeeResource();
            ResponseEntity<GetAllEmployeesResponse> responseEntity =
                    restTemplate.exchange(url, HttpMethod.GET, null, GetAllEmployeesResponse.class);

            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                logger.info("Successfully fetched all employees.");
                return responseEntity.getBody();
            } else {
                logger.error("Failed to fetch employees: {}", responseEntity.getStatusCode());
                throw new EmployeeApiClientException(
                        "Failed to fetch employees: " + responseEntity.getStatusCode(), null);
            }
        } catch (HttpClientErrorException.TooManyRequests e) {
            throw new RateLimitException("Too many requests. Please try again later.");
        } catch (EmployeeApiClientException e) {
            logger.error("Error while fetching all employees records ", e);
            throw new EmployeeApiClientException("Error while fetching all employees records", e);
        }
    }

    @Override
    public CreateEmployeeResponse createEmployee(String name, int salary, int age, String title) {

        logger.info("Received request to create new Employee.");
        EmployeeInputData employeeData = new EmployeeInputData(name, salary, age, title);
        String url = employeeUrlConfigs.getBaseUrl() + employeeUrlConfigs.getEmployeeResource();
        logger.info("Creating employee with name: {}, salary: {}, age: {} at URL: {}", name, salary, age, url);

        HttpEntity<EmployeeInputData> requestEntity = new HttpEntity<>(employeeData, null);

        try {
            ResponseEntity<CreateEmployeeResponse> responseEntity =
                    restTemplate.postForEntity(url, requestEntity, CreateEmployeeResponse.class);

            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                logger.info("Successfully created employee.");
                return responseEntity.getBody();
            } else {
                logger.error("Failed to create employee: {}", responseEntity.getStatusCode());
                throw new EmployeeApiClientException("Failed to create employee: " + responseEntity.getStatusCode());
            }
        } catch (HttpClientErrorException.TooManyRequests e) {
            logger.warn("Rate limit exceeded while creating an employee: {}", e.getMessage());
            throw new RateLimitException("Too many requests. Please try again later.");
        } catch (Exception e) {
            logger.error("Unexpected error while creating employee", e);
            throw new EmployeeApiClientException("Unexpected error while creating employee", e);
        }
    }

    @Override
    public GetEmployeeResponse getEmployeeById(String id) {

        logger.info("Received request to get an Employee with id ." + id);
        try {
            String url = employeeUrlConfigs.getBaseUrl() + employeeUrlConfigs.getEmployeeResource() + "/" + id;
            ResponseEntity<GetEmployeeResponse> responseEntity =
                    restTemplate.exchange(url, HttpMethod.GET, null, GetEmployeeResponse.class);

            if (HttpStatus.OK == responseEntity.getStatusCode()) {

                return responseEntity.getBody();
            } else {
                logger.error("Failed to fetch employee with id  {}", responseEntity.getStatusCode());
                throw new EmployeeApiClientException(
                        "Failed to fetch employee with id  " + responseEntity.getStatusCode(), null);
            }
        } catch (HttpClientErrorException.NotFound e) {
            logger.warn("Employee not found: {}", e.getResponseBodyAsString());
            throw new EmployeeNotFoundException("Employee not found. Please provide valid id.");
        } catch (HttpClientErrorException.TooManyRequests e) {
            logger.warn("Rate limit exceeded while fetching an employee: {}", e.getMessage());
            throw new RateLimitException("Too many requests. Please try again later.");
        } catch (Exception e) {
            logger.error("Error while fetching employee with ID: {}", id, e);
            throw new EmployeeApiClientException("Error while fetching employee with id: " + id, e);
        }
    }

    @Override
    public GetAllEmployeesResponse getEmployeesByNameSearch(String name) {

        logger.info(" Received  a request to search employees by name ." + name);

        try {
            String url = employeeUrlConfigs.getBaseUrl() + employeeUrlConfigs.getEmployeeResource();
            ResponseEntity<GetAllEmployeesResponse> responseEntity =
                    restTemplate.exchange(url, HttpMethod.GET, null, GetAllEmployeesResponse.class);
            if (responseEntity.getStatusCode() == HttpStatus.OK) {

                List<Employee> employees = responseEntity.getBody().getData();

                return responseEntity.getBody();
            } else {
                logger.error("Failed to fetch employees: {}", responseEntity.getStatusCode());
                throw new EmployeeApiClientException(
                        "Failed to fetch employees: with given name " + responseEntity.getStatusCode(), null);
            }
        } catch (HttpClientErrorException.TooManyRequests e) {
            throw new RateLimitException("Too many requests. Please try again later.");
        } catch (EmployeeApiClientException e) {
            logger.error("Error while fetching all employees records ", e);
            throw new EmployeeApiClientException("Error while fetching all employees records", e);
        }
    }

    @Override
    public GetAllEmployeesResponse getHighestSalaryOfEmployees() {
        logger.info(" Received  a request to getHighestSalaryOfEmployees");
        try {
            String url = employeeUrlConfigs.getBaseUrl() + employeeUrlConfigs.getEmployeeResource();
            ResponseEntity<GetAllEmployeesResponse> responseEntity =
                    restTemplate.exchange(url, HttpMethod.GET, null, GetAllEmployeesResponse.class);

            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                logger.info("Successfully fetched  employee with highest salary.");
                return responseEntity.getBody();
            } else {
                logger.error("Failed to fetch employee with highest salary : {}", responseEntity.getStatusCode());
                throw new EmployeeApiClientException(
                        "Failed to fetch employee with highest salary " + responseEntity.getStatusCode(), null);
            }
        } catch (HttpClientErrorException.TooManyRequests e) {
            throw new RateLimitException("Too many requests. Please try again later.");
        } catch (EmployeeApiClientException e) {
            logger.error("Error while fetching highest salary of employee ", e);
            throw new EmployeeApiClientException("Error while fetching highest salary of employee", e);
        }
    }

    @Override
    public GetAllEmployeesResponse getTopTenHighestEarningEmployeeNames() {
        logger.info(" Received  a request to getHighestSalary of top 10 employess");

        try {
            String url = employeeUrlConfigs.getBaseUrl() + employeeUrlConfigs.getEmployeeResource();
            ResponseEntity<GetAllEmployeesResponse> responseEntity =
                    restTemplate.exchange(url, HttpMethod.GET, null, GetAllEmployeesResponse.class);
            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                logger.info("Successfully fetched top 10 employee with highest salary.");
                return responseEntity.getBody();
            } else {
                logger.error(
                        "Failed to fetch top 10 employee  with highest salary : {}", responseEntity.getStatusCode());
                throw new EmployeeApiClientException(
                        "Failed to fetch top 10 employee employee with highest salary "
                                + responseEntity.getStatusCode(),
                        null);
            }

        } catch (HttpClientErrorException.TooManyRequests e) {
            throw new RateLimitException("Too many requests. Please try again later.");
        } catch (EmployeeApiClientException e) {
            logger.error("Error while fetching highest salary of top 10 employee ", e);
            throw new EmployeeApiClientException("Error while fetching highest salary of top 10 employee", e);
        }
    }

    @Override
    public void deleteEmployee(String name) {
        logger.info(" Received  a request to delete employee");

        try {
            EmployeeDeleteRequestDto employeeDeleteRequest = new EmployeeDeleteRequestDto(name);
            HttpEntity<EmployeeDeleteRequestDto> requestEntity = new HttpEntity<>(employeeDeleteRequest);
            String url = employeeUrlConfigs.getBaseUrl() + employeeUrlConfigs.getEmployeeResource();
            ResponseEntity<DeleteEmployeeResponse> responseEntity =
                    restTemplate.exchange(url, HttpMethod.DELETE, requestEntity, DeleteEmployeeResponse.class);
            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                if (responseEntity.getBody() != null
                        && responseEntity.getBody().getData().equals(false)) {
                    logger.error(
                            "Failed to delete employee: {} with status ",
                            responseEntity.getBody().getStatus());
                    throw new EmployeeDeletionException("Error while deleting employee with NAME: " + name);
                }
                logger.info(
                        "Successfully deleted employee with NAME: {}, Response: {}", name, responseEntity.getBody());
            }
        } catch (HttpClientErrorException.TooManyRequests e) {
            logger.warn("Rate limit exceeded while deleting an employee: {}", e.getMessage());
            throw new RateLimitException("Too many requests. Please try again later.");
        } catch (Exception e) {
            logger.error("Error while deleting employee with NAME: {}", name, e);
            throw new EmployeeApiClientException("Error while deleting employee with NAME: " + name, e);
        }
    }
}
