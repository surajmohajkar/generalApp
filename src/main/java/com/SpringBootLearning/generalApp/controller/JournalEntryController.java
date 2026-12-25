
package com.SpringBootLearning.generalApp.controller;

import com.SpringBootLearning.generalApp.entity.JournalEntry;
import com.SpringBootLearning.generalApp.entity.User;
import com.SpringBootLearning.generalApp.service.JournalEntryService;

import com.SpringBootLearning.generalApp.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/journal")
public class JournalEntryController {

    private final JournalEntryService journalEntryService;
    private final UserService userService;

    public JournalEntryController(
            JournalEntryService journalEntryService, UserService userService) {

        this.journalEntryService = journalEntryService;
        this.userService = userService;
    }

    // Get all journal entries of authenticated user
    @GetMapping
    public ResponseEntity<List<JournalEntry>> getAllJournalEntriesOfUser() {

        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        List<JournalEntry> all =journalEntryService.getAllByUserName(userName);
        return ResponseEntity.ok(all);
    }

    // Create journal entry
    @PostMapping
    public ResponseEntity<JournalEntry> createEntry(@RequestBody JournalEntry myEntry) {

        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        journalEntryService.saveEntry(myEntry, userName);
        return ResponseEntity.status(HttpStatus.CREATED).body(myEntry);
    }

    // Get journal entry by ID
    @GetMapping("/id/{myId}")
    public ResponseEntity<JournalEntry> getJournalEntryById(@PathVariable Long myId) {

        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        Optional<JournalEntry> journalEntry =journalEntryService.findByIdAndUserName(myId, userName);

        return journalEntry.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Delete journal entry
    @DeleteMapping("/id/{myId}")
    public ResponseEntity<Void> deleteJournalEntryById(@PathVariable Long myId) {

        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        boolean deleted = journalEntryService.deleteById(myId, userName);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }


    // Update journal entry
    @PutMapping("/id/{id}")
    public ResponseEntity<JournalEntry> updateJournalById(@PathVariable Long id,@RequestBody JournalEntry newEntry) {

        Authentication authentication =SecurityContextHolder.getContext().getAuthentication();

        String userName = authentication.getName();
        Optional<JournalEntry> optionalEntry =journalEntryService.findByIdAndUserName(id, userName);

        if (optionalEntry.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        JournalEntry old = optionalEntry.get();
        // Update title
        if (newEntry.getTitle() != null && !newEntry.getTitle().isBlank()) {
            old.setTitle(newEntry.getTitle());
        }
        // Update content
        if (newEntry.getContent() != null) {
            old.setContent(newEntry.getContent());
        }
        journalEntryService.saveEntry(old);
        return ResponseEntity.ok(old);
    }

}
