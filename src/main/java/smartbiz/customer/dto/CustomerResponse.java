package smartbiz.customer.dto;

import smartbiz.customer.entity.Customer;

public class CustomerResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;

    public CustomerResponse(Long id, String name, String email,
                            String phone, String address) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
            customer.getId(),
            customer.getName(),
            customer.getEmail(),
            customer.getPhone(),
            customer.getAddress()
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }
}