package com.cooksys.socialmedia.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A user's profile information. Only the email property is required.
 */

@NoArgsConstructor
@Data
public class ProfileDto {

    private String firstName;
    private String lastName;
    private String email;
    private String phone;

}
