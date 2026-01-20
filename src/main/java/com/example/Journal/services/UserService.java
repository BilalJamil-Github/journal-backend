package com.example.Journal.services;

import com.example.Journal.entities.User;
import com.example.Journal.repositories.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UserService {

    private UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(PasswordEncoder passwordEncoder,
                       UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public List<User> getAllUser() {
        return  userRepository.findAll();
    }

    public User createUser(User user) {
        return userRepository.save(user);
    }

    public User updateUser(User user) {
        User userindb = userRepository.findById(user.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        userindb.setUsername(user.getUsername());
        userindb.setPassword(user.getPassword());
        return userRepository.save(userindb);
    }

    public Optional<User> findByUsername(String username) {
        Optional<User> user = userRepository.findByUsername(username);
        return user;
    }

    public Optional<User> getUserById(ObjectId id) {
        Optional<User> user = userRepository.findById(id);
        return user;
    }

    public Optional<User> validateUserForLogin(String username , String password) {
         Optional<User> user = userRepository.findByUsername(username);
         if (user.isPresent()) {
            if(passwordEncoder.matches(password, user.get().getPassword())) {
                return user;
            }
         }
         return Optional.empty();
    }


    public Boolean deleteUserById(ObjectId id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userRepository.delete(user);
        return true;
    }


}
