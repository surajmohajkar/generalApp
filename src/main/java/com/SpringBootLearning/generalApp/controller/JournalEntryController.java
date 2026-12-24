
package com.SpringBootLearning.generalApp.controller;

import com.SpringBootLearning.generalApp.entity.JournalEntry;
import com.SpringBootLearning.generalApp.service.JournalEntryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/journal")
public class JournalEntryController {

    private final JournalEntryService journalEntryService;

    public JournalEntryController(
            JournalEntryService journalEntryService) {

        this.journalEntryService = journalEntryService;
    }

    // Get all journal entries of authenticated user
    @GetMapping("/{userName}")
    public ResponseEntity<List<JournalEntry>>
    getAllJournalEntriesOfUser(
            @PathVariable String userName,
            Authentication authentication) {

        if (!authentication.getName().equals(userName)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<JournalEntry> all =
                journalEntryService.getAllByUserName(userName);

        return ResponseEntity.ok(all);
    }

    // Create journal entry
    @PostMapping("/{userName}")
    public ResponseEntity<JournalEntry> createEntry(
            @RequestBody JournalEntry myEntry,
            @PathVariable String userName,
            Authentication authentication) {

        if (!authentication.getName().equals(userName)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        journalEntryService.saveEntry(myEntry, userName);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(myEntry);
    }

    // Get journal entry by ID
    @GetMapping("/id/{myId}")
    public ResponseEntity<JournalEntry> getJournalEntryById(
            @PathVariable Long myId,
            Authentication authentication) {

        Optional<JournalEntry> journalEntry =
                journalEntryService.findByIdAndUserName(
                        myId,
                        authentication.getName()
                );

        return journalEntry
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Delete journal entry
    @DeleteMapping("/id/{userName}/{myId}")
    public ResponseEntity<Void> deleteJournalEntryById(
            @PathVariable Long myId,
            @PathVariable String userName,
            Authentication authentication) {

        if (!authentication.getName().equals(userName)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        boolean deleted =
                journalEntryService.deleteById(myId, userName);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Update journal entry
    @PutMapping("/id/{userName}/{id}")
    public ResponseEntity<JournalEntry> updateJournalById(
            @PathVariable Long id,
            @RequestBody JournalEntry newEntry,
            @PathVariable String userName,
            Authentication authentication) {

        if (!authentication.getName().equals(userName)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Optional<JournalEntry> optionalEntry =
                journalEntryService.findByIdAndUserName(
                        id,
                        userName
                );

        if (optionalEntry.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        JournalEntry old = optionalEntry.get();

        // Update title
        if (newEntry.getTitle() != null &&
                !newEntry.getTitle().isBlank()) {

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
