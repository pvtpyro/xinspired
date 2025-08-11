package com.cooksys.socialmedia.entities;

import jakarta.persistence.*;
import lombok.*;

import java.sql.*;
import java.util.*;


@Entity
@NoArgsConstructor
@Data
public class Hashtag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String label;

    @Column(nullable = false, updatable = false)
    private Timestamp firstUsed;

    @Column(nullable = false)
    private Timestamp lastUsed;

    @ManyToMany(mappedBy = "hashtags")
    private Set<Tweet> tweets = new HashSet<>();
}
