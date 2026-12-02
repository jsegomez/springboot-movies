package com.jsegomez.movies.repository;

import com.jsegomez.movies.entity.ContentRatingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentRatingRepository extends JpaRepository<ContentRatingEntity, Long> {
}
