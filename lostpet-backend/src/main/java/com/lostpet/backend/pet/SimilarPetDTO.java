package com.lostpet.backend.pet;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Builder
public class SimilarPetDTO {
    private Long id;
    private Double lat;
    private Double lon;
    private Double similarity;
    private String thumbnail;
    private Long requestId;
    private Long reportId;
}