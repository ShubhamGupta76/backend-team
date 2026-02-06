package com.connectify.repository;

import com.connectify.model.CallSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CallSessionRepository extends JpaRepository<CallSession, String> {
    Optional<CallSession> findBySessionId(String sessionId);
    List<CallSession> findByRoomId(Long roomId);
    List<CallSession> findByInitiatorId(Long initiatorId);
}

