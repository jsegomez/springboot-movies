package com.jsegomez.movies.dto.response;

import java.time.LocalDate;

public record MovieResponse(
        Long id,
        String title,
        Integer duration,
        GenreResponse genre,
        ContentRatingResponse contentRating,
        LocalDate releaseDate,
        boolean available
) {}