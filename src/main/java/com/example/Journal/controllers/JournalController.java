package com.example.Journal.controllers;

import com.example.Journal.entities.JournalEntry;
import com.example.Journal.entities.User;
import com.example.Journal.services.JournalEntryService;
import com.example.Journal.services.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/journal")
public class JournalController {
    @Autowired
    private JournalEntryService journalEntryService;
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<JournalEntry>> getAll()
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication != null){
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            Optional<User> user = userService.findByUsername(username);
            if (user.isPresent()) {
                return ResponseEntity.ok(journalEntryService.getAllEntryToUser(user.get().getId()));
            }

        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/add-entry")
    public ResponseEntity<User> addEntry(
            @RequestBody JournalEntry entry)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            Optional<User> user = userService.findByUsername(username);
            if (user.isPresent()) {
                return ResponseEntity.ok(journalEntryService.addEntryToUser(user.get().getId(), entry));
            }
        }
        return ResponseEntity.notFound().build();
    }


    @DeleteMapping("/delete-entry/{entryId}")
    public ResponseEntity<User> deleteEntry(
            @PathVariable ObjectId entryId)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String username = userDetails.getUsername();
            Optional<User> user = userService.findByUsername(username);
            if (user.isPresent()) {
                return ResponseEntity.ok(journalEntryService.deleteEntryToUser(user.get().getId(), entryId));
            }
        }
        return ResponseEntity.notFound().build();
    }


    @PutMapping("/update-entry")
    public ResponseEntity<User> updateEntry(
            @RequestBody JournalEntry entry
    ){
       Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
       if(authentication != null){
           UserDetails userDetails = (UserDetails) authentication.getPrincipal();
           String username = userDetails.getUsername();
           Optional<User> user = userService.findByUsername(username);
           if (user.isPresent()) {
               return ResponseEntity.ok(journalEntryService.updateEntryToUser(user.get().getId(), entry));
           }

       }
        return ResponseEntity.notFound().build();
    }
}
