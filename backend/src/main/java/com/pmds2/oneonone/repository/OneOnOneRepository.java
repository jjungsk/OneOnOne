package com.pmds2.oneonone.repository;

import com.pmds2.oneonone.entity.OneOnOne;
import com.pmds2.oneonone.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OneOnOneRepository extends JpaRepository<OneOnOne, Long> {
    List<OneOnOne> findByRequester(User requester);
    List<OneOnOne> findByReceiver(User receiver);
    List<OneOnOne> findByRequesterOrReceiver(User requester, User receiver);
}

