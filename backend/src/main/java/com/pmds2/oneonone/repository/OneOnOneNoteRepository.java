package com.pmds2.oneonone.repository;

import com.pmds2.oneonone.entity.OneOnOne;
import com.pmds2.oneonone.entity.OneOnOneNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OneOnOneNoteRepository extends JpaRepository<OneOnOneNote, Long> {
    List<OneOnOneNote> findByOneOnOne(OneOnOne oneOnOne);
}

