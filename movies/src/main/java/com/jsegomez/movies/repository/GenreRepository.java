package com.jsegomez.movies.repository;

import com.jsegomez.movies.entity.GenreEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GenreRepository extends JpaRepository<GenreEntity, Long> {
    Optional<GenreEntity> findByIdAndActiveTrue(Long id);
}
