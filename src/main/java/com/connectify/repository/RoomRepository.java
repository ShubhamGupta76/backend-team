package com.connectify.repository;

import com.connectify.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByIsPrivateFalse();
    List<Room> findByCreatedById(Long userId);
}

