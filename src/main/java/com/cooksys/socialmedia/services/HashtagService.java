package com.cooksys.socialmedia.services;

import com.cooksys.socialmedia.dtos.*;
import java.util.*;

public interface HashtagService {
    List<HashtagDto> getAllHashtags();
    List<TweetResponseDto> getTweetsByHashtagLabel(String label);
}

