package com.lostpet.backend.image;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Builder
public class ImageDTO {
    private Long id;
    private Double lat;
    private Double lon;
    private String originalFile;
    private String thumbnail;
    private Date createdAt;
}
