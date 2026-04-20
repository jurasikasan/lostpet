package com.lostpet.backend.pet;

import org.locationtech.jts.geom.Point;

public class PetMapper {

    public static double getLatitude(Point geoLocation) {
        if (geoLocation == null) return 0;
        return geoLocation.getY();
    }

    public static double getLongitude(Point geoLocation) {
        if (geoLocation == null) return 0;
        return geoLocation.getX();
    }

    public static org.locationtech.jts.geom.Point convertGeolatteToJts(org.geolatte.geom.Point<?> geolattePoint) {
        if (geolattePoint == null) return null;
        try {
            String wktWithSrid = org.geolatte.geom.codec.Wkt.toWkt(geolattePoint); // Convert to WKT
            String wkt = wktWithSrid.replaceFirst("SRID=\\d+;", "");
            org.locationtech.jts.io.WKTReader reader = new org.locationtech.jts.io.WKTReader(
                    new org.locationtech.jts.geom.GeometryFactory(new org.locationtech.jts.geom.PrecisionModel(), 4326)
            );
            return (org.locationtech.jts.geom.Point) reader.read(wkt);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert Geolatte Point to JTS Point", e);
        }
    }

    public static SimilarPetDTO toApiDTO(Object[] row) {
        Point point = convertGeolatteToJts((org.geolatte.geom.Point<?>) row[1]);
        return SimilarPetDTO.builder()
                .id(((Number) row[0]).longValue())
                .lat(getLatitude(point))
                .lon(getLongitude(point))
                .similarity(((Number) row[2]).doubleValue())
                .thumbnail((String) row[3])
                .requestId(((Long) row[4]))
                .reportId(((Long) row[5]))
                .build();
    }
}
