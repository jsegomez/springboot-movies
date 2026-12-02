package com.jsegomez.movies.mapper;

import com.jsegomez.movies.dto.response.GenreResponse;
import com.jsegomez.movies.entity.GenreEntity;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface GenreMapper {

    GenreResponse toResponse(GenreEntity entity);
}