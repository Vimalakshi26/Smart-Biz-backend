
package smartbiz.customer.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.customer.dto.CustomerRequest;
import smartbiz.customer.dto.CustomerResponse;
import smartbiz.customer.entity.Customer;
import smartbiz.customer.exception.CustomerNotFoundException;
import smartbiz.customer.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public CustomerResponse createCustomer(CustomerRequest request) {

        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "A customer with this email already exists");
        }

        Customer customer = new Customer(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getAddress());

        Customer savedCustomer = customerRepository.save(customer);

        return CustomerResponse.from(savedCustomer);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> getAllCustomers(
            int page,
            int size,
            String search,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Customer> customers;

        if (search == null || search.isBlank()) {
            customers = customerRepository.findAll(pageable);
        } else {
            customers = customerRepository
                    .findByNameContainingIgnoreCase(search, pageable);
        }

        return customers.map(CustomerResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with ID: " + id));

        return CustomerResponse.from(customer);
    }

    @Override
    public CustomerResponse updateCustomer(
            Long id, CustomerRequest request) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with ID: " + id));

        boolean emailUsedByAnotherCustomer = customerRepository.findByEmail(request.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .isPresent();

        if (emailUsedByAnotherCustomer) {
            throw new IllegalArgumentException(
                    "A customer with this email already exists");
        }

        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());

        Customer updatedCustomer = customerRepository.save(customer);

        return CustomerResponse.from(updatedCustomer);
    }

    @Override
    public void deleteCustomer(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with ID: " + id));

        customerRepository.delete(customer);
    }
}
