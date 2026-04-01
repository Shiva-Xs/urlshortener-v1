package com.shivaxdev.urlshortener.domain.repositories;

import com.shivaxdev.urlshortener.domain.entities.ShortUrl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {

    Optional<ShortUrl> findByShortKey(String shortKey);

    boolean existsByShortKey(String shortKey);

    @Query(value = "select su from ShortUrl su where su.createdBy.id = :userId",
           countQuery = "select count(su) from ShortUrl su where su.createdBy.id = :userId")
    Page<ShortUrl> findByCreatedById(@Param("userId") Long userId, Pageable pageable);

    // Atomic increment — avoids the lost-update race condition from read-modify-write.
    @Modifying
    @Query("UPDATE ShortUrl su SET su.clickCount = su.clickCount + 1 WHERE su.id = :id")
    void incrementClickCount(@Param("id") Long id);

    // Returns the number of rows actually deleted so the REST response
    // reports the real count rather than the number of IDs requested.
    @Modifying
    @Query("DELETE FROM ShortUrl su WHERE su.id IN :ids AND su.createdBy.id = :userId")
    int deleteByIdInAndCreatedById(@Param("ids") List<Long> ids, @Param("userId") Long userId);
}
