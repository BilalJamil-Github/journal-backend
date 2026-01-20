package com.example.Journal.controllers;

import com.example.Journal.Security.JWTUtil;
import com.example.Journal.entities.User;
import com.example.Journal.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userService;

    @Autowired
    private JWTUtil jwtUtil;

    public PublicController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<List<User>> getAll(){
        List<User> users = userService.getAllUser();
        if(users.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @PostMapping("/signup")
    public ResponseEntity<User> createUser(@RequestBody User user){
        String encodedPass = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPass);
         User newuser = userService.createUser(user);
         return new ResponseEntity<>(newuser, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody Map<String , String> req){
        String username = req.get("username");
        String password = req.get("password");
          Optional<User> user = userService.validateUserForLogin(username,password);
          if(user.isPresent()){
            String token =  jwtUtil.generateToken(user.get().getUsername());
              return ResponseEntity.ok(
                      Map.of(
                              "token", token,
                              "id" , user.get().getId(),
                              "username", user.get().getUsername()
                      )
              );
          }
          else{
              return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
          }
    }


    @GetMapping("/{username}")
    public ResponseEntity<User> getUserByUsername(@PathVariable String username){
        Optional<User> user = userService.findByUsername(username);
        if(user.isEmpty()){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(user.get() , HttpStatus.OK);
    }

}
