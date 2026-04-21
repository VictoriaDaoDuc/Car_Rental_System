package com.example.carrental.service;

import com.example.carrental.model.Customer;
import com.example.carrental.model.Owner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private OwnerService ownerService;

    @Autowired
    private CustomerService customerService;

    public String getNameByEmailAndRole(String email, String role) {
        if ("OWNER".equals(role)) {
            return ownerService.findByEmail(email)
                    .map(Owner::getName)
                    .orElse("Owner");
        } else if ("CUSTOMER".equals(role)) {
            return customerService.findByEmail(email)
                    .map(Customer::getName)
                    .orElse("Customer");
        }
        return "User";
    }
    public Long getIdByEmailAndRole(String email, String role) {
        if ("OWNER".equals(role)) {
            return ownerService.findByEmail(email)
                    .map(Owner::getId)
                    .orElseThrow(() -> new RuntimeException("Owner not found with email: " + email));
        } else if ("CUSTOMER".equals(role)) {
            return customerService.findByEmail(email)
                    .map(Customer::getId)
                    .orElseThrow(() -> new RuntimeException("Customer not found with email: " + email));
        }
        throw new IllegalArgumentException("Unsupported role: " + role);
    }

}
