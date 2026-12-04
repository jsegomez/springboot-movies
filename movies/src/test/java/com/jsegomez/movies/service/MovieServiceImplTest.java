package com.jsegomez.movies.service;

import com.jsegomez.movies.dto.request.MovieRequest;
import com.jsegomez.movies.dto.response.ContentRatingResponse;
import com.jsegomez.movies.dto.response.GenreResponse;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceImplTest {

    @Mock private MovieRepository movieRepository;
    @Mock private GenreRepository genreRepository;
    @Mock private ContentRatingRepository contentRatingRepository;
    @Mock private MovieMapper movieMapper;

    @InjectMocks private MovieServiceImpl service;

    private MovieRequest request;
    private MovieEntity movie;
    private GenreEntity genre;
    private ContentRatingEntity rating;
    private MovieResponse response;

    @BeforeEach
    void setUp() {
        request = new MovieRequest("Inception", 148, 1L, 2L, LocalDate.of(2010, 7, 16), true);
        genre = new GenreEntity();
        rating = new ContentRatingEntity();
        movie = new MovieEntity();
        response = new MovieResponse(10L, "Inception", 148,
                new GenreResponse(1L, "Sci-Fi"),
                new ContentRatingResponse(2L, "PG-13", "Mayores de 13 años"),
                LocalDate.of(2010, 7, 16), true);
    }

    // ---------- findAll / findById ----------

    @Test
    @DisplayName("findAll mapea todas las películas del repositorio")
    void findAll_returnsMappedMovies() {
        when(movieRepository.findAll()).thenReturn(List.of(movie));
        when(movieMapper.toResponse(movie)).thenReturn(response);

        assertThat(service.findAll()).containsExactly(response);
    }

    @Test
    @DisplayName("findAll devuelve lista vacía si no hay películas")
    void findAll_empty() {
        when(movieRepository.findAll()).thenReturn(List.of());

        assertThat(service.findAll()).isEmpty();
    }

    @Test
    @DisplayName("findById devuelve la película mapeada")
    void findById_found() {
        when(movieRepository.findById(10L)).thenReturn(Optional.of(movie));
        when(movieMapper.toResponse(movie)).thenReturn(response);

        assertThat(service.findById(10L)).isEqualTo(response);
    }

    @Test
    @DisplayName("findById lanza ResourceNotFoundException si no existe")
    void findById_notFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ---------- create ----------

    @Test
    @DisplayName("create guarda y devuelve la película cuando los datos son válidos")
    void create_success() {
        when(movieRepository.existsByTitleIgnoreCase("Inception")).thenReturn(false);
        when(genreRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(genre));
        when(contentRatingRepository.findByIdAndActiveTrue(2L)).thenReturn(Optional.of(rating));
        when(movieMapper.toEntity(request, genre, rating)).thenReturn(movie);
        when(movieRepository.save(movie)).thenReturn(movie);
        when(movieMapper.toResponse(movie)).thenReturn(response);

        assertThat(service.create(request)).isEqualTo(response);
        verify(movieRepository).save(movie);
    }

    @Test
    @DisplayName("create lanza DuplicateResourceException si el título ya existe")
    void create_duplicateTitle() {
        when(movieRepository.existsByTitleIgnoreCase("Inception")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Inception");

        verify(movieRepository, never()).save(any());
        verifyNoInteractions(genreRepository, contentRatingRepository);
    }

    @Test
    @DisplayName("create lanza ResourceNotFoundException si el género no existe o está inactivo")
    void create_genreNotFound() {
        when(movieRepository.existsByTitleIgnoreCase("Inception")).thenReturn(false);
        when(genreRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("género");

        verify(movieRepository, never()).save(any());
    }

    @Test
    @DisplayName("create lanza ResourceNotFoundException si la clasificación no existe o está inactiva")
    void create_contentRatingNotFound() {
        when(movieRepository.existsByTitleIgnoreCase("Inception")).thenReturn(false);
        when(genreRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(genre));
        when(contentRatingRepository.findByIdAndActiveTrue(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("clasificación");

        verify(movieRepository, never()).save(any());
    }

    // ---------- update ----------

    @Test
    @DisplayName("update actualiza la entidad existente y devuelve la respuesta")
    void update_success() {
        when(movieRepository.findById(10L)).thenReturn(Optional.of(movie));
        when(movieRepository.existsByTitleIgnoreCaseAndIdNot("Inception", 10L)).thenReturn(false);
        when(genreRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(genre));
        when(contentRatingRepository.findByIdAndActiveTrue(2L)).thenReturn(Optional.of(rating));
        when(movieMapper.toResponse(movie)).thenReturn(response);

        assertThat(service.update(10L, request)).isEqualTo(response);
        verify(movieMapper).updateEntity(movie, request, genre, rating);
    }

    @Test
    @DisplayName("update lanza ResourceNotFoundException si la película no existe")
    void update_movieNotFound() {
        when(movieRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(10L, request))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(movieMapper, never()).updateEntity(any(), any(), any(), any());
    }

    @Test
    @DisplayName("update lanza DuplicateResourceException si otro registro tiene el mismo título")
    void update_duplicateTitle() {
        when(movieRepository.findById(10L)).thenReturn(Optional.of(movie));
        when(movieRepository.existsByTitleIgnoreCaseAndIdNot("Inception", 10L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(10L, request))
                .isInstanceOf(DuplicateResourceException.class);

        verify(movieMapper, never()).updateEntity(any(), any(), any(), any());
    }

    @Test
    @DisplayName("update lanza ResourceNotFoundException si el género es inválido")
    void update_genreNotFound() {
        when(movieRepository.findById(10L)).thenReturn(Optional.of(movie));
        when(movieRepository.existsByTitleIgnoreCaseAndIdNot("Inception", 10L)).thenReturn(false);
        when(genreRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(10L, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("género");
    }

    // ---------- delete ----------

    @Test
    @DisplayName("delete elimina la película si existe")
    void delete_success() {
        when(movieRepository.existsById(10L)).thenReturn(true);

        service.delete(10L);

        verify(movieRepository).deleteById(10L);
    }

    @Test
    @DisplayName("delete lanza ResourceNotFoundException si no existe")
    void delete_notFound() {
        when(movieRepository.existsById(10L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(10L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(movieRepository, never()).deleteById(any());
    }
}
