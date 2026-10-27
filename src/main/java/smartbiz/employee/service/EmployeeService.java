package smartbiz.employee.service;

import org.springframework.data.domain.Page;

import smartbiz.employee.dto.EmployeeRequest;
import smartbiz.employee.dto.EmployeeResponse;

public interface EmployeeService {

    EmployeeResponse createEmployee(EmployeeRequest request);

    Page<EmployeeResponse> getAllEmployees(int page, int size, String search, String department,
                                           String sortBy, String direction, boolean includeInactive);

    EmployeeResponse getEmployeeById(Long id);

    EmployeeResponse updateEmployee(Long id, EmployeeRequest request);

    void deactivateEmployee(Long id);

    EmployeeResponse activateEmployee(Long id);
}