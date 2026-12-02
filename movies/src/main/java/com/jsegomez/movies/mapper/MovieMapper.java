package com.jsegomez.movies.mapper;

import com.jsegomez.movies.dto.request.MovieRequest;
import com.jsegomez.movies.dto.response.MovieResponse;
import com.jsegomez.movies.entity.ContentRatingEntity;
import com.jsegomez.movies.entity.GenreEntity;
import com.jsegomez.movies.entity.MovieEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MapStructConfig.class, uses = {GenreMapper.class, ContentRatingMapper.class})
public interface MovieMapper {

    MovieResponse toResponse(MovieEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "genre", source = "genre")
    @Mapping(target = "contentRating", source = "contentRating")
    MovieEntity toEntity(MovieRequest request, GenreEntity genre, ContentRatingEntity contentRating);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "genre", source = "genre")
    @Mapping(target = "contentRating", source = "contentRating")
    void updateEntity(
            @MappingTarget MovieEntity entity,
            MovieRequest request,
            GenreEntity genre,
            ContentRatingEntity contentRating
    );
}