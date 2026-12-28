package com.SpringBootLearning.generalApp.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserResponse {

    private Long id;
    private String userName;
    private List<String> roles;
    private List<JournalEntryResponse> journalEntries;
}