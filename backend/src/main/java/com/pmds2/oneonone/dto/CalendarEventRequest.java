package com.pmds2.oneonone.dto;

import com.pmds2.oneonone.entity.CalendarEvent;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CalendarEventRequest {
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private CalendarEvent.EventType eventType;
    private String location;
}

