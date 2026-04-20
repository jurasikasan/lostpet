package com.lostpet.backend.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class PetExtractedDTO {
    private Long id;
    private String file;
    private int[] box;
    private Float score;
    @JsonProperty("class")
    private Integer clazz;
    private float[] embedding;
}
