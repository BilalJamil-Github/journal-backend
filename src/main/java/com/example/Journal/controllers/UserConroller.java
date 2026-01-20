package com.example.Journal.controllers;


import com.example.Journal.entities.User;
import com.example.Journal.services.UserService;
import org.bson.types.ObjectId;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
public class UserConroller {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userService;

    @PutMapping
    public ResponseEntity<User> updateUser(@RequestBody User user) {

       Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            Optional<User> UserInDB = userService.findByUsername(username);
            if (UserInDB.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            User existingUser = UserInDB.get();
            existingUser.setUsername(user.getUsername());
            String hashedPassword = passwordEncoder.encode(user.getPassword());
            existingUser.setPassword(hashedPassword);
            User updatedUser = userService.updateUser(existingUser);
            return new ResponseEntity<>(updatedUser, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteUser() {

         Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
         if (authentication != null) {
             UserDetails userdetails = (UserDetails) authentication.getPrincipal();

             String username = userdetails.getUsername();
             System.out.println("username = " + username);
             Optional<User> UserInDB = userService.findByUsername(username);
             if (UserInDB.isEmpty()) {
                 return new ResponseEntity<>(HttpStatus.NOT_FOUND);
             }
             User existingUser = UserInDB.get();
            Boolean deleted = userService.deleteUserById(existingUser.getId());
            if(deleted) {
                return new ResponseEntity<>(HttpStatus.OK);
            }
         }
         return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
}
