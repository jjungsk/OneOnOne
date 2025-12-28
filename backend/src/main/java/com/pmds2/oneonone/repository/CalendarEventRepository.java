package com.pmds2.oneonone.repository;

import com.pmds2.oneonone.entity.CalendarEvent;
import com.pmds2.oneonone.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CalendarEventRepository extends JpaRepository<CalendarEvent, Long> {
    List<CalendarEvent> findByUser(User user);
    List<CalendarEvent> findByUserAndStartTimeBetween(User user, LocalDateTime start, LocalDateTime end);
    List<CalendarEvent> findByUserAndStartTimeGreaterThanEqualAndEndTimeLessThanEqual(
            User user, LocalDateTime start, LocalDateTime end);
    List<CalendarEvent> findByOneOnOneId(Long oneOnOneId);
}

