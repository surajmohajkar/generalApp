
package com.SpringBootLearning.generalApp.service;

import com.SpringBootLearning.generalApp.entity.JournalEntry;
import com.SpringBootLearning.generalApp.entity.User;

import com.SpringBootLearning.generalApp.repository.JournalEntryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class JournalEntryService {

    private final JournalEntryRepository journalEntryRepository;
    private final UserService userService;

    public JournalEntryService(
            JournalEntryRepository journalEntryRepository,
            UserService userService) {

        this.journalEntryRepository = journalEntryRepository;
        this.userService = userService;
    }

    // Save journal entry for a particular user
    @Transactional
    public void saveEntry(JournalEntry journalEntry, String userName) {

        User user = userService.findByUserName(userName);

        if (user == null) {
            throw new IllegalArgumentException(
                    "User not found: " + userName);
        }

        journalEntry.setDate(LocalDateTime.now());

        // Establish relationship between User and JournalEntry
        journalEntry.setUser(user);

        user.getJournalEntries().add(journalEntry);

        journalEntryRepository.save(journalEntry);
    }

    // Save or update journal entry
    @Transactional
    public void saveEntry(JournalEntry journalEntry) {
        journalEntryRepository.save(journalEntry);
    }

    // Get all journal entries
    public List<JournalEntry> getAll() {
        return journalEntryRepository.findAll();
    }

    // Find journal entry by ID
    public Optional<JournalEntry> findById(Long id) {
        return journalEntryRepository.findById(id);
    }

    // Find journal entries by username
    public List<JournalEntry> getAllByUserName(String userName) {

        User user = userService.findByUserName(userName);

        if (user == null) {
            throw new IllegalArgumentException(
                    "User not found: " + userName);
        }

        return journalEntryRepository.findByUser(user);
    }

    // Find journal entry by ID and username
    public Optional<JournalEntry> findByIdAndUserName(Long id, String userName) {

        return journalEntryRepository.findByIdAndUser_UserName(id, userName);
    }

    // Delete journal entry after checking ownership
    @Transactional
    public boolean deleteById(Long id, String userName) {

        Optional<JournalEntry> optionalEntry =
                journalEntryRepository.findByIdAndUser_UserName(id, userName);

        if (optionalEntry.isEmpty()) {
            return false;
        }

        JournalEntry entry = optionalEntry.get();

        journalEntryRepository.delete(entry);

        return true;
    }
}
