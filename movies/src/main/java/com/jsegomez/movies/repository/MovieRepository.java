package com.jsegomez.movies.repository;

import com.jsegomez.movies.entity.MovieEntity;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MovieRepository extends JpaRepository<MovieEntity, Long> {

    @Override
    @NonNull
    @EntityGraph(attributePaths = {"genre", "contentRating"})
    List<MovieEntity> findAll();

    @Override
    @NonNull
    @EntityGraph(attributePaths = {"genre", "contentRating"})
    Optional<MovieEntity> findById(Long id);

    boolean existsByTitleIgnoreCase(String title);

    boolean existsByTitleIgnoreCaseAndIdNot(String title, Long id);
}