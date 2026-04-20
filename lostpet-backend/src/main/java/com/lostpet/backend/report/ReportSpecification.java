package com.lostpet.backend.report;

import org.springframework.data.jpa.domain.Specification;

import java.util.Date;

public class ReportSpecification {
    private ReportSpecification() {

    }

    public static Specification<Report> reportedAtGreaterOrEqualsTo(Date from) {
        return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("reportedAt"), from);
    }

    public static Specification<Report> withinDistance(double centerLat, double centerLon, int meters ) {
        // TODO switch to postgis
        // 6378000 Size of the Earth (in meters)
        double longitudeD = (Math.asin(meters / (6378000 * Math.cos(Math.PI*centerLat/180))))*180/Math.PI;
        double latitudeD = (Math.asin((double)meters / (double)6378000))*180/Math.PI;

        double latitudeMax = centerLat+(latitudeD);
        double latitudeMin = centerLat-(latitudeD);
        double longitudeMax = centerLon+(longitudeD);
        double longitudeMin = centerLon-(longitudeD);
        Specification<Report> spec = (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("lat"), latitudeMin);
        spec = spec.and((root, query, builder) -> builder.lessThanOrEqualTo(root.get("lat"), latitudeMax));
        spec = spec.and((root, query, builder) -> builder.greaterThanOrEqualTo(root.get("lon"), longitudeMin));
        spec = spec.and((root, query, builder) -> builder.lessThanOrEqualTo(root.get("lon"), longitudeMax));
        return spec;
    }
}
