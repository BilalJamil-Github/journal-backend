package com.example.Journal.entities;


import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;


@Getter
@Setter

@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "journal_entry")
public class JournalEntry {
  @Id
  private ObjectId id;

    @NonNull
  private String title;
  private String content;
  private LocalDateTime date;

}
