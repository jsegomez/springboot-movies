package com.jsegomez.movies.repository;

import com.jsegomez.movies.entity.ContentRatingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContentRatingRepository extends JpaRepository<ContentRatingEntity, Long> {
    Optional<ContentRatingEntity> findByIdAndActiveTrue(Long id);
}
