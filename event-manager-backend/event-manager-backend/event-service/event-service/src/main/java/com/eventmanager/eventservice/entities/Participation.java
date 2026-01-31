package com.eventmanager.eventservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "participations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Participation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long eventId;
    private String status;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Participation(Long userId, Long eventId, String status) {
        this.userId = userId;
        this.eventId = eventId;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }
}
