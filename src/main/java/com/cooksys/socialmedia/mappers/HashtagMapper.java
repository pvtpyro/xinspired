package com.cooksys.socialmedia.mappers;

import com.cooksys.socialmedia.dtos.*;
import com.cooksys.socialmedia.entities.*;
import org.mapstruct.*;

import java.util.*;

@Mapper(componentModel = "spring")
public interface HashtagMapper {

    HashtagDto entityToDto(Hashtag hashtag);

    Hashtag DtoToEntity(HashtagDto hashtagDto);

    List<HashtagDto> entitiesToDtos(List<Hashtag> hashtags);
}

