package com.pmds2.oneonone.service;

import com.pmds2.oneonone.dto.*;
import com.pmds2.oneonone.entity.*;
import com.pmds2.oneonone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OneOnOneService {

    private final OneOnOneRepository oneOnOneRepository;
    private final OneOnOneAvailableTimeRepository availableTimeRepository;
    private final OneOnOneNoteRepository noteRepository;
    private final UserRepository userRepository;
    private final CalendarService calendarService;

    @Transactional
    public OneOnOneResponse createOneOnOne(UserSession requester, OneOnOneRequest request) {
        User requesterUser = userRepository.findById(
                new UserId(requester.getBu(), requester.getEmplid(), requester.getRcd())
        ).orElseThrow(() -> new RuntimeException("Requester not found"));

        User receiverUser = userRepository.findById(
                new UserId(request.getReceiverBu(), request.getReceiverEmplid(), request.getReceiverRcd())
        ).orElseThrow(() -> new RuntimeException("Receiver not found"));

        OneOnOne oneOnOne = new OneOnOne();
        oneOnOne.setRequester(requesterUser);
        oneOnOne.setReceiver(receiverUser);
        oneOnOne.setTitle(request.getTitle());
        oneOnOne.setScheduledAt(request.getScheduledAt());
        oneOnOne.setDurationMinutes(request.getDurationMinutes() != null ? request.getDurationMinutes() : 30);
        oneOnOne.setStatus(OneOnOne.OneOnOneStatus.PENDING);

        OneOnOne saved = oneOnOneRepository.save(oneOnOne);

        // 가능한 시간대 저장
        List<OneOnOneAvailableTime> savedAvailableTimes = null;
        if (request.getAvailableTimes() != null && !request.getAvailableTimes().isEmpty()) {
            List<OneOnOneAvailableTime> availableTimes = request.getAvailableTimes().stream()
                    .map(at -> {
                        OneOnOneAvailableTime availableTime = new OneOnOneAvailableTime();
                        availableTime.setOneOnOne(saved);
                        availableTime.setProposedBy(requesterUser);
                        availableTime.setAvailableStartTime(at.getStartTime());
                        availableTime.setAvailableEndTime(at.getEndTime());
                        return availableTime;
                    })
                    .collect(Collectors.toList());
            savedAvailableTimes = availableTimeRepository.saveAll(availableTimes);
        }

        return OneOnOneResponse.fromEntity(saved, savedAvailableTimes);
    }

    @Transactional
    public OneOnOneResponse updateOneOnOne(Long id, UserSession user, OneOnOneRequest request) {
        OneOnOne oneOnOne = oneOnOneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OneOnOne not found"));

        // 요청자만 수정 가능
        if (!oneOnOne.getRequester().getBu().equals(user.getBu()) ||
            !oneOnOne.getRequester().getEmplid().equals(user.getEmplid()) ||
            !oneOnOne.getRequester().getRcd().equals(user.getRcd())) {
            throw new RuntimeException("Only requester can update");
        }

        boolean titleChanged = false;
        boolean scheduledAtChanged = false;
        
        if (request.getTitle() != null) {
            oneOnOne.setTitle(request.getTitle());
            titleChanged = true;
        }
        if (request.getScheduledAt() != null) {
            oneOnOne.setScheduledAt(request.getScheduledAt());
            scheduledAtChanged = true;
        }
        if (request.getDurationMinutes() != null) {
            oneOnOne.setDurationMinutes(request.getDurationMinutes());
        }

        OneOnOne saved = oneOnOneRepository.save(oneOnOne);
        
        // 수락된 상태이고 캘린더 일정이 있는 경우, 캘린더 일정도 업데이트
        if (saved.getStatus() == OneOnOne.OneOnOneStatus.ACCEPTED && saved.getScheduledAt() != null) {
            if (titleChanged || scheduledAtChanged || request.getDurationMinutes() != null) {
                calendarService.updateOneOnOneEvent(
                        saved.getId(),
                        saved.getScheduledAt(),
                        saved.getTitle(),
                        saved.getDurationMinutes() != null ? saved.getDurationMinutes() : 30
                );
            }
        }
        
        return OneOnOneResponse.fromEntity(saved);
    }

    @Transactional
    public void deleteOneOnOne(Long id, UserSession user) {
        OneOnOne oneOnOne = oneOnOneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OneOnOne not found"));

        // 요청자만 삭제 가능
        if (!oneOnOne.getRequester().getBu().equals(user.getBu()) ||
            !oneOnOne.getRequester().getEmplid().equals(user.getEmplid()) ||
            !oneOnOne.getRequester().getRcd().equals(user.getRcd())) {
            throw new RuntimeException("Only requester can delete");
        }

        // 수락된 상태이고 캘린더 일정이 있는 경우, 캘린더 일정도 삭제
        if (oneOnOne.getStatus() == OneOnOne.OneOnOneStatus.ACCEPTED) {
            calendarService.deleteOneOnOneEvent(oneOnOne.getId());
        }

        oneOnOneRepository.delete(oneOnOne);
    }

    @Transactional
    public OneOnOneResponse acceptOneOnOne(Long id, UserSession user) {
        OneOnOne oneOnOne = oneOnOneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OneOnOne not found"));

        // 수신자만 수락 가능
        if (!oneOnOne.getReceiver().getBu().equals(user.getBu()) ||
            !oneOnOne.getReceiver().getEmplid().equals(user.getEmplid()) ||
            !oneOnOne.getReceiver().getRcd().equals(user.getRcd())) {
            throw new RuntimeException("Only receiver can accept");
        }

        oneOnOne.setStatus(OneOnOne.OneOnOneStatus.ACCEPTED);
        OneOnOne saved = oneOnOneRepository.save(oneOnOne);
        
        // 수락 시 scheduledAt이 있으면 양쪽 캘린더에 일정 생성
        if (saved.getScheduledAt() != null) {
            calendarService.createOneOnOneEvent(
                    saved.getRequester(),
                    saved.getReceiver(),
                    saved.getScheduledAt(),
                    saved.getTitle(),
                    saved.getId(),
                    saved.getDurationMinutes() != null ? saved.getDurationMinutes() : 30
            );
        }
        
        return OneOnOneResponse.fromEntity(saved);
    }

    @Transactional
    public OneOnOneResponse rejectOneOnOne(Long id, UserSession user) {
        OneOnOne oneOnOne = oneOnOneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OneOnOne not found"));

        // 수신자만 거절 가능
        if (!oneOnOne.getReceiver().getBu().equals(user.getBu()) ||
            !oneOnOne.getReceiver().getEmplid().equals(user.getEmplid()) ||
            !oneOnOne.getReceiver().getRcd().equals(user.getRcd())) {
            throw new RuntimeException("Only receiver can reject");
        }

        oneOnOne.setStatus(OneOnOne.OneOnOneStatus.REJECTED);
        OneOnOne saved = oneOnOneRepository.save(oneOnOne);
        return OneOnOneResponse.fromEntity(saved);
    }

    public OneOnOneResponse getOneOnOne(Long id) {
        OneOnOne oneOnOne = oneOnOneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("OneOnOne not found"));
        List<OneOnOneAvailableTime> availableTimes = availableTimeRepository.findByOneOnOne(oneOnOne);
        return OneOnOneResponse.fromEntity(oneOnOne, availableTimes);
    }

    public List<OneOnOneResponse> getRequestedOneOnOnes(UserSession user) {
        User requester = userRepository.findById(
                new UserId(user.getBu(), user.getEmplid(), user.getRcd())
        ).orElseThrow(() -> new RuntimeException("User not found"));

        return oneOnOneRepository.findByRequester(requester).stream()
                .map(oo -> {
                    List<OneOnOneAvailableTime> availableTimes = availableTimeRepository.findByOneOnOne(oo);
                    return OneOnOneResponse.fromEntity(oo, availableTimes);
                })
                .collect(Collectors.toList());
    }

    public List<OneOnOneResponse> getReceivedOneOnOnes(UserSession user) {
        User receiver = userRepository.findById(
                new UserId(user.getBu(), user.getEmplid(), user.getRcd())
        ).orElseThrow(() -> new RuntimeException("User not found"));

        return oneOnOneRepository.findByReceiver(receiver).stream()
                .map(oo -> {
                    List<OneOnOneAvailableTime> availableTimes = availableTimeRepository.findByOneOnOne(oo);
                    return OneOnOneResponse.fromEntity(oo, availableTimes);
                })
                .collect(Collectors.toList());
    }

    public List<OneOnOneResponse> getAllOneOnOnes(UserSession user) {
        User currentUser = userRepository.findById(
                new UserId(user.getBu(), user.getEmplid(), user.getRcd())
        ).orElseThrow(() -> new RuntimeException("User not found"));

        return oneOnOneRepository.findByRequesterOrReceiver(currentUser, currentUser).stream()
                .map(oo -> {
                    List<OneOnOneAvailableTime> availableTimes = availableTimeRepository.findByOneOnOne(oo);
                    return OneOnOneResponse.fromEntity(oo, availableTimes);
                })
                .collect(Collectors.toList());
    }
}

