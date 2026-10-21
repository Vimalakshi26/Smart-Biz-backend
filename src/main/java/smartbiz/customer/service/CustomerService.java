package smartbiz.customer.service;

import smartbiz.customer.dto.CustomerRequest;
import smartbiz.customer.dto.CustomerResponse;
import org.springframework.data.domain.Page;

public interface CustomerService {

    CustomerResponse createCustomer(CustomerRequest request);

    Page<CustomerResponse> getAllCustomers(
        int page,
        int size,
        String search,
        String sortBy,
        String direction);

    CustomerResponse getCustomerById(Long id);

    CustomerResponse updateCustomer(Long id, CustomerRequest request);

    void deleteCustomer(Long id);
}