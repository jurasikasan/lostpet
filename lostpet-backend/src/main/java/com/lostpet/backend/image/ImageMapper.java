package com.lostpet.backend.image;

public class ImageMapper {
    public static Image toEntity(ImageDTO dto) {
        return Image.builder()
                .id(dto.getId())
                .lat(dto.getLat())
                .lon(dto.getLon())
                .originalFile(dto.getOriginalFile())
                .build();
    }

    public static ImageDTO toDTO(Image entity) {
        return ImageDTO.builder()
                .id(entity.getId())
                .lat(entity.getLat())
                .lon(entity.getLon())
                .originalFile(entity.getOriginalFile())
                .thumbnail(entity.getThumbnail())
                .build();
    }
}
