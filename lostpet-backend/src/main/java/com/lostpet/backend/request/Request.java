package com.lostpet.backend.request;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Data
@Builder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class Request {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private Double lat;
    private Double lon;
    private String origin;
    private String status; // TODO @Enumerated ?
    private String resolution;
    @Column(columnDefinition = "TEXT")
    private String data;
    private Date createdAt;
    private Date reportedAt;
    private Date closedAt;
}
