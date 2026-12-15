package com.scente.ecommerce.service;

import com.scente.ecommerce.model.Order;
import com.scente.ecommerce.model.User;
import com.scente.ecommerce.repository.OrderRepository;
import com.scente.ecommerce.repository.ProductRepository;
import com.scente.ecommerce.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository,
                        ProductRepository productRepository,
                        OrderRepository orderRepository,
                        AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.auditLogService = auditLogService;
    }

    public List<User> getAllUser() {
        return userRepository.findAllByIsActiveTrue();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public User createUser(User user) {
        return userRepository.save(user);
    }

    public Optional<User> updateUser(Long id, User updatedUser) {
        return userRepository.findById(id)
            .map(user -> {
                user.setEmail(updatedUser.getEmail());
                user.setPassword(updatedUser.getPassword());
                return userRepository.save(user);
            });
    }

    // Soft delete: deactivate user + soft-delete all their orders
    public boolean deleteUser(Long id) {
        return userRepository.findById(id)
            .map(user -> {
                user.setActive(false);
                userRepository.save(user);

                List<Order> orders = orderRepository.findAllByUserIdAndDeletedFalse(id);
                orders.forEach(o -> o.setDeleted(true));
                orderRepository.saveAll(orders);

                try {
                    UserDetails actor = (UserDetails)
                        SecurityContextHolder.getContext()
                            .getAuthentication().getPrincipal();
                    auditLogService.log(
                        actor,
                        "DELETE",
                        "USER",
                        id,
                        "Soft-deleted customer account: " + user.getEmail()
                            + " and " + orders.size() + " associated order(s)"
                    );
                } catch (Exception e) {
                    // no authenticated actor in context — skip logging actor
                }
                return true;
            })
            .orElse(false);
    }
}