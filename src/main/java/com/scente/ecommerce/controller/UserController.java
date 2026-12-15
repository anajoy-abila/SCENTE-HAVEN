package com.scente.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.scente.ecommerce.model.User;
import com.scente.ecommerce.service.UserService;

@RestController
@RequestMapping("/api/v1/user/")
public class UserController {

private final UserService userService;


public UserController (UserService userService){
    this.userService = userService;
}

@GetMapping
public List<User> getAllUser(){
    return userService.getAllUser();
}

@GetMapping("/{id}")
public ResponseEntity <User> getUserById(@PathVariable Long id){
    return userService.getUserById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
}

@PostMapping
public ResponseEntity<User> createUser(@RequestBody User user) {
    User savedUser = userService.createUser(user);
    return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
}


@PutMapping("/{id}")
public ResponseEntity<User> updateProduct(@PathVariable Long id, 
                                          @RequestBody User updatedUser) {

    return userService.updateUser(id, updatedUser)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
    }

@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
    return userService.deleteUser(id) ?
        ResponseEntity.ok().build() :
        ResponseEntity.notFound().build();
        


}


}
