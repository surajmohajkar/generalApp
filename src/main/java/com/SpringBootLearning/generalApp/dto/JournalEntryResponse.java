package com.SpringBootLearning.generalApp.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class JournalEntryResponse {

    private Long id;
    private String title;
    private String content;
    private LocalDateTime date;
}