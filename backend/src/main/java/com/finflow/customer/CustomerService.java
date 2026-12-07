package com.finflow.customer;
import com.finflow.customer.dto.CustomerRequest;
import com.finflow.customer.dto.CustomerResponse;

import com.finflow.exception.ResourceNotFoundException;
import com.finflow.exception.ConflictException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



import java.util.List;
import java.util.Locale;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email already exists");
        }

        Customer customer = new Customer(
                request.firstName().trim(),
                request.lastName().trim(),
                email
        );

        Customer savedCustomer = customerRepository.save(customer);

        return toResponse(savedCustomer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CustomerResponse updateCustomer(
            Long id, CustomerRequest request) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (customerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("Email already exists");
        }

        customer.update(
                request.firstName().trim(),
                request.lastName().trim(),
                email
        );

        customerRepository.flush();

        return toResponse(customer);
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }
}