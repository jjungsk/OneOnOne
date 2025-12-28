package com.pmds2.oneonone.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AvailableTimeRequest {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}

