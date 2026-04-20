package com.lostpet.backend.pet;

import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;


import java.util.Date;

@Entity
@Data
@Builder
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private Long imageId;
    private Float score;
    private Integer clazz;
    @Column
    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = 2048) // dimensions
    private float[] embedding;

    @Column(name = "geo_location", columnDefinition = "public.geography(Point, 4326)")
    private Point geoLocation; // PostGIS for storing lat/lon
    private int[] box;
    private Date reportedAt;
    private Date createdAt;

    public static Point createPoint(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) return null;
        GeometryFactory factory = new GeometryFactory(new PrecisionModel(), 4326);
        return factory.createPoint(new Coordinate(longitude, latitude)); // X = Lon, Y = Lat
    }
}