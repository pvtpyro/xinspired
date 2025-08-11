package com.cooksys.socialmedia.mappers;

import com.cooksys.socialmedia.dtos.*;
import com.cooksys.socialmedia.entities.*;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = { UserMapper.class })
public interface TweetMapper {

    TweetResponseDto entityToResponseDto(Tweet tweet);

    Tweet requestDtoToEntity(TweetRequestDto dto);
}
