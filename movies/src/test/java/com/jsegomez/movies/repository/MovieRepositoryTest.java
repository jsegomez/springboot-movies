package com.jsegomez.movies.repository;

import com.jsegomez.movies.entity.ContentRatingEntity;
import com.jsegomez.movies.entity.GenreEntity;
import com.jsegomez.movies.entity.MovieEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class MovieRepositoryTest {

    @Autowired private MovieRepository movieRepository;
    @Autowired private GenreRepository genreRepository;
    @Autowired private ContentRatingRepository contentRatingRepository;

    private GenreEntity genre;
    private ContentRatingEntity rating;

    @BeforeEach
    void setUp() {
        genre = new GenreEntity();
        genre.setName("Sci-Fi");
        genre = genreRepository.save(genre);

        rating = new ContentRatingEntity();
        rating.setCode("PG-13");
        rating = contentRatingRepository.save(rating);
    }

    private MovieEntity newMovie(String title) {
        MovieEntity movie = new MovieEntity();
        movie.setTitle(title);
        movie.setDuration(120);
        movie.setGenre(genre);
        movie.setContentRating(rating);
        movie.setReleaseDate(LocalDate.of(2010, 7, 16));
        movie.setAvailable(true);
        return movie;
    }

    @Test
    @DisplayName("existsByTitleIgnoreCase ignora mayúsculas y minúsculas")
    void existsByTitleIgnoreCase() {
        movieRepository.save(newMovie("Inception"));

        assertThat(movieRepository.existsByTitleIgnoreCase("INCEPTION")).isTrue();
        assertThat(movieRepository.existsByTitleIgnoreCase("inception")).isTrue();
        assertThat(movieRepository.existsByTitleIgnoreCase("Interstellar")).isFalse();
    }

    @Test
    @DisplayName("existsByTitleIgnoreCaseAndIdNot excluye la propia película")
    void existsByTitleIgnoreCaseAndIdNot() {
        MovieEntity saved = movieRepository.save(newMovie("Inception"));

        assertThat(movieRepository.existsByTitleIgnoreCaseAndIdNot("inception", saved.getId())).isFalse();
        assertThat(movieRepository.existsByTitleIgnoreCaseAndIdNot("inception", saved.getId() + 1)).isTrue();
    }

    @Test
    @DisplayName("findById y findAll cargan género y clasificación (EntityGraph)")
    void entityGraphLoadsRelations() {
        MovieEntity saved = movieRepository.save(newMovie("Inception"));
        movieRepository.flush();

        assertThat(movieRepository.findById(saved.getId())).hasValueSatisfying(m -> {
            assertThat(m.getGenre().getName()).isEqualTo("Sci-Fi");
            assertThat(m.getContentRating().getCode()).isEqualTo("PG-13");
        });
        assertThat(movieRepository.findAll()).hasSize(1);
    }

    @Test
    @DisplayName("Dos películas con el mismo título violan la restricción unique")
    void uniqueTitle() {
        movieRepository.saveAndFlush(newMovie("Inception"));

        assertThatThrownBy(() -> movieRepository.saveAndFlush(newMovie("Inception")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("GenreRepository.findByIdAndActiveTrue ignora géneros inactivos")
    void genreActiveOnly() {
        GenreEntity inactive = new GenreEntity();
        inactive.setName("Inactivo");
        inactive.setActive(false);
        inactive = genreRepository.save(inactive);

        assertThat(genreRepository.findByIdAndActiveTrue(genre.getId())).isPresent();
        assertThat(genreRepository.findByIdAndActiveTrue(inactive.getId())).isEmpty();
    }

    @Test
    @DisplayName("ContentRatingRepository.findByIdAndActiveTrue ignora clasificaciones inactivas")
    void ratingActiveOnly() {
        ContentRatingEntity inactive = new ContentRatingEntity();
        inactive.setCode("X");
        inactive.setActive(false);
        inactive = contentRatingRepository.save(inactive);

        assertThat(contentRatingRepository.findByIdAndActiveTrue(rating.getId())).isPresent();
        assertThat(contentRatingRepository.findByIdAndActiveTrue(inactive.getId())).isEmpty();
    }
}
