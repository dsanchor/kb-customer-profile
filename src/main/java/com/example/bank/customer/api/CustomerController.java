package com.example.bank.customer.api;

import com.example.bank.customer.domain.Customer;
import com.example.bank.customer.service.CustomerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {
    public record CreateCustomer(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,40}") String id,
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Pattern(regexp = "[A-Z]{2}") String countryCode,
        @NotNull Customer.KycStatus kycStatus,
        @NotNull Customer.RiskLevel riskLevel) {}
    public record ComplianceUpdate(@NotNull Customer.Status status, @NotNull Customer.KycStatus kycStatus,
                                   @NotNull Customer.RiskLevel riskLevel) {}

    private final CustomerService service;
    public CustomerController(CustomerService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<Customer> create(@Valid @RequestBody CreateCustomer request) {
        Customer customer = service.create(request.id(), request.fullName(), request.countryCode(), request.kycStatus(), request.riskLevel());
        return ResponseEntity.created(URI.create("/api/v1/customers/" + customer.getId())).body(customer);
    }

    @GetMapping("/{id}")
    public Customer get(@PathVariable String id) { return service.get(id); }

    @PutMapping("/{id}/compliance")
    public Customer updateCompliance(@PathVariable String id, @Valid @RequestBody ComplianceUpdate request) {
        return service.updateCompliance(id, request.status(), request.kycStatus(), request.riskLevel());
    }
}
