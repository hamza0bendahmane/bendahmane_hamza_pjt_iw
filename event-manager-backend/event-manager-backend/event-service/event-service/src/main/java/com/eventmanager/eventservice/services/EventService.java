package com.eventmanager.eventservice.services;

import com.eventmanager.eventservice.entities.EventMedia;
import com.eventmanager.eventservice.entities.Participation;
import com.eventmanager.eventservice.repositories.EventMediaRepository;
import com.eventmanager.eventservice.repositories.ParticipationRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class EventService {

    private final EventMediaRepository eventMediaRepository;
    private final ParticipationRepository participationRepository;

    public EventService(EventMediaRepository eventMediaRepository, ParticipationRepository participationRepository) {
        this.eventMediaRepository = eventMediaRepository;
        this.participationRepository = participationRepository;
    }

    public String uploadEventPhoto(Long eventId, MultipartFile file) throws IOException {
        String uploadDir = "uploads/event_photos/";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = "event_" + eventId + "_" + System.currentTimeMillis() + extension;

        Path filePath = Paths.get(uploadDir, newFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        EventMedia media = new EventMedia();
        media.setEventId(eventId);
        media.setFileType(EventMedia.FileType.image);
        media.setFileUrl("/" + uploadDir + newFilename);
        eventMediaRepository.save(media);

        return "Photo uploaded successfully";
    }

    public String registerForEvent(Long eventId, Long userId) {
        if (participationRepository.existsByUserIdAndEventId(userId, eventId)) {
            return "User already registered for this event";
        }
        Participation p = new Participation(userId, eventId, "REGISTERED");
        participationRepository.save(p);
        return "Registration successful";
    }
}
