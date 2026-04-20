package com.lostpet.backend.request;

public class RequestMapper {
    public static Request toEntity(RequestDTO dto) {
        return Request.builder()
                .origin(dto.getOrigin())
                .status(dto.getStatus())
                .data(dto.getData())
                .id(dto.getId())
                .lat(dto.getLat())
                .lon(dto.getLon())
                .createdAt(dto.getCreatedAt())
                .resolution(dto.getResolution())
                .closedAt(dto.getClosedAt())
                .reportedAt(dto.getReportedAt())
                .build();
    }

    public static RequestDTO toResponse(Request entity) {
        return RequestDTO.builder()
                .origin(entity.getOrigin())
                .status(entity.getStatus())
                .data(entity.getData())
                .id(entity.getId())
                .lat(entity.getLat())
                .lon(entity.getLon())
                .createdAt(entity.getCreatedAt())
                .resolution(entity.getResolution())
                .closedAt(entity.getClosedAt())
                .reportedAt(entity.getReportedAt())
                .build();
    }
}
