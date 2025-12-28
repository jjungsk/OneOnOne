package com.pmds2.oneonone.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class OneOnOneRequest {
    private String receiverBu;
    private String receiverEmplid;
    private Integer receiverRcd;
    private String title;
    private LocalDateTime scheduledAt;
    private Integer durationMinutes; // 1on1 시간 길이 (분 단위, 기본값 30분)
    private List<AvailableTimeRequest> availableTimes;
}

