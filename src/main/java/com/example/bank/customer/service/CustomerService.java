package com.example.bank.customer.service;

import com.example.bank.customer.domain.Customer;
import com.example.bank.customer.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CustomerService {
    private final CustomerRepository customers;

    public CustomerService(CustomerRepository customers) { this.customers = customers; }

    @Transactional
    public Customer create(String id, String name, String country, Customer.KycStatus kyc, Customer.RiskLevel risk) {
        if (customers.existsById(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Customer already exists");
        return customers.save(new Customer(id, name, country, kyc, risk));
    }

    @Transactional(readOnly = true)
    public Customer get(String id) {
        return customers.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
    }

    @Transactional
    public Customer updateCompliance(String id, Customer.Status status, Customer.KycStatus kyc, Customer.RiskLevel risk) {
        Customer customer = get(id);
        customer.updateCompliance(status, kyc, risk);
        return customer;
    }
}
