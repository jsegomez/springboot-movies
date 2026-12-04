package com.jsegomez.movies.mapper;

import com.jsegomez.movies.dto.request.MovieRequest;
import com.jsegomez.movies.dto.response.MovieResponse;
import com.jsegomez.movies.entity.ContentRatingEntity;
import com.jsegomez.movies.entity.GenreEntity;
import com.jsegomez.movies.entity.MovieEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class MovieMapperTest {

    private MovieMapper mapper;
    private GenreEntity genre;
    private ContentRatingEntity rating;

    @BeforeEach
    void setUp() {
        mapper = new MovieMapperImpl(new GenreMapperImpl(), new ContentRatingMapperImpl());

        genre = new GenreEntity();
        genre.setId(1L);
        genre.setName("Sci-Fi");

        rating = new ContentRatingEntity();
        rating.setId(2L);
        rating.setCode("PG-13");
        rating.setDescription("Mayores de 13 años");
    }

    @Test
    @DisplayName("toResponse mapea la película con su género y clasificación anidados")
    void toResponse() {
        MovieEntity entity = new MovieEntity();
        entity.setId(10L);
        entity.setTitle("Inception");
        entity.setDuration(148);
        entity.setGenre(genre);
        entity.setContentRating(rating);
        entity.setReleaseDate(LocalDate.of(2010, 7, 16));
        entity.setAvailable(true);

        MovieResponse response = mapper.toResponse(entity);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.title()).isEqualTo("Inception");
        assertThat(response.duration()).isEqualTo(148);
        assertThat(response.genre().id()).isEqualTo(1L);
        assertThat(response.genre().name()).isEqualTo("Sci-Fi");
        assertThat(response.contentRating().code()).isEqualTo("PG-13");
        assertThat(response.contentRating().description()).isEqualTo("Mayores de 13 años");
        assertThat(response.releaseDate()).isEqualTo(LocalDate.of(2010, 7, 16));
        assertThat(response.available()).isTrue();
    }

    @Test
    @DisplayName("toEntity usa las entidades recibidas y deja el id sin asignar")
    void toEntity() {
        MovieRequest request = new MovieRequest("Inception", 148, 1L, 2L, LocalDate.of(2010, 7, 16), true);

        MovieEntity entity = mapper.toEntity(request, genre, rating);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getTitle()).isEqualTo("Inception");
        assertThat(entity.getDuration()).isEqualTo(148);
        assertThat(entity.getGenre()).isSameAs(genre);
        assertThat(entity.getContentRating()).isSameAs(rating);
        assertThat(entity.getReleaseDate()).isEqualTo(LocalDate.of(2010, 7, 16));
        assertThat(entity.isAvailable()).isTrue();
    }

    @Test
    @DisplayName("updateEntity sobrescribe los campos pero conserva el id")
    void updateEntity() {
        MovieEntity entity = new MovieEntity();
        entity.setId(10L);
        entity.setTitle("Viejo");
        entity.setDuration(90);
        entity.setAvailable(false);

        MovieRequest request = new MovieRequest("Nuevo", 120, 1L, 2L, null, true);

        mapper.updateEntity(entity, request, genre, rating);

        assertThat(entity.getId()).isEqualTo(10L);
        assertThat(entity.getTitle()).isEqualTo("Nuevo");
        assertThat(entity.getDuration()).isEqualTo(120);
        assertThat(entity.getGenre()).isSameAs(genre);
        assertThat(entity.getContentRating()).isSameAs(rating);
        assertThat(entity.getReleaseDate()).isNull();
        assertThat(entity.isAvailable()).isTrue();
    }
}
