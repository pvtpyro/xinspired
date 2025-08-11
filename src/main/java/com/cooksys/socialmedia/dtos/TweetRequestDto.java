package com.cooksys.socialmedia.dtos;

import lombok.*;

@NoArgsConstructor
@Data
public class TweetRequestDto {

    private String content;

    private CredentialsDto credentials;
}
