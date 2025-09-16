package com.reliaquest.api.response;

import com.reliaquest.api.dto.Employee;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateEmployeeResponse {

    private String status;
    private Employee data;
}
