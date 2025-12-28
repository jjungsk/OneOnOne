package com.pmds2.oneonone.dto;

import lombok.Data;

@Data
public class OneOnOneNoteRequest {
    private String title;
    private String content;
    private Boolean isShared;
}

