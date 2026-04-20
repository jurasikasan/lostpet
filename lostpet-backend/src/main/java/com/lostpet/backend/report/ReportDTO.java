package com.lostpet.backend.report;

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
public class ReportDTO {
    private Long id;
    private Double lat;
    private Double lon;
    private String origin;
    private String thumbnail;
    private Date createdAt;
    private Date reportedAt;
    private List<SimilarPetDTO> suggestionsLost;
    private List<SimilarPetDTO> suggestionsFound;
}
