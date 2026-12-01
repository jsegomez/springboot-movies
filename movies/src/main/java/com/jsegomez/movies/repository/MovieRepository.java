package com.jsegomez.movies.repository;

import com.jsegomez.movies.entity.MovieEntity;
import org.springframework.data.repository.CrudRepository;

public interface MovieRepository extends CrudRepository<MovieEntity, Long> {
}
