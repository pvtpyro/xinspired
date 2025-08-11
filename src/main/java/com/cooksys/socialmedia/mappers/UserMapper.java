package com.cooksys.socialmedia.mappers;

import com.cooksys.socialmedia.dtos.CredentialsDto;
import com.cooksys.socialmedia.dtos.ProfileDto;
import com.cooksys.socialmedia.dtos.TweetResponseDto;
import com.cooksys.socialmedia.dtos.UserResponseDto;
import com.cooksys.socialmedia.entities.Tweet;
import com.cooksys.socialmedia.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = { ProfileMapper.class })
public interface UserMapper {

    List<UserResponseDto> entitiesToResponseDtos(List<User> users);

    @Mapping(source = "credentials.username", target = "username")
    UserResponseDto entityToResponseDto(User user);

    User credentialsDtoAndProfileDtoToEntity(CredentialsDto credentials, ProfileDto profile);

    List<TweetResponseDto> entitiesToTweetResponseDtos(List<Tweet> tweets);
}
