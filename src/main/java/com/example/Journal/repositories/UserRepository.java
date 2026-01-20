package com.example.Journal.repositories;

import com.example.Journal.entities.User;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User,String> {
    Optional<User> findById(ObjectId userId);
    Optional<User> findByUsername(String username);
}
