package com.lostpet.backend.report;

public class ReportMapper {
    public static Report toEntity(ReportDTO dto) {
        return Report.builder()
                .origin(dto.getOrigin())
                .id(dto.getId())
                .lat(dto.getLat())
                .lon(dto.getLon())
                .createdAt(dto.getCreatedAt())
                .reportedAt(dto.getReportedAt())
                .build();
    }

    public static ReportDTO toDTO(Report entity) {
        return ReportDTO.builder()
                .origin(entity.getOrigin())
                .id(entity.getId())
                .lat(entity.getLat())
                .lon(entity.getLon())
                .createdAt(entity.getCreatedAt())
                .reportedAt(entity.getReportedAt())
                .build();
    }
}
