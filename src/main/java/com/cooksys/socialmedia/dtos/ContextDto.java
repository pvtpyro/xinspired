package com.cooksys.socialmedia.dtos;

import lombok.*;

import java.util.*;

@NoArgsConstructor
@Data
public class ContextDto {

    private TweetResponseDto target;

    private List<TweetResponseDto> before;

    private List<TweetResponseDto> after;
}