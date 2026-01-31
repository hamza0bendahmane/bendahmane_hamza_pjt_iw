package com.eventmanager.eventservice.controllers;

import com.eventmanager.eventservice.entities.Event;
import com.eventmanager.eventservice.entities.EventMedia;
import com.eventmanager.eventservice.entities.Participation;
import com.eventmanager.eventservice.repositories.EventMediaRepository;
import com.eventmanager.eventservice.repositories.EventRepository;
import com.eventmanager.eventservice.repositories.ParticipationRepository;
import com.eventmanager.eventservice.services.EventService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/events")
@CrossOrigin("*")
public class EventController {

    private final EventRepository eventRepository;
    private final EventMediaRepository eventMediaRepository;
    private final ParticipationRepository participationRepository;
    private final EventService eventService;

    public EventController(EventRepository eventRepository,
            EventMediaRepository eventMediaRepository,
            ParticipationRepository participationRepository,
            EventService eventService) {
        this.eventRepository = eventRepository;
        this.eventMediaRepository = eventMediaRepository;
        this.participationRepository = participationRepository;
        this.eventService = eventService;
    }

    @GetMapping
    public List<Event> getAll() {
        return eventRepository.findAll();
    }

    @GetMapping("/{id}")
    public Event getById(@PathVariable Long id) {
        return eventRepository.findById(id).orElse(null);
    }

    @PostMapping
    public Event create(@RequestBody Event event) {
        return eventRepository.save(event);
    }

    @PutMapping("/{id}")
    public Event update(@PathVariable Long id, @RequestBody Event updated) {
        Event e = eventRepository.findById(id).orElse(null);
        if (e == null)
            return null;

        e.setTitle(updated.getTitle());
        e.setDescription(updated.getDescription());
        e.setLocation(updated.getLocation());
        e.setDate(updated.getDate());
        e.setOrganizer(updated.getOrganizer());

        return eventRepository.save(e);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        eventRepository.deleteById(id);
    }

    @GetMapping("/{id}/photos")
    public List<String> getEventPhotos(@PathVariable Long id) {
        List<EventMedia> mediaList = eventMediaRepository.findByEventIdAndFileType(id, EventMedia.FileType.image);
        return mediaList.stream()
                .map(EventMedia::getFileUrl)
                .toList();
    }

    @PostMapping("/{eventId}/upload-photo")
    public String uploadPhoto(@PathVariable Long eventId, @RequestParam("file") MultipartFile file) {
        try {
            return eventService.uploadEventPhoto(eventId, file);
        } catch (IOException e) {
            return "Error uploading photo: " + e.getMessage();
        }
    }

    @GetMapping("/search")
    public List<Event> searchEvents(@RequestParam String name) {
        return eventRepository.findByTitleContainingIgnoreCase(name);
    }

    @PostMapping("/{eventId}/register")
    public String registerForEvent(@PathVariable Long eventId, @RequestBody RegisterRequest req) {
        return eventService.registerForEvent(eventId, req.getUserId());
    }

    @GetMapping("/{eventId}/is-registered/{userId}")
    public boolean isRegistered(@PathVariable Long eventId, @PathVariable Long userId) {
        return participationRepository.existsByUserIdAndEventId(userId, eventId);
    }

    @GetMapping("/{userId}/participations")
    public List<Event> getUserParticipations(@PathVariable Long userId) {
        List<Participation> participations = participationRepository.findByUserId(userId);
        return participations.stream()
                .map(p -> eventRepository.findById(p.getEventId()).orElse(null))
                .filter(e -> e != null)
                .toList();
    }

    @GetMapping("/{eventId}/participants")
    public List<Participation> getEventParticipants(@PathVariable Long eventId) {
        return participationRepository.findByEventId(eventId);
    }

    @GetMapping("/stats/{organizer}")
    public List<EventStatsDTO> getEventStats(@PathVariable String organizer) {
        List<Event> events = eventRepository.findByOrganizer(organizer);
        return events.stream().map(event -> {
            long participantsCount = participationRepository.countByEventId(event.getId());
            return new EventStatsDTO(event.getId(), event.getTitle(), participantsCount);
        }).collect(Collectors.toList());
    }

    @DeleteMapping("/{eventId}/unregister")
    public String unregisterFromEvent(@PathVariable Long eventId, @RequestBody UnregisterRequest req) {
        List<Participation> participations = participationRepository.findByUserIdAndEventId(req.getUserId(), eventId);
        if (participations.isEmpty()) {
            return "User is not registered for this event";
        }
        participationRepository.delete(participations.get(0));
        return "Participation cancelled";
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegisterRequest {
        private Long userId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UnregisterRequest {
        private Long userId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EventStatsDTO {
        private Long eventId;
        private String title;
        private Long participantsCount;
    }
}
