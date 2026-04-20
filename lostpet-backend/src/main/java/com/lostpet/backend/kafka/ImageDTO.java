package com.lostpet.backend.kafka;

import lombok.*;

@Data
@Builder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class ImageDTO {
    private Long id;
    private String file;
}
