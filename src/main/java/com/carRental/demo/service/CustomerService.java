package com.carRental.demo.service;

import com.carRental.demo.entity.Customer;
import com.carRental.demo.enums.Role;
import com.carRental.demo.repository.CustomerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository,PasswordEncoder passwordEncoder){
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Customer> getAllCustomers(){
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Long id){
        return customerRepository.findById(id).
                orElseThrow(()-> new RuntimeException("Customer not found with id " + id));
    }

    public Customer saveCustomer(Customer customer){
        String email = customer.getEmail();
        if(customerRepository.existsByEmail(email)){
            throw new RuntimeException("Customer already exists, try using another email");
        }

        return customerRepository.save(customer);
    }

    public Customer registerCustomer(Customer customer){
        String email = customer.getEmail();
        if(customerRepository.existsByEmail(email)){
            throw new RuntimeException("This customer already exists");
        }
        customer.setRole(Role.CUSTOMER);
        customer.setCreatedAt(LocalDateTime.now());
        customer.setPassword(passwordEncoder.encode(customer.getPassword()));
        return customerRepository.save(customer);
    }

    public Customer getCustomerByEmail(String email){
        return customerRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("Customer not found with email " + email));
    }

    public Customer updateCustomer(Long id, Customer customer){
        Customer existing = getCustomerById(id);
        existing.setFullName(customer.getFullName());
        existing.setPhone(customer.getPhone());
        existing.setAddress(customer.getAddress());
        existing.setDriverLicenseNo(customer.getDriverLicenseNo());

        return customerRepository.save(existing);
    }

    public void deleteCustomer(Long id){
        customerRepository.deleteById(id);
    }
}
