package com.cooksys.socialmedia.exceptions;

import lombok.*;

@AllArgsConstructor
@Getter
@Setter
public class NotAuthorizedException extends RuntimeException{
    private String message;
}
