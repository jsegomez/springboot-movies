package com.jsegomez.movies.persistence.crud;

import com.jsegomez.movies.persistence.entity.MovieEntity;
import org.springframework.data.repository.CrudRepository;

public interface CrudMovieRepository extends CrudRepository<MovieEntity, Long> {
}
