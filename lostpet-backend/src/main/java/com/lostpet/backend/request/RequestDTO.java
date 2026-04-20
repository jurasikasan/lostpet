package com.lostpet.backend.request;

import com.lostpet.backend.pet.SimilarPetDTO;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Builder
public class RequestDTO {
    private Long id;
    private Double lat;
    private Double lon;
    private String origin;
    private String status; // TODO @Enumerated ?
    private String resolution;
    private String data;
    private Date createdAt;
    private Date closedAt;
    private Date reportedAt;
    private String thumbnail;
    private List<SimilarPetDTO> suggestionsLost;
    private List<SimilarPetDTO> suggestionsFound;
}
