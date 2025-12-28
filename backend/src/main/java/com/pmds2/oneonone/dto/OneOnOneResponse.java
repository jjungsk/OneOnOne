package com.pmds2.oneonone.dto;

import com.pmds2.oneonone.entity.OneOnOne;
import com.pmds2.oneonone.entity.OneOnOneAvailableTime;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class OneOnOneResponse {
    private Long id;
    private UserInfo requester;
    private UserInfo receiver;
    private String title;
    private OneOnOne.OneOnOneStatus status;
    private LocalDateTime scheduledAt;
    private Integer durationMinutes;
    private LocalDateTime requestedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<AvailableTimeResponse> availableTimes;

    @Data
    public static class UserInfo {
        private String bu;
        private String emplid;
        private Integer rcd;
        private String name;
        private String emailId;
        private String companyName;
        private String deptName;
        private String position;
    }

    @Data
    public static class AvailableTimeResponse {
        private Long id;
        private UserInfo proposedBy;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
    }

    public static OneOnOneResponse fromEntity(OneOnOne oneOnOne) {
        return fromEntity(oneOnOne, null);
    }

    public static OneOnOneResponse fromEntity(OneOnOne oneOnOne, List<OneOnOneAvailableTime> availableTimes) {
        OneOnOneResponse response = new OneOnOneResponse();
        response.setId(oneOnOne.getId());
        
        UserInfo requesterInfo = new UserInfo();
        requesterInfo.setBu(oneOnOne.getRequester().getBu());
        requesterInfo.setEmplid(oneOnOne.getRequester().getEmplid());
        requesterInfo.setRcd(oneOnOne.getRequester().getRcd());
        requesterInfo.setName(oneOnOne.getRequester().getName());
        requesterInfo.setEmailId(oneOnOne.getRequester().getEmailId());
        requesterInfo.setCompanyName(oneOnOne.getRequester().getCompanyName());
        requesterInfo.setDeptName(oneOnOne.getRequester().getDeptName());
        requesterInfo.setPosition(oneOnOne.getRequester().getPosition());
        response.setRequester(requesterInfo);

        UserInfo receiverInfo = new UserInfo();
        receiverInfo.setBu(oneOnOne.getReceiver().getBu());
        receiverInfo.setEmplid(oneOnOne.getReceiver().getEmplid());
        receiverInfo.setRcd(oneOnOne.getReceiver().getRcd());
        receiverInfo.setName(oneOnOne.getReceiver().getName());
        receiverInfo.setEmailId(oneOnOne.getReceiver().getEmailId());
        receiverInfo.setCompanyName(oneOnOne.getReceiver().getCompanyName());
        receiverInfo.setDeptName(oneOnOne.getReceiver().getDeptName());
        receiverInfo.setPosition(oneOnOne.getReceiver().getPosition());
        response.setReceiver(receiverInfo);

        response.setTitle(oneOnOne.getTitle());
        response.setStatus(oneOnOne.getStatus());
        response.setScheduledAt(oneOnOne.getScheduledAt());
        response.setDurationMinutes(oneOnOne.getDurationMinutes());
        response.setRequestedAt(oneOnOne.getRequestedAt());
        response.setCreatedAt(oneOnOne.getCreatedAt());
        response.setUpdatedAt(oneOnOne.getUpdatedAt());

        if (availableTimes != null) {
            response.setAvailableTimes(availableTimes.stream()
                    .map(at -> {
                        AvailableTimeResponse atr = new AvailableTimeResponse();
                        atr.setId(at.getId());
                        UserInfo proposedByInfo = new UserInfo();
                        proposedByInfo.setBu(at.getProposedBy().getBu());
                        proposedByInfo.setEmplid(at.getProposedBy().getEmplid());
                        proposedByInfo.setRcd(at.getProposedBy().getRcd());
                        proposedByInfo.setName(at.getProposedBy().getName());
                        proposedByInfo.setCompanyName(at.getProposedBy().getCompanyName());
                        proposedByInfo.setDeptName(at.getProposedBy().getDeptName());
                        proposedByInfo.setPosition(at.getProposedBy().getPosition());
                        atr.setProposedBy(proposedByInfo);
                        atr.setStartTime(at.getAvailableStartTime());
                        atr.setEndTime(at.getAvailableEndTime());
                        return atr;
                    })
                    .collect(Collectors.toList()));
        }

        return response;
    }
}

