package com.jsegomez.movies.controller;

import com.jsegomez.movies.dto.response.ContentRatingResponse;
import com.jsegomez.movies.dto.response.GenreResponse;
import com.jsegomez.movies.dto.response.MovieResponse;
import com.jsegomez.movies.exception.DuplicateResourceException;
import com.jsegomez.movies.exception.GlobalExceptionHandler;
import com.jsegomez.movies.exception.ResourceNotFoundException;
import com.jsegomez.movies.service.MovieService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieController.class)
@Import(GlobalExceptionHandler.class)
class MovieControllerTest {

    private static final String URL = "/api/v1/movies";

    private static final String VALID_BODY = """
            {
              "title": "Inception",
              "duration": 148,
              "genreId": 1,
              "contentRatingId": 2,
              "releaseDate": "2010-07-16",
              "available": true
            }
            """;

    @Autowired private MockMvc mockMvc;
    @MockitoBean private MovieService movieService;

    private MovieResponse sample() {
        return new MovieResponse(10L, "Inception", 148,
                new GenreResponse(1L, "Sci-Fi"),
                new ContentRatingResponse(2L, "PG-13", "Mayores de 13 años"),
                LocalDate.of(2010, 7, 16), true);
    }

    // ---------- GET ----------

    @Test
    @DisplayName("GET /movies devuelve 200 con la lista")
    void findAll() throws Exception {
        when(movieService.findAll()).thenReturn(List.of(sample()));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[0].genre.name").value("Sci-Fi"))
                .andExpect(jsonPath("$[0].contentRating.code").value("PG-13"));
    }

    @Test
    @DisplayName("GET /movies/{id} devuelve 200 con la película")
    void findById() throws Exception {
        when(movieService.findById(10L)).thenReturn(sample());

        mockMvc.perform(get(URL + "/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.releaseDate").value("2010-07-16"))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    @DisplayName("GET /movies/{id} devuelve 404 como ProblemDetail si no existe")
    void findById_notFound() throws Exception {
        when(movieService.findById(99L)).thenThrow(new ResourceNotFoundException("No existe la película con id: 99"));

        mockMvc.perform(get(URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso no encontrado"))
                .andExpect(jsonPath("$.detail").value("No existe la película con id: 99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /movies/{id} con id no numérico devuelve 400")
    void findById_invalidId() throws Exception {
        mockMvc.perform(get(URL + "/abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(movieService);
    }

    // ---------- POST ----------

    @Test
    @DisplayName("POST /movies devuelve 201 con cabecera Location")
    void create() throws Exception {
        when(movieService.create(any())).thenReturn(sample());

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/movies/10"))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Inception"));
    }

    @Test
    @DisplayName("POST /movies con body vacío devuelve 400 con el detalle de cada campo")
    void create_invalidBody() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Datos inválidos"))
                .andExpect(jsonPath("$.errors.title").value("El título es obligatorio"))
                .andExpect(jsonPath("$.errors.duration").value("La duración es obligatoria"))
                .andExpect(jsonPath("$.errors.genreId").value("El género es obligatorio"))
                .andExpect(jsonPath("$.errors.contentRatingId").value("La clasificación es obligatoria"))
                .andExpect(jsonPath("$.errors.available").value("La disponibilidad es obligatoria"));

        verifyNoInteractions(movieService);
    }

    @Test
    @DisplayName("POST /movies rechaza duración no positiva")
    void create_nonPositiveDuration() throws Exception {
        String body = VALID_BODY.replace("\"duration\": 148", "\"duration\": 0");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.duration").value("La duración debe ser mayor a 0"));
    }

    @Test
    @DisplayName("POST /movies rechaza título de más de 100 caracteres")
    void create_titleTooLong() throws Exception {
        String body = VALID_BODY.replace("Inception", "x".repeat(101));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").value("El título no debe exceder 100 caracteres"));
    }

    @Test
    @DisplayName("POST /movies con JSON malformado devuelve 400")
    void create_malformedJson() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{ no es json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /movies devuelve 409 si el título está duplicado")
    void create_duplicate() throws Exception {
        when(movieService.create(any()))
                .thenThrow(new DuplicateResourceException("Ya existe una película con el título: Inception"));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Recurso duplicado"));
    }

    @Test
    @DisplayName("Un error inesperado devuelve 500 sin filtrar detalles internos")
    void unexpectedError() throws Exception {
        when(movieService.findAll()).thenThrow(new IllegalStateException("secreto interno"));

        mockMvc.perform(get(URL))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Error interno"))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("secreto interno"))));
    }

    // ---------- PUT ----------

    @Test
    @DisplayName("PUT /movies/{id} devuelve 200 con la película actualizada")
    void update() throws Exception {
        when(movieService.update(eq(10L), any())).thenReturn(sample());

        mockMvc.perform(put(URL + "/10").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @DisplayName("PUT /movies/{id} devuelve 404 si no existe")
    void update_notFound() throws Exception {
        when(movieService.update(eq(99L), any())).thenThrow(new ResourceNotFoundException("No existe"));

        mockMvc.perform(put(URL + "/99").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /movies/{id} valida el body")
    void update_invalidBody() throws Exception {
        mockMvc.perform(put(URL + "/10").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(movieService);
    }

    // ---------- DELETE ----------

    @Test
    @DisplayName("DELETE /movies/{id} devuelve 204")
    void deleteMovie() throws Exception {
        mockMvc.perform(delete(URL + "/10"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(movieService).delete(10L);
    }

    @Test
    @DisplayName("DELETE /movies/{id} devuelve 404 si no existe")
    void deleteMovie_notFound() throws Exception {
        doThrow(new ResourceNotFoundException("No existe")).when(movieService).delete(99L);

        mockMvc.perform(delete(URL + "/99"))
                .andExpect(status().isNotFound());
    }
}
