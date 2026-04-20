package com.lostpet.backend.pet;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PetRepository
        extends CrudRepository<Pet, Long>,
        PagingAndSortingRepository<Pet, Long>,
        JpaSpecificationExecutor<Pet> {

    @Query(value = """
                SELECT
                    p.id,
                    p.geo_location,
                    cosine_distance(p.embedding, p2.embedding) AS similarity,
                    i.thumbnail,
                    i.request_id,
                    i.report_id
                FROM Pet p
                JOIN image i ON p.image_id = i.id
                JOIN pet p2 ON p2.id = :id
                JOIN request r ON i.request_id = r.id
                WHERE p.id <> :id
                  AND p.clazz = p2.clazz
                  AND i.request_id IS NOT NULL
                  AND ST_DWithin(p.geo_location, p2.geo_location, :radius)
                  AND r.status = 'NEW'
                ORDER BY similarity
                LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findSimilarPetsLost(
            @Param("id") long exceptId,
            @Param("limit") int limit,
            @Param("radius") double radius
    );

    @Query(value = """
                SELECT
                    p.id,
                    p.geo_location,
                    cosine_distance(p.embedding, p2.embedding) AS similarity,
                    i.thumbnail,
                    i.request_id,
                    i.report_id
                FROM Pet p
                JOIN image i ON p.image_id = i.id
                JOIN pet p2 ON p2.id = :id
                JOIN request r on i.request_id = r.id
                WHERE p.id <> :id
                  AND p.clazz = p2.clazz
                  AND i.request_id IS NOT NULL
                  AND p.reported_at <= (p2.reported_at + INTERVAL '24 HOURS')
                  AND ST_DWithin(p.geo_location, p2.geo_location, :radius)
                  AND r.status = 'NEW'
                ORDER BY similarity
                LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findSimilarPetsLostBefore(
            @Param("id") long exceptId,
            @Param("limit") int limit,
            @Param("radius") double radius
    );


    @Query(value = """
                SELECT
                    p.id,
                    p.geo_location,
                    cosine_distance(p.embedding, p2.embedding) AS similarity,
                    i.thumbnail,
                    i.request_id,
                    i.report_id
                FROM Pet p
                JOIN image i ON p.image_id = i.id
                JOIN pet p2 ON p2.id = :id
                JOIN report r ON i.report_id = r.id
                WHERE p.id <> :id
                  AND p.clazz = p2.clazz
                  AND i.report_id IS NOT NULL
                  AND ST_DWithin(p.geo_location, p2.geo_location, :radius)
                ORDER BY similarity
                LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findSimilarPetsFound(
            @Param("id") long exceptId,
            @Param("limit") int limit,
            @Param("radius") double radius
    );

    @Query(value = """
                SELECT
                    p.id,
                    p.geo_location,
                    cosine_distance(p.embedding, p2.embedding) AS similarity,
                    i.thumbnail,
                    i.request_id,
                    i.report_id
                FROM Pet p
                JOIN image i ON p.image_id = i.id
                JOIN pet p2 ON p2.id = :id
                JOIN report r ON r.id = i.report_id
                WHERE p.id <> :id
                  AND p.clazz = p2.clazz
                  AND i.report_id IS NOT NULL
                  AND ST_DWithin(p.geo_location, p2.geo_location, :radius)
                  AND p.reported_at >= (p2.reported_at - INTERVAL '24 HOURS')
            
                ORDER BY similarity
                LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> findSimilarPetsFoundAfter(
            @Param("id") long exceptId,
            @Param("limit") int limit,
            @Param("radius") double radius
    );

    Pet findFirstByImageId(final Long imageId);

}
