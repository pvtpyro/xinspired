package com.cooksys.socialmedia.services;

import com.cooksys.socialmedia.dtos.*;
import java.util.*;

public interface TweetService {
    List<TweetResponseDto> getAllTweets();

    TweetResponseDto createTweet(TweetRequestDto tweetRequest);

    TweetResponseDto getTweetById(Long id);

    TweetResponseDto deleteTweet(Long id, CredentialsDto credentials);

    void likeTweet(Long id, CredentialsDto credentials);

    TweetResponseDto replyToTweet(Long id, TweetRequestDto tweetRequest);

    TweetResponseDto repostTweet(Long id, CredentialsDto credentials);

    List<HashtagDto> getTags(Long id);

    List<UserResponseDto> getLikes(Long id);

    ContextDto getContext(Long id);

    List<TweetResponseDto> getReplies(Long id);

    List<TweetResponseDto> getReposts(Long id);

    List<UserResponseDto> getMentions(Long id);
}