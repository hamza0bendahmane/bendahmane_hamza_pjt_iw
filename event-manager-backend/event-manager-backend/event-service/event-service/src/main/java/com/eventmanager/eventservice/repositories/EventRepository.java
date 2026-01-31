package com.eventmanager.eventservice.repositories;

import com.eventmanager.eventservice.entities.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;

@RepositoryRestResource(collectionResourceRel = "events", path = "events")
@CrossOrigin("*")
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByOrganizer(String organizer);

    List<Event> findByTitleContainingIgnoreCase(String title);
}
