package com.pmds2.oneonone.service;

import com.pmds2.oneonone.dto.OneOnOneNoteRequest;
import com.pmds2.oneonone.dto.OneOnOneNoteResponse;
import com.pmds2.oneonone.dto.UserSession;
import com.pmds2.oneonone.entity.OneOnOne;
import com.pmds2.oneonone.entity.OneOnOneNote;
import com.pmds2.oneonone.entity.User;
import com.pmds2.oneonone.entity.UserId;
import com.pmds2.oneonone.repository.OneOnOneNoteRepository;
import com.pmds2.oneonone.repository.OneOnOneRepository;
import com.pmds2.oneonone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OneOnOneNoteService {

    private final OneOnOneNoteRepository noteRepository;
    private final OneOnOneRepository oneOnOneRepository;
    private final UserRepository userRepository;

    @Transactional
    public OneOnOneNoteResponse createNote(Long oneOnOneId, UserSession user, OneOnOneNoteRequest request) {
        OneOnOne oneOnOne = oneOnOneRepository.findById(oneOnOneId)
                .orElseThrow(() -> new RuntimeException("OneOnOne not found"));

        User author = userRepository.findById(
                new UserId(user.getBu(), user.getEmplid(), user.getRcd())
        ).orElseThrow(() -> new RuntimeException("User not found"));

        OneOnOneNote note = new OneOnOneNote();
        note.setOneOnOne(oneOnOne);
        note.setAuthor(author);
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setIsShared(request.getIsShared() != null ? request.getIsShared() : false);

        OneOnOneNote saved = noteRepository.save(note);
        return OneOnOneNoteResponse.fromEntity(saved);
    }

    @Transactional
    public OneOnOneNoteResponse updateNote(Long noteId, UserSession user, OneOnOneNoteRequest request) {
        OneOnOneNote note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        // 작성자만 수정 가능
        if (!note.getAuthor().getBu().equals(user.getBu()) ||
            !note.getAuthor().getEmplid().equals(user.getEmplid()) ||
            !note.getAuthor().getRcd().equals(user.getRcd())) {
            throw new RuntimeException("Only author can update");
        }

        if (request.getTitle() != null) {
            note.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            note.setContent(request.getContent());
        }
        if (request.getIsShared() != null) {
            note.setIsShared(request.getIsShared());
        }

        OneOnOneNote saved = noteRepository.save(note);
        return OneOnOneNoteResponse.fromEntity(saved);
    }

    @Transactional
    public void deleteNote(Long noteId, UserSession user) {
        OneOnOneNote note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        // 작성자만 삭제 가능
        if (!note.getAuthor().getBu().equals(user.getBu()) ||
            !note.getAuthor().getEmplid().equals(user.getEmplid()) ||
            !note.getAuthor().getRcd().equals(user.getRcd())) {
            throw new RuntimeException("Only author can delete");
        }

        noteRepository.delete(note);
    }

    public List<OneOnOneNoteResponse> getNotes(Long oneOnOneId, UserSession user) {
        OneOnOne oneOnOne = oneOnOneRepository.findById(oneOnOneId)
                .orElseThrow(() -> new RuntimeException("OneOnOne not found"));

        User currentUser = userRepository.findById(
                new UserId(user.getBu(), user.getEmplid(), user.getRcd())
        ).orElseThrow(() -> new RuntimeException("User not found"));

        // 공유된 노트 또는 내가 작성한 노트만 조회
        return noteRepository.findByOneOnOne(oneOnOne).stream()
                .filter(note -> note.getIsShared() || 
                        (note.getAuthor().getBu().equals(user.getBu()) &&
                         note.getAuthor().getEmplid().equals(user.getEmplid()) &&
                         note.getAuthor().getRcd().equals(user.getRcd())))
                .map(OneOnOneNoteResponse::fromEntity)
                .collect(Collectors.toList());
    }
}

