package com.lostpet.backend.request;

import org.springframework.data.jpa.domain.Specification;

import java.util.Date;

public class RequestSpecification {
    private RequestSpecification() {

    }

    public static Specification<Request> reportedAtGreaterOrEqualsTo(Date from) {
        return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("reportedAt"), from);
    }

    public static Specification<Request> statusEquals(String status) {
        return (root, query, builder) -> builder.equal(root.get("status"), status);
    }

    public static Specification<Request> withinDistance(double centerLat, double centerLon, int meters) {
        // TODO switch to postgis
        // 6378000 Size of the Earth (in meters)
        double longitudeD = (Math.asin(meters / (6378000 * Math.cos(Math.PI * centerLat / 180)))) * 180 / Math.PI;
        double latitudeD = (Math.asin((double) meters / (double) 6378000)) * 180 / Math.PI;

        double latitudeMax = centerLat + (latitudeD);
        double latitudeMin = centerLat - (latitudeD);
        double longitudeMax = centerLon + (longitudeD);
        double longitudeMin = centerLon - (longitudeD);
        Specification<Request> spec = (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("lat"), latitudeMin);
        spec = spec.and((root, query, builder) -> builder.lessThanOrEqualTo(root.get("lat"), latitudeMax));
        spec = spec.and((root, query, builder) -> builder.greaterThanOrEqualTo(root.get("lon"), longitudeMin));
        spec = spec.and((root, query, builder) -> builder.lessThanOrEqualTo(root.get("lon"), longitudeMax));
        return spec;
    }
}
