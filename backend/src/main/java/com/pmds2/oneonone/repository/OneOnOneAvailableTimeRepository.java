package com.pmds2.oneonone.repository;

import com.pmds2.oneonone.entity.OneOnOne;
import com.pmds2.oneonone.entity.OneOnOneAvailableTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OneOnOneAvailableTimeRepository extends JpaRepository<OneOnOneAvailableTime, Long> {
    List<OneOnOneAvailableTime> findByOneOnOne(OneOnOne oneOnOne);
}

