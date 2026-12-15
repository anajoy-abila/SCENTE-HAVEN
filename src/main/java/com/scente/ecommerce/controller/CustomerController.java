package com.scente.ecommerce.controller;

import com.scente.ecommerce.dto.CustomerDTO;
import com.scente.ecommerce.dto.request.UpdateCustomerRequest;
import com.scente.ecommerce.service.CustomerService;
import com.scente.ecommerce.service.AuditLogService; // <-- Import your service
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    private final CustomerService customerService;
    private final AuditLogService auditLogService; // <-- 1. Add this field


    // GET /api/v1/customers
    @GetMapping
    public ResponseEntity<Page<CustomerDTO>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(
            customerService.getAllCustomers(PageRequest.of(page, size)));
    }

    // GET /api/v1/customers/{id}
    @GetMapping("/{id}")
    public ResponseEntity<CustomerDTO> getCustomer(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getById(id));
    }

    // PUT /api/v1/customers/{id}
    @PutMapping("/{id}")
    public ResponseEntity<CustomerDTO> updateCustomer(
            @PathVariable Long id,
            @RequestBody UpdateCustomerRequest request) {
            
        CustomerDTO updatedCustomer = customerService.updateCustomer(id, request);
        
        // <-- 2. Log the update action
        // Note: Adjust the method signature to match your actual AuditLogService
        auditLogService.log(null, "UPDATE_CUSTOMER", "Customer ID " + id + " was updated by Admin.", id, null);
        
        return ResponseEntity.ok(updatedCustomer);
    }

    // DELETE /api/v1/customers/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable Long id) {
        customerService.deactivateCustomer(id);
        
        // <-- 3. Log the delete/deactivate action
        auditLogService.log(null, "DEACTIVATE_CUSTOMER", "Customer ID " + id + " was deactivated by Admin.", id, null);
        
        return ResponseEntity.ok("Customer #" + id + " has been deactivated.");
    }
}