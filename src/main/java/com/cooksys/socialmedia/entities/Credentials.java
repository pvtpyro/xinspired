package com.cooksys.socialmedia.entities;

import jakarta.persistence.*;
import lombok.*;

@Embeddable
@NoArgsConstructor
@Data
public class Credentials {

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;
}
