package com.example.Journal.services;

import com.example.Journal.entities.JournalEntry;
import com.example.Journal.entities.User;
import com.example.Journal.repositories.JournalEntryRepository;
import com.example.Journal.repositories.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class JournalEntryService {
      @Autowired
      private JournalEntryRepository journalEntryRepository;
      @Autowired
      private UserRepository userRepository;

     public List<JournalEntry> findAll(){
        return journalEntryRepository.findAll();
     }

    public Optional<JournalEntry> findById(ObjectId id){
        return journalEntryRepository.findById(id);
    }



    public User addEntryToUser(ObjectId userId, JournalEntry entry) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        JournalEntry saved = journalEntryRepository.save(entry);

        if (user.getJournalEntries() == null) {
            user.setJournalEntries(new ArrayList<>());
        }
        user.getJournalEntries().add(saved);
        return userRepository.save(user);
    }


    public User deleteEntryToUser(ObjectId userId, ObjectId entryId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
         System.out.println(" User : " +user);
        System.out.println(" Entry Id : " + entryId);
       boolean removed = user.getJournalEntries().removeIf(journalEntry -> journalEntry.getId().equals(entryId));

       if(!removed) {
           throw new RuntimeException("Journal entry not linked to this user");
       }

        journalEntryRepository.deleteById(entryId);
        return userRepository.save(user);
    }
    public User updateEntryToUser(ObjectId userId, JournalEntry entry) {
        if (userId == null) throw new IllegalArgumentException("UserId cannot be null");


        if (entry.getId() == null) throw new IllegalArgumentException("Journal entry ID cannot be null");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        JournalEntry existingEntry = journalEntryRepository
                .findById(entry.getId())
                .orElseThrow(() -> new RuntimeException("Journal entry not found"));

        existingEntry.setTitle(entry.getTitle());
        existingEntry.setContent(entry.getContent());
        existingEntry.setDate(entry.getDate());

        journalEntryRepository.save(existingEntry);

        return user;
    }


    public List<JournalEntry> getAllEntryToUser(ObjectId userId) {
       List<JournalEntry> journalEntries = new ArrayList<>();

       User user = userRepository.findById(userId)
               .orElseThrow(() -> new RuntimeException("User not found"));
       journalEntries = user.getJournalEntries();
       return journalEntries;
   }

    public User deleteAllEntryToUser(ObjectId userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.getJournalEntries().clear();
        return userRepository.save(user);
    }


}
