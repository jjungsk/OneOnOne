package com.pmds2.oneonone.dto;

import com.pmds2.oneonone.entity.CalendarEvent;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CalendarEventResponse {
    private Long id;
    private UserInfo user;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private CalendarEvent.EventType eventType;
    private String location;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    public static class UserInfo {
        private String bu;
        private String emplid;
        private Integer rcd;
        private String name;
    }

    public static CalendarEventResponse fromEntity(CalendarEvent event) {
        CalendarEventResponse response = new CalendarEventResponse();
        response.setId(event.getId());
        
        UserInfo userInfo = new UserInfo();
        userInfo.setBu(event.getUser().getBu());
        userInfo.setEmplid(event.getUser().getEmplid());
        userInfo.setRcd(event.getUser().getRcd());
        userInfo.setName(event.getUser().getName());
        response.setUser(userInfo);

        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setStartTime(event.getStartTime());
        response.setEndTime(event.getEndTime());
        response.setEventType(event.getEventType());
        response.setLocation(event.getLocation());
        response.setCreatedAt(event.getCreatedAt());
        response.setUpdatedAt(event.getUpdatedAt());

        return response;
    }
}

