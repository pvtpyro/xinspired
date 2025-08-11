package com.cooksys.socialmedia.mappers;


import com.cooksys.socialmedia.dtos.*;
import com.cooksys.socialmedia.entities.*;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    ProfileDto entityToDto(Profile profile);

    Profile DtoToEntity(ProfileDto profileDto);
}
