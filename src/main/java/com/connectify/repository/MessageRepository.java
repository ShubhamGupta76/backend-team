package com.connectify.repository;

import com.connectify.model.Message;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByRoomIdOrderByCreatedAtDesc(Long roomId);
    
    @Query(value = "SELECT * FROM messages WHERE room_id = :roomId ORDER BY created_at DESC", 
           nativeQuery = true)
    List<Message> findByRoomIdOrderByCreatedAtDesc(@Param("roomId") Long roomId, Pageable pageable);
    
    @Query(value = """
        SELECT * FROM messages 
        WHERE ((sender_id = :userId1 AND recipient_id = :userId2) 
           OR (sender_id = :userId2 AND recipient_id = :userId1))
        ORDER BY created_at DESC
        """, nativeQuery = true)
    List<Message> findPrivateMessages(@Param("userId1") Long userId1, 
                                      @Param("userId2") Long userId2, 
                                      Pageable pageable);
    
    List<Message> findByRecipientIdAndIsReadFalse(Long recipientId);
}

