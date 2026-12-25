
package com.SpringBootLearning.generalApp.repository;

import com.SpringBootLearning.generalApp.entity.JournalEntry;
import com.SpringBootLearning.generalApp.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JournalEntryRepository
        extends JpaRepository<JournalEntry, Long> {

    // Find all journal entries belonging to a user
    List<JournalEntry> findByUser(User user);

    // Find all journal entries by username
    List<JournalEntry> findByUser_UserName(String userName);

    // Find a journal entry by ID and username
    Optional<JournalEntry> findByIdAndUser_UserName(
            Long id, String userName);
}
