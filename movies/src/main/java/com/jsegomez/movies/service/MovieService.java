package com.jsegomez.movies.service;

import com.jsegomez.movies.dto.request.MovieRequest;
import com.jsegomez.movies.dto.response.MovieResponse;

import java.util.List;

public interface MovieService {

    List<MovieResponse> findAll();

    MovieResponse findById(Long id);

    MovieResponse create(MovieRequest request);

    MovieResponse update(Long id, MovieRequest request);

    void delete(Long id);
}