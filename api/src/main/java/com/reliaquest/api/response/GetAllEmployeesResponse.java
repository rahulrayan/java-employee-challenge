package com.reliaquest.api.response;

import com.reliaquest.api.dto.Employee;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GetAllEmployeesResponse {

    private String status;
    private List<Employee> data;

    public GetAllEmployeesResponse(List<Employee> employeeList) {
        this.data = employeeList;
        this.status = "";
    }
}
