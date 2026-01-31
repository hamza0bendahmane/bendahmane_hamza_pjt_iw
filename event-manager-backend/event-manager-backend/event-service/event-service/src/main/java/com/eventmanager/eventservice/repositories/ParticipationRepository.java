package com.eventmanager.eventservice.repositories;

import com.eventmanager.eventservice.entities.Participation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;

@RepositoryRestResource
@CrossOrigin("*")
public interface ParticipationRepository extends JpaRepository<Participation, Long> {
    Long countByEventId(Long eventId);

    List<Participation> findByUserId(Long userId);

    List<Participation> findByEventId(Long eventId);

    List<Participation> findByUserIdAndEventId(Long userId, Long eventId);

    boolean existsByUserIdAndEventId(Long userId, Long eventId);
}
