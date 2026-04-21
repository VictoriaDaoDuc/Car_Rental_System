package com.example.carrental.service;

import com.example.carrental.model.Owner;
import com.example.carrental.repository.OwnerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OwnerService {

    @Autowired
    private OwnerRepository ownerRepository;

    public Optional<Owner> findByEmail(String email) {
        return ownerRepository.findByEmail(email);
    }
}
