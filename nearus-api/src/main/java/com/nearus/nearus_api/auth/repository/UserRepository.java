
package com.nearus.nearus_api.auth.repository;

import com.nearus.nearus_api.auth.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import java.time.Instant;



import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
   
Page<User> findAllByIdNotOrderByIdAsc(Long id, Pageable pageable);

    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
    
Page<User> findAllByIdNotAndDiscoverableTrueOrderByIdAsc(
    Long id, Pageable pageable);
@Query("""
    SELECT u
    FROM User u
    WHERE u.id <> :currentUserId
      AND u.discoverable = TRUE
      AND NOT EXISTS (
          SELECT b.id
          FROM UserBlock b
          WHERE (b.id.blockerId = :currentUserId
                 AND b.id.blockedId = u.id)
             OR (b.id.blockerId = u.id
                 AND b.id.blockedId = :currentUserId)
      )
    ORDER BY u.id ASC
    """)
Page<User> findDiscoverableUsersExcludingBlocked(
    @Param("currentUserId") Long currentUserId,
    Pageable pageable
);

@Query("""
    SELECT u
    FROM User u
    WHERE u.id <> :currentUserId
      AND u.discoverable = TRUE
      AND u.locationSharingEnabled = TRUE
      AND u.latitude IS NOT NULL
      AND u.longitude IS NOT NULL
      AND u.locationUpdatedAt >= :cutoff
      AND NOT EXISTS (
          SELECT b.id
          FROM UserBlock b
          WHERE (b.id.blockerId = :currentUserId
                 AND b.id.blockedId = u.id)
             OR (b.id.blockerId = u.id
                 AND b.id.blockedId = :currentUserId)
      )
    ORDER BY u.id ASC
    """)
Page<User> findNearbyDiscoverableUsersExcludingBlocked(
    @Param("currentUserId") Long currentUserId,
    @Param("cutoff") java.time.Instant cutoff,
    Pageable pageable
);

@Query(
    value = """
        SELECT u.*
        FROM users u
        WHERE u.id <> :currentUserId
          AND u.discoverable = TRUE
          AND u.location_sharing_enabled = TRUE
          AND u.latitude IS NOT NULL
          AND u.longitude IS NOT NULL
          AND u.location_updated_at >= :cutoff

          -- Exclude users blocked in either direction.
          AND NOT EXISTS (
              SELECT 1
              FROM user_blocks b
              WHERE (
                  b.blocker_id = :currentUserId
                  AND b.blocked_id = u.id
              )
              OR (
                  b.blocker_id = u.id
                  AND b.blocked_id = :currentUserId
              )
          )

          -- Haversine distance in metres, using the mean radius of Earth.
          AND (
              6371000.0 * 2.0 * ASIN(
                  SQRT(
                      LEAST(
                          1.0,
                          GREATEST(
                              0.0,
                              POWER(
                                  SIN(
                                      RADIANS(
                                          u.latitude - :currentLatitude
                                      ) / 2.0
                                  ),
                                  2
                              )
                              +
                              COS(RADIANS(:currentLatitude))
                              * COS(RADIANS(u.latitude))
                              * POWER(
                                  SIN(
                                      RADIANS(
                                          u.longitude - :currentLongitude
                                      ) / 2.0
                                  ),
                                  2
                              )
                          )
                      )
                  )
              )
          ) <= :radiusMetres

        ORDER BY
          6371000.0 * 2.0 * ASIN(
              SQRT(
                  LEAST(
                      1.0,
                      GREATEST(
                          0.0,
                          POWER(
                              SIN(
                                  RADIANS(
                                      u.latitude - :currentLatitude
                                  ) / 2.0
                              ),
                              2
                          )
                          +
                          COS(RADIANS(:currentLatitude))
                          * COS(RADIANS(u.latitude))
                          * POWER(
                              SIN(
                                  RADIANS(
                                      u.longitude - :currentLongitude
                                  ) / 2.0
                              ),
                              2
                          )
                      )
                  )
              )
          ) ASC,
          u.id ASC
        """,
    countQuery = """
        SELECT COUNT(*)
        FROM users u
        WHERE u.id <> :currentUserId
          AND u.discoverable = TRUE
          AND u.location_sharing_enabled = TRUE
          AND u.latitude IS NOT NULL
          AND u.longitude IS NOT NULL
          AND u.location_updated_at >= :cutoff
          AND NOT EXISTS (
              SELECT 1
              FROM user_blocks b
              WHERE (
                  b.blocker_id = :currentUserId
                  AND b.blocked_id = u.id
              )
              OR (
                  b.blocker_id = u.id
                  AND b.blocked_id = :currentUserId
              )
          )
          AND (
              6371000.0 * 2.0 * ASIN(
                  SQRT(
                      LEAST(
                          1.0,
                          GREATEST(
                              0.0,
                              POWER(
                                  SIN(
                                      RADIANS(
                                          u.latitude - :currentLatitude
                                      ) / 2.0
                                  ),
                                  2
                              )
                              +
                              COS(RADIANS(:currentLatitude))
                              * COS(RADIANS(u.latitude))
                              * POWER(
                                  SIN(
                                      RADIANS(
                                          u.longitude - :currentLongitude
                                      ) / 2.0
                                  ),
                                  2
                              )
                          )
                      )
                  )
              )
          ) <= :radiusMetres
        """,
    nativeQuery = true
)
Page<User> findNearbyDiscoverableUsersExcludingBlocked(
    @Param("currentUserId") Long currentUserId,
    @Param("currentLatitude") double currentLatitude,
    @Param("currentLongitude") double currentLongitude,
    @Param("cutoff") Instant cutoff,
    @Param("radiusMetres") double radiusMetres,
    Pageable pageable
);
}
