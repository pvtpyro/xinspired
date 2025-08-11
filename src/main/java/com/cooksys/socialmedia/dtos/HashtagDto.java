package com.cooksys.socialmedia.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;

/**
 * A hashtag associated with tweets that contain its label. 
 * The label property must be unique, but is case-insensitive. 
 * The firstUsed timestamp should be assigned on creation, and must never be updated. 
 * The lastUsed timestamp should be updated every time a new tweet is tagged with the hashtag.
 */

@NoArgsConstructor
@Data
public class HashtagDto {

    private String label;
    private Timestamp firstUsed;
    private Timestamp lastUsed;

}
