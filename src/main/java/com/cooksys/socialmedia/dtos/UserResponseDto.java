package com.cooksys.socialmedia.dtos;

import lombok.*;
import java.sql.Timestamp;

@NoArgsConstructor
@Data
public class UserResponseDto {

    private String username;

    private ProfileDto profile;

    private Timestamp joined;
}