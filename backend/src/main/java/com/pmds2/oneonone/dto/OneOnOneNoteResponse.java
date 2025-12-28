package com.pmds2.oneonone.dto;

import com.pmds2.oneonone.entity.OneOnOneNote;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OneOnOneNoteResponse {
    private Long id;
    private UserInfo author;
    private String title;
    private String content;
    private Boolean isShared;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    public static class UserInfo {
        private String bu;
        private String emplid;
        private Integer rcd;
        private String name;
    }

    public static OneOnOneNoteResponse fromEntity(OneOnOneNote note) {
        OneOnOneNoteResponse response = new OneOnOneNoteResponse();
        response.setId(note.getId());
        
        UserInfo authorInfo = new UserInfo();
        authorInfo.setBu(note.getAuthor().getBu());
        authorInfo.setEmplid(note.getAuthor().getEmplid());
        authorInfo.setRcd(note.getAuthor().getRcd());
        authorInfo.setName(note.getAuthor().getName());
        response.setAuthor(authorInfo);

        response.setTitle(note.getTitle());
        response.setContent(note.getContent());
        response.setIsShared(note.getIsShared());
        response.setCreatedAt(note.getCreatedAt());
        response.setUpdatedAt(note.getUpdatedAt());

        return response;
    }
}

