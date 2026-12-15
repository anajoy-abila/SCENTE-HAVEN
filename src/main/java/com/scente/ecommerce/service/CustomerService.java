package com.scente.ecommerce.service;

import com.scente.ecommerce.dto.CustomerDTO;
import com.scente.ecommerce.dto.request.UpdateCustomerRequest;
import com.scente.ecommerce.model.*;
import com.scente.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final UserRepository userRepository;
    private final CustomerProfileRepository customerProfileRepository; // ← ADD THIS

    // GET all customers (paginated)
    public Page<CustomerDTO> getAllCustomers(Pageable pageable) {
        return userRepository
            .findByRole(User.Role.CUSTOMER, pageable)
            .map(this::toDTO);
    }

    // GET single customer
    public CustomerDTO getById(Long id) {
        return toDTO(findOrThrow(id));
    }


    // GET by email (used by /me endpoint)
public CustomerDTO getByEmail(String email) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("User not found: " + email));
    return toDTO(user);
}

// UPDATE by email (so customer can only edit their own profile)
@Transactional
public CustomerDTO updateCustomerByEmail(String email, UpdateCustomerRequest request) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("User not found: " + email));

    CustomerProfile profile = user.getProfile();
    if (profile == null) {
        profile = new CustomerProfile();
        profile.setUser(user);
    }

    profile.setFirstName(request.getFirstName());
    profile.setLastName(request.getLastName());
    profile.setBirthDate(request.getBirthDate());
    profile.setPhone(request.getPhone());
    profile.setPwd(request.isPwd());
    profile.setStreetAddress(request.getStreetAddress());
    profile.setCity(request.getCity());
    profile.setProvince(request.getProvince());
    profile.setZipCode(request.getZipCode());

    // Handle avatar (Base64 string stored as TEXT/CLOB in DB)
    if (request.getAvatarBase64() != null && !request.getAvatarBase64().isEmpty()) {
        profile.setAvatarBase64(request.getAvatarBase64());
    }

    customerProfileRepository.save(profile);
    return toDTO(userRepository.save(user));
}



    // PUT update customer
    @Transactional
    public CustomerDTO updateCustomer(Long id, UpdateCustomerRequest request) {
        User user = findOrThrow(id);
        user.setActive(request.isActive());

        CustomerProfile profile = user.getProfile();

        // ✅ FIXED: If no profile exists yet, create a new one
        if (profile == null) {
            profile = new CustomerProfile();
            profile.setUser(user);  // link profile to this user
        }

        // Update all fields
        profile.setFirstName(request.getFirstName());
        profile.setLastName(request.getLastName());
        profile.setBirthDate(request.getBirthDate());
        profile.setPhone(request.getPhone());
        profile.setPwd(request.isPwd());
        profile.setStreetAddress(request.getStreetAddress());
        profile.setCity(request.getCity());
        profile.setProvince(request.getProvince());
        profile.setZipCode(request.getZipCode());

        // ✅ Save profile explicitly (handles both create and update)
        customerProfileRepository.save(profile);

        return toDTO(userRepository.save(user));
    }

    // DELETE (soft delete — deactivate account)
    @Transactional
    public void deactivateCustomer(Long id) {
        User user = findOrThrow(id);
        user.setActive(false);
        userRepository.save(user);
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found: " + id));
    }

    private CustomerDTO toDTO(User user) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().name());
        dto.setActive(user.isActive());
        dto.setCreatedAt(user.getCreatedAt());

        if (user.getProfile() != null) {
            CustomerProfile p = user.getProfile();
            dto.setFirstName(p.getFirstName());
            dto.setLastName(p.getLastName());
            dto.setBirthDate(p.getBirthDate());
            dto.setPhone(p.getPhone());
            dto.setPwd(p.isPwd());
            dto.setSenior(p.isSenior());
            dto.setStreetAddress(p.getStreetAddress());
            dto.setCity(p.getCity());
            dto.setProvince(p.getProvince());
            dto.setZipCode(p.getZipCode());
            dto.setAvatarBase64(p.getAvatarBase64());
        }
        return dto;
    }
}