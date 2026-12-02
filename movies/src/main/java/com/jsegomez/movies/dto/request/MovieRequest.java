package com.jsegomez.movies.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record MovieRequest(

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 100, message = "El título no debe exceder 100 caracteres")
        String title,

        @NotNull(message = "La duración es obligatoria")
        @Positive(message = "La duración debe ser mayor a 0")
        Integer duration,

        @NotNull(message = "El género es obligatorio")
        Long genreId,

        @NotNull(message = "La clasificación es obligatoria")
        Long contentRatingId,

        LocalDate releaseDate,

        @NotNull(message = "La disponibilidad es obligatoria")
        Boolean available
) {}