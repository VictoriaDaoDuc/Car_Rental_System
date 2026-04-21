package com.example.carrental.config;

import com.example.carrental.model.Owner;
import com.example.carrental.model.Customer;
import com.example.carrental.repository.CustomerRepository;
import com.example.carrental.repository.OwnerRepository;
import com.example.carrental.service.OwnerService;
import com.example.carrental.service.CustomerService;
import com.example.carrental.utils.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;

@ControllerAdvice
public class GlobalModelAdvice {

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @ModelAttribute
    public void addUserAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = SecurityUtil.getCurrentUserRole();
        boolean isGuest = SecurityUtil.isGuest();
        String displayName = "Guest";

        if (!isGuest) {
            String email = auth.getName();
            if ("CUSTOMER".equals(role)) {
                displayName = customerRepository.findByEmail(email)
                        .map(Customer::getName)
                        .orElse("Customer");
            } else if ("OWNER".equals(role)) {
                displayName = ownerRepository.findByEmail(email)
                        .map(Owner::getName)
                        .orElse("Owner");
            }
        }

        model.addAttribute("username", displayName);
        model.addAttribute("role", role);
        model.addAttribute("isGuest", isGuest);
    }
}

