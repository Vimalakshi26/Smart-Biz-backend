package smartbiz.customer.service;

import org.springframework.data.domain.Page;

import smartbiz.customer.dto.CustomerRequest;
import smartbiz.customer.dto.CustomerResponse;

public interface CustomerService {

    CustomerResponse createCustomer(CustomerRequest request);

    Page<CustomerResponse> getAllCustomers(
        int page,
        int size,
        String search,
        String sortBy,
        String direction,
        boolean includeInactive);

    CustomerResponse getCustomerById(Long id);

    CustomerResponse updateCustomer(Long id, CustomerRequest request);

    void deactivateCustomer(Long id);

    CustomerResponse activateCustomer(Long id);
}