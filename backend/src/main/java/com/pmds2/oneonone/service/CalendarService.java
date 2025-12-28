package com.pmds2.oneonone.service;

import com.pmds2.oneonone.dto.*;
import com.pmds2.oneonone.entity.CalendarEvent;
import com.pmds2.oneonone.entity.User;
import com.pmds2.oneonone.entity.UserId;
import com.pmds2.oneonone.repository.CalendarEventRepository;
import com.pmds2.oneonone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CalendarService {

    private final CalendarEventRepository calendarEventRepository;
    private final UserRepository userRepository;

    @Transactional
    public CalendarEventResponse createEvent(UserSession user, CalendarEventRequest request) {
        User userEntity = userRepository.findById(
                new UserId(user.getBu(), user.getEmplid(), user.getRcd())
        ).orElseThrow(() -> new RuntimeException("User not found"));

        CalendarEvent event = new CalendarEvent();
        event.setUser(userEntity);
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setEventType(request.getEventType());
        event.setLocation(request.getLocation());

        CalendarEvent saved = calendarEventRepository.save(event);
        return CalendarEventResponse.fromEntity(saved);
    }

    @Transactional
    public CalendarEventResponse updateEvent(Long eventId, UserSession user, CalendarEventRequest request) {
        CalendarEvent event = calendarEventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // 본인 일정만 수정 가능
        if (!event.getUser().getBu().equals(user.getBu()) ||
            !event.getUser().getEmplid().equals(user.getEmplid()) ||
            !event.getUser().getRcd().equals(user.getRcd())) {
            throw new RuntimeException("Only owner can update");
        }

        if (request.getTitle() != null) event.setTitle(request.getTitle());
        if (request.getDescription() != null) event.setDescription(request.getDescription());
        if (request.getStartTime() != null) event.setStartTime(request.getStartTime());
        if (request.getEndTime() != null) event.setEndTime(request.getEndTime());
        if (request.getEventType() != null) event.setEventType(request.getEventType());
        if (request.getLocation() != null) event.setLocation(request.getLocation());

        CalendarEvent saved = calendarEventRepository.save(event);
        return CalendarEventResponse.fromEntity(saved);
    }

    @Transactional
    public void deleteEvent(Long eventId, UserSession user) {
        CalendarEvent event = calendarEventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // 본인 일정만 삭제 가능
        if (!event.getUser().getBu().equals(user.getBu()) ||
            !event.getUser().getEmplid().equals(user.getEmplid()) ||
            !event.getUser().getRcd().equals(user.getRcd())) {
            throw new RuntimeException("Only owner can delete");
        }

        calendarEventRepository.delete(event);
    }

    public CalendarEventResponse getEvent(Long eventId) {
        CalendarEvent event = calendarEventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return CalendarEventResponse.fromEntity(event);
    }

    public List<CalendarEventResponse> getUserEvents(UserSession user, LocalDate startDate, LocalDate endDate) {
        User userEntity = userRepository.findById(
                new UserId(user.getBu(), user.getEmplid(), user.getRcd())
        ).orElseThrow(() -> new RuntimeException("User not found"));

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);

        return calendarEventRepository.findByUserAndStartTimeBetween(userEntity, start, end).stream()
                .map(CalendarEventResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<AvailableTimeSlot> getAvailableTimeSlots(UserSession user, LocalDate date) {
        User userEntity = userRepository.findById(
                new UserId(user.getBu(), user.getEmplid(), user.getRcd())
        ).orElseThrow(() -> new RuntimeException("User not found"));

        LocalDateTime dayStart = date.atTime(8, 0); // 8시
        LocalDateTime dayEnd = date.atTime(18, 0);  // 18시

        // 해당 날짜의 기존 일정 조회
        List<CalendarEvent> existingEvents = calendarEventRepository
                .findByUserAndStartTimeGreaterThanEqualAndEndTimeLessThanEqual(userEntity, dayStart, dayEnd);

        // 30분 단위로 가능한 시간대 생성
        List<AvailableTimeSlot> slots = new ArrayList<>();
        LocalDateTime current = dayStart;

        while (current.isBefore(dayEnd)) {
            LocalDateTime slotEnd = current.plusMinutes(30);
            boolean available = isTimeSlotAvailable(current, slotEnd, existingEvents);
            
            slots.add(new AvailableTimeSlot(current, slotEnd, available));
            current = current.plusMinutes(30);
        }

        return slots;
    }

    private boolean isTimeSlotAvailable(LocalDateTime start, LocalDateTime end, List<CalendarEvent> events) {
        return events.stream().noneMatch(event -> 
            (start.isBefore(event.getEndTime()) && end.isAfter(event.getStartTime()))
        );
    }

    public List<AvailableTimeSlot> getUserAvailableTimeSlots(String emailId, LocalDate date, Integer durationMinutes) {
        User user = userRepository.findByEmailId(emailId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        int duration = durationMinutes != null ? durationMinutes : 30;
        LocalDateTime dayStart = date.atTime(8, 0); // 8시
        LocalDateTime dayEnd = date.atTime(18, 0);  // 18시

        // 해당 날짜의 기존 일정 조회
        List<CalendarEvent> existingEvents = calendarEventRepository
                .findByUserAndStartTimeGreaterThanEqualAndEndTimeLessThanEqual(user, dayStart, dayEnd);

        // 30분 단위로 가능한 시간대 생성 (하지만 durationMinutes만큼 연속으로 비어있어야 available)
        List<AvailableTimeSlot> slots = new ArrayList<>();
        LocalDateTime current = dayStart;

        while (current.isBefore(dayEnd)) {
            LocalDateTime slotEnd = current.plusMinutes(duration);
            
            // durationMinutes만큼 연속으로 비어있는지 확인
            boolean available = true;
            if (slotEnd.isAfter(dayEnd)) {
                // 하루 종료 시간을 넘으면 사용 불가
                available = false;
            } else {
                // 해당 시간대가 비어있는지 확인
                available = isTimeSlotAvailable(current, slotEnd, existingEvents);
            }
            
            slots.add(new AvailableTimeSlot(current, slotEnd, available));
            current = current.plusMinutes(30); // 30분 단위로 체크
        }

        return slots;
    }

    @Transactional
    public void createOneOnOneEvent(User requester, User receiver, LocalDateTime scheduledAt, String title, Long oneOnOneId, Integer durationMinutes) {
        // 요청자 일정 생성
        CalendarEvent requesterEvent = new CalendarEvent();
        requesterEvent.setUser(requester);
        requesterEvent.setTitle("1on1: " + title);
        requesterEvent.setDescription("1on1 미팅");
        requesterEvent.setStartTime(scheduledAt);
        requesterEvent.setEndTime(scheduledAt.plusMinutes(durationMinutes != null ? durationMinutes : 30));
        requesterEvent.setEventType(CalendarEvent.EventType.ONE_ON_ONE);
        requesterEvent.setLocation("1on1");
        requesterEvent.setOneOnOneId(oneOnOneId);
        calendarEventRepository.save(requesterEvent);

        // 수신자 일정 생성
        CalendarEvent receiverEvent = new CalendarEvent();
        receiverEvent.setUser(receiver);
        receiverEvent.setTitle("1on1: " + title);
        receiverEvent.setDescription("1on1 미팅");
        receiverEvent.setStartTime(scheduledAt);
        receiverEvent.setEndTime(scheduledAt.plusMinutes(durationMinutes != null ? durationMinutes : 30));
        receiverEvent.setEventType(CalendarEvent.EventType.ONE_ON_ONE);
        receiverEvent.setLocation("1on1");
        receiverEvent.setOneOnOneId(oneOnOneId);
        calendarEventRepository.save(receiverEvent);
    }

    @Transactional
    public void updateOneOnOneEvent(Long oneOnOneId, LocalDateTime scheduledAt, String title, Integer durationMinutes) {
        // 해당 1on1과 연결된 모든 캘린더 일정 찾기
        List<CalendarEvent> events = calendarEventRepository.findByOneOnOneId(oneOnOneId);
        
        for (CalendarEvent event : events) {
            event.setTitle("1on1: " + title);
            event.setStartTime(scheduledAt);
            event.setEndTime(scheduledAt.plusMinutes(durationMinutes != null ? durationMinutes : 30));
            calendarEventRepository.save(event);
        }
    }

    @Transactional
    public void deleteOneOnOneEvent(Long oneOnOneId) {
        // 해당 1on1과 연결된 모든 캘린더 일정 삭제
        List<CalendarEvent> events = calendarEventRepository.findByOneOnOneId(oneOnOneId);
        calendarEventRepository.deleteAll(events);
    }
}

