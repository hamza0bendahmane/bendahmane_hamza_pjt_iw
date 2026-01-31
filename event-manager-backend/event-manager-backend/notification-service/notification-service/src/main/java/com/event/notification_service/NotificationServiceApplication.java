package com.event.notification_service;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;

/* -------------------------------
   ENTITY : Notification
--------------------------------- */
@Entity
@Table(name = "notifications")
class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;   // ID du user
    private Long eventId;  // ID de l'event
    private String message;

    @Enumerated(EnumType.STRING)
    private Type type;

    public enum Type {
        CONFIRMATION, UPDATE, REMINDER, CANCELLED
    }

    public Notification() {}

    public Notification(Long userId, Long eventId, String message, Type type) {
        this.userId = userId;
        this.eventId = eventId;
        this.message = message;
        this.type = type;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
}

/* -------------------------------
   REPOSITORY
--------------------------------- */
@CrossOrigin("*")
interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserId(Long userId);
    List<Notification> findByEventId(Long eventId);
}

/* -------------------------------
   REST CONTROLLER
--------------------------------- */
@RestController
@RequestMapping("/notifications")
@CrossOrigin("*")
class NotificationController {

    private final NotificationRepository notificationRepository;

    public NotificationController(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @GetMapping
    public List<Notification> getAll() {
        return notificationRepository.findAll();
    }

    @GetMapping("/{id}")
    public Notification getById(@PathVariable Long id) {
        return notificationRepository.findById(id).orElse(null);
    }

    @PostMapping
    public Notification create(@RequestBody Notification notification) {
        return notificationRepository.save(notification);
    }

    @PutMapping("/{id}")
    public Notification update(@PathVariable Long id, @RequestBody Notification updated) {
        Notification n = notificationRepository.findById(id).orElse(null);
        if (n == null) return null;

        n.setUserId(updated.getUserId());
        n.setEventId(updated.getEventId());
        n.setMessage(updated.getMessage());
        n.setType(updated.getType());

        return notificationRepository.save(n);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        notificationRepository.deleteById(id);
    }

    // 🔎 Search notifications by userId or eventId
    @GetMapping("/user/{userId}")
    public List<Notification> getByUser(@PathVariable Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    @GetMapping("/event/{eventId}")
    public List<Notification> getByEvent(@PathVariable Long eventId) {
        return notificationRepository.findByEventId(eventId);
    }
}

/* -------------------------------
   SPRING BOOT APPLICATION
--------------------------------- */
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }

    // ➕ Preload some notifications
   // @Bean
   // CommandLineRunner init(NotificationRepository notificationRepository) {
     //   return args -> {
           // notificationRepository.save(new Notification(10L, 1L, "Votre participation est confirmée", Notification.Type.CONFIRMATION));
           // notificationRepository.save(new Notification(11L, 2L, "Mise à jour de l'événement", Notification.Type.UPDATE));
        //};
   // }
}
