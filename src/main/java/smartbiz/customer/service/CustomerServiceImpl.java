package smartbiz.customer.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import smartbiz.customer.dto.CustomerRequest;
import smartbiz.customer.dto.CustomerResponse;
import smartbiz.customer.entity.Customer;
import smartbiz.customer.exception.CustomerNotFoundException;
import smartbiz.customer.exception.DuplicateCustomerException;
import smartbiz.customer.repository.CustomerRepository;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public CustomerResponse createCustomer(CustomerRequest request) {

        String email = request.getEmail().trim().toLowerCase();
        String phone = request.getPhone().trim();

        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateCustomerException("email", email);
        }

        if (customerRepository.existsByPhone(phone)) {
            throw new DuplicateCustomerException("phone", phone);
        }

        Customer customer = new Customer(
                request.getName().trim(),
                email,
                phone,
                blankToNull(request.getAddress()));

        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> getAllCustomers(
            int page,
            int size,
            String search,
            String sortBy,
            String direction,
            boolean includeInactive) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return customerRepository
                .search(blankToNull(search), includeInactive, pageable)
                .map(CustomerResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {

        return CustomerResponse.from(findOrThrow(id));
    }

    @Override
    public CustomerResponse updateCustomer(
            Long id, CustomerRequest request) {

        Customer customer = findOrThrow(id);

        String email = request.getEmail().trim().toLowerCase();
        String phone = request.getPhone().trim();

        if (customerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateCustomerException("email", email);
        }

        if (customerRepository.existsByPhoneAndIdNot(phone, id)) {
            throw new DuplicateCustomerException("phone", phone);
        }

        customer.setName(request.getName().trim());
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setAddress(blankToNull(request.getAddress()));

        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Override
    public void deactivateCustomer(Long id) {

        Customer customer = findOrThrow(id);

        customer.setActive(false);
        customerRepository.save(customer);
    }

    @Override
    public CustomerResponse activateCustomer(Long id) {

        Customer customer = findOrThrow(id);

        customer.setActive(true);

        return CustomerResponse.from(customerRepository.save(customer));
    }

    private Customer findOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}