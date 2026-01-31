package com.eventmanager.eventservice.repositories;

import com.eventmanager.eventservice.entities.EventMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;

@RepositoryRestResource(collectionResourceRel = "event_media", path = "event_media")
@CrossOrigin("*")
public interface EventMediaRepository extends JpaRepository<EventMedia, Long> {
    List<EventMedia> findByEventIdAndFileType(Long eventId, EventMedia.FileType fileType);
}
