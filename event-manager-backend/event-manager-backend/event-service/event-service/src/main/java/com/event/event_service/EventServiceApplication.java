package com.event.event_service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.jayway.jsonpath.internal.Path;


/* -------------------------------------------
   ENTITY : Event
-------------------------------------------- */
@Entity
class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private String location;
    private String date;
    private String organizer;

    // Constructors
    public Event() {}

    public Event(String title, String description, String location, String date, String organizer) {
        this.title = title;
        this.description = description;
        this.location = location;
        this.date = date;
        this.organizer = organizer;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getOrganizer() { return organizer; }
    public void setOrganizer(String organizer) { this.organizer = organizer; }
}



/* -------------------------------------------
REPOSITORY
-------------------------------------------- */
@RepositoryRestResource(collectionResourceRel = "events", path = "events")
@CrossOrigin("*")
interface EventRepository extends JpaRepository<Event, Long> {
 List<Event> findByOrganizer(String organizer);
 List<Event> findByTitleContainingIgnoreCase(String title);
}



@Entity
@Table(name = "event_media")
class EventMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileUrl;

    @Enumerated(EnumType.STRING)
    private FileType fileType;

    private Long eventId;

    public EventMedia() {}

    public EventMedia(String fileUrl, FileType fileType, Long eventId) {
        this.fileUrl = fileUrl;
        this.fileType = fileType;
        this.eventId = eventId;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }

    public FileType getFileType() { return fileType; }
    public void setFileType(FileType fileType) { this.fileType = fileType; }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    // Enum pour le type de fichier
    public enum FileType {
        image, video, document
    }
}

@RepositoryRestResource(collectionResourceRel = "event_media", path = "event_media")
@CrossOrigin("*")
interface EventMediaRepository extends JpaRepository<EventMedia, Long> {
    List<EventMedia> findByEventIdAndFileType(Long eventId, EventMedia.FileType fileType);
}

@Entity
@Table(name = "participations")
class Participation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long eventId;

    private String status;

    private LocalDateTime createdAt;

    public Participation() {}

    public Participation(Long userId, Long eventId, String status) {
        this.userId = userId;
        this.eventId = eventId;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

@RepositoryRestResource
@CrossOrigin("*")
interface ParticipationRepository extends JpaRepository<Participation, Long> {
	Long countByEventId(Long eventId);
	List<Participation> findByUserId(Long userId);

    List<Participation> findByEventId(Long eventId);
    List<Participation> findByUserIdAndEventId(Long userId, Long eventId);
    
    boolean existsByUserIdAndEventId(Long userId, Long eventId);
}


/* -------------------------------------------
REST CONTROLLER
-------------------------------------------- */
@RestController
@RequestMapping("/events")
@CrossOrigin("*")
class EventController {

 private final EventRepository eventRepository;
 private final EventMediaRepository eventMediaRepository;
 private final ParticipationRepository participationRepository;
 public EventController(EventRepository eventRepository, EventMediaRepository eventMediaRepository, ParticipationRepository participationRepository) {
     this.eventRepository = eventRepository;
     this.eventMediaRepository = eventMediaRepository;
     this.participationRepository = participationRepository;
 }
 
 
 @GetMapping
 public List<Event> getAll() {
     return eventRepository.findAll();
 }

 @GetMapping("/{id}")
 public Event getById(@PathVariable Long id) {
     return eventRepository.findById(id).orElse(null);
 }
//➕ CREATE event
 @PostMapping
 public Event create(@RequestBody Event event) {
     return eventRepository.save(event);
 }

 @PutMapping("/{id}")
 public Event update(@PathVariable Long id, @RequestBody Event updated) {
     Event e = eventRepository.findById(id).orElse(null);
     if (e == null) return null;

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

//🔹 Récupérer toutes les photos d'un événement
 @GetMapping("/{id}/photos")
 public List<String> getEventPhotos(@PathVariable Long id) {
     List<EventMedia> mediaList = eventMediaRepository.findByEventIdAndFileType(id, EventMedia.FileType.image);
     return mediaList.stream()
                     .map(EventMedia::getFileUrl)
                     .toList();
 }
 
 @PostMapping("/{eventId}/upload-photo")
 public String uploadPhoto(
         @PathVariable Long eventId,
         @RequestParam("file") MultipartFile file) {

     if (file.isEmpty()) {
         return "No file uploaded";
     }

     try {
         // 1️⃣ Define a folder to save uploaded files
         String uploadDir = "uploads/event_photos/";
         File dir = new File(uploadDir);
         if (!dir.exists()) {
             dir.mkdirs();
         }

         // 2️⃣ Generate a unique filename to avoid conflicts
         String originalFilename = file.getOriginalFilename();
         String extension = "";
         if (originalFilename != null && originalFilename.contains(".")) {
             extension = originalFilename.substring(originalFilename.lastIndexOf("."));
         }
         String newFilename = "event_" + eventId + "_" + System.currentTimeMillis() + extension;

         // 3️⃣ Save the file to the server
         java.nio.file.Path filePath = Paths.get(uploadDir, newFilename);
         Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

         // 4️⃣ Save a record in EventMedia
         EventMedia media = new EventMedia();
         media.setEventId(eventId);
         media.setFileType(EventMedia.FileType.image);
         media.setFileUrl("/" + uploadDir + newFilename); // URL to serve the image
         eventMediaRepository.save(media);

         return "Photo uploaded successfully";

     } catch (IOException e) {
         e.printStackTrace();
         return "Error uploading photo";
     }
 }

 
 
 // 🔎 Search events by name
 @GetMapping("/search")
 public List<Event> searchEvents(@RequestParam String name) {
     return eventRepository.findByTitleContainingIgnoreCase(name);
    
 }
 
 
 //Register user to event
 @PostMapping("/{eventId}/register")
 public String registerForEvent(@PathVariable Long eventId, @RequestBody RegisterRequest req) {

     if (participationRepository.existsByUserIdAndEventId(req.userId, eventId)) {
         return "User already registered for this event";
     }

     Participation p = new Participation(req.userId, eventId, "REGISTERED");
     participationRepository.save(p);

     return "Registration successful";
 }

 static class RegisterRequest {
     public Long userId;
 }
//Check if user is already registered
 @GetMapping("/{eventId}/is-registered/{userId}")
 public boolean isRegistered(
         @PathVariable Long eventId,
         @PathVariable Long userId) {
     return participationRepository.existsByUserIdAndEventId(userId, eventId);
 }
//Mes participations
 @GetMapping("/{userId}/participations")
 public List<Event> getUserParticipations(@PathVariable Long userId) {

     List<Participation> participations = participationRepository.findByUserId(userId);

     return participations.stream()
             .map(p -> eventRepository.findById(p.getEventId()).orElse(null))
             .filter(e -> e != null)
             .toList();
 }
 
 //Liste des participants
 @GetMapping("/{eventId}/participants")
 public List<Participation> getEventParticipants(@PathVariable Long eventId) {
     return participationRepository.findByEventId(eventId);
 }
 
//🔹 Get stats for all events of a specific organizer
 @GetMapping("/stats/{organizer}")
 public List<EventStatsDTO> getEventStats(@PathVariable String organizer) {
     List<Event> events = eventRepository.findByOrganizer(organizer);

     return events.stream().map(event -> {
         long participantsCount = participationRepository.countByEventId(event.getId());
         return new EventStatsDTO(event.getId(), event.getTitle(), participantsCount);
     }).collect(Collectors.toList());
 }
 
 public class EventStatsDTO {
	    private Long eventId;
	    private String title;
	    private Long participantsCount;

	    public EventStatsDTO(Long eventId, String title, Long participantsCount) {
	        this.eventId = eventId;
	        this.title = title;
	        this.participantsCount = participantsCount;
	    }

	    // getters & setters
	    public Long getEventId() {
	        return eventId;
	    }

	    public void setEventId(Long eventId) {
	        this.eventId = eventId;
	    }

	    public String getTitle() {
	        return title;
	    }

	    public void setTitle(String title) {
	        this.title = title;
	    }

	    public Long getParticipantsCount() {
	        return participantsCount;
	    }

	    public void setParticipantsCount(Long participantsCount) {
	        this.participantsCount = participantsCount;
	    }
	}

 
 //Cancel participation
 
//Cancel participation / Unregister user from event
@DeleteMapping("/{eventId}/unregister")
public String unregisterFromEvent(
      @PathVariable Long eventId,
      @RequestBody UnregisterRequest req) {

  // 1. Check if participation exists
  List<Participation> participations =
          participationRepository.findByUserIdAndEventId(req.userId, eventId);

  if (participations.isEmpty()) {
      return "User is not registered for this event";
  }

  // 2. Delete the participation (only one should exist)
  participationRepository.delete(participations.get(0));

  return "Participation cancelled";
}

//Request body for unregister
static class UnregisterRequest {
  public Long userId;
}
 




 
 
}


@SpringBootApplication
public class EventServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventServiceApplication.class, args);
    }
    
    
 // ➕ Bean to preload some events into the DB
   // @Bean
   // CommandLineRunner initDatabase(EventRepository eventRepository) {
        //return args -> {
          //  eventRepository.save(new Event(
           //     "Spring Boot Workshop",
              //  "Learn Spring Boot basics",
              //  "Algiers",
               // "2025-12-15",
               // "Tech Academy"
           // ));

           // eventRepository.save(new Event(
               // "React Conference",
               // "All about React and frontend development",
             //   "Oran",
             //   "2025-12-20",
              //  "Dev Community"
           // ));

          //  eventRepository.save(new Event(
              //  "Open Source Meetup",
            //    "Networking for open source enthusiasts",
             //   "Constantine",
            //    "2025-12-25",
              //  "OSS Group"
            //));

            //System.out.println("Sample events added to the database!");
       // };
   // }
}


