package com.jsegomez.movies.mapper;

import com.jsegomez.movies.dto.response.ContentRatingResponse;
import com.jsegomez.movies.entity.ContentRatingEntity;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface ContentRatingMapper {

    ContentRatingResponse toResponse(ContentRatingEntity entity);
}