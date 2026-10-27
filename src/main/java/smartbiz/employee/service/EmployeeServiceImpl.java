package smartbiz.employee.service;

import java.math.RoundingMode;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.employee.dto.EmployeeRequest;
import smartbiz.employee.dto.EmployeeResponse;
import smartbiz.employee.entity.Employee;
import smartbiz.employee.exception.DuplicateEmployeeException;
import smartbiz.employee.exception.EmployeeNotFoundException;
import smartbiz.employee.repository.EmployeeRepository;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public EmployeeResponse createEmployee(EmployeeRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmployeeException("email", email);
        }

        Employee employee = new Employee();
        applyRequest(employee, request, email);

        return EmployeeResponse.fromEntity(employeeRepository.save(employee));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(int page, int size, String search, String department,
                                                  String sortBy, String direction,
                                                  boolean includeInactive) {

        String term = blankToNull(search);
        String dept = blankToNull(department);

        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        PageRequest pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        return employeeRepository.search(term, dept, includeInactive, pageable)
                .map(EmployeeResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {

        return EmployeeResponse.fromEntity(findOrThrow(id));
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {

        Employee employee = findOrThrow(id);

        String email = request.getEmail().trim().toLowerCase();

        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateEmployeeException("email", email);
        }

        applyRequest(employee, request, email);

        return EmployeeResponse.fromEntity(employeeRepository.save(employee));
    }

    @Override
    public void deactivateEmployee(Long id) {

        Employee employee = findOrThrow(id);

        employee.setActive(false);
        employeeRepository.save(employee);
    }

    @Override
    public EmployeeResponse activateEmployee(Long id) {

        Employee employee = findOrThrow(id);

        employee.setActive(true);

        return EmployeeResponse.fromEntity(employeeRepository.save(employee));
    }

    private Employee findOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    private void applyRequest(Employee employee, EmployeeRequest request, String email) {

        employee.setName(request.getName().trim());
        employee.setPhone(request.getPhone().trim());
        employee.setEmail(email);
        employee.setDesignation(request.getDesignation().trim());
        employee.setDepartment(blankToNull(request.getDepartment()));
        employee.setJoinDate(request.getJoinDate());
        employee.setSalary(request.getSalary().setScale(2, RoundingMode.HALF_UP));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}