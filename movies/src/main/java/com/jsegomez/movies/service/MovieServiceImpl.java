package com.jsegomez.movies.service;

import com.jsegomez.movies.dto.request.MovieRequest;
import com.jsegomez.movies.dto.response.MovieResponse;
import com.jsegomez.movies.entity.ContentRatingEntity;
import com.jsegomez.movies.entity.GenreEntity;
import com.jsegomez.movies.entity.MovieEntity;
import com.jsegomez.movies.exception.DuplicateResourceException;
import com.jsegomez.movies.exception.ResourceNotFoundException;
import com.jsegomez.movies.mapper.MovieMapper;
import com.jsegomez.movies.repository.ContentRatingRepository;
import com.jsegomez.movies.repository.GenreRepository;
import com.jsegomez.movies.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final ContentRatingRepository contentRatingRepository;
    private final MovieMapper movieMapper;

    @Override
    public List<MovieResponse> findAll() {
        return movieRepository.findAll()
                .stream()
                .map(movieMapper::toResponse)
                .toList();
    }

    @Override
    public MovieResponse findById(Long id) {
        return movieMapper.toResponse(getMovieOrThrow(id));
    }

    @Override
    @Transactional
    public MovieResponse create(MovieRequest request) {
        if (movieRepository.existsByTitleIgnoreCase(request.title())) {
            throw new DuplicateResourceException("Ya existe una película con el título: " + request.title());
        }

        MovieEntity movie = movieMapper.toEntity(
                request,
                getGenreOrThrow(request.genreId()),
                getContentRatingOrThrow(request.contentRatingId())
        );

        return movieMapper.toResponse(movieRepository.save(movie));
    }

    @Override
    @Transactional
    public MovieResponse update(Long id, MovieRequest request) {
        MovieEntity movie = getMovieOrThrow(id);

        if (movieRepository.existsByTitleIgnoreCaseAndIdNot(request.title(), id)) {
            throw new DuplicateResourceException("Ya existe una película con el título: " + request.title());
        }

        movieMapper.updateEntity(
                movie,
                request,
                getGenreOrThrow(request.genreId()),
                getContentRatingOrThrow(request.contentRatingId())
        );

        return movieMapper.toResponse(movie);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new ResourceNotFoundException("No existe la película con id: " + id);
        }
        movieRepository.deleteById(id);
    }

    // ---------- Métodos de apoyo ----------

    private MovieEntity getMovieOrThrow(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la película con id: " + id));
    }

    private GenreEntity getGenreOrThrow(Long id) {
        return genreRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un género activo con id: " + id));
    }

    private ContentRatingEntity getContentRatingOrThrow(Long id) {
        return contentRatingRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una clasificación activa con id: " + id));
    }
}