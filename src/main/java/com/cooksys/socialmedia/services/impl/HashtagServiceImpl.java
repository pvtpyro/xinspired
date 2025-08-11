package com.cooksys.socialmedia.services.impl;

import com.cooksys.socialmedia.dtos.*;
import com.cooksys.socialmedia.entities.*;
import com.cooksys.socialmedia.exceptions.*;
import com.cooksys.socialmedia.mappers.*;
import com.cooksys.socialmedia.repositories.*;
import com.cooksys.socialmedia.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.*;

import java.util.*;
import java.util.stream.*;

@Service
@RequiredArgsConstructor
public class HashtagServiceImpl implements HashtagService {

    private final HashtagRepository hashtagRepository;
    private final HashtagMapper hashtagMapper;
    private final TweetMapper tweetMapper;


    @Override
    public List<HashtagDto> getAllHashtags() {
        return hashtagMapper.entitiesToDtos(hashtagRepository.findAll());
    }

    @Override
    public List<TweetResponseDto> getTweetsByHashtagLabel(String label) {
        Hashtag hashtag = hashtagRepository.findByLabelIgnoreCase(label)
                .orElseThrow(() -> new NotFoundException("Hashtag with label '" + label + "' does not exist."));

        return hashtag.getTweets().stream()
                .filter(tweet -> !tweet.isDeleted())
                .sorted((a, b) -> b.getPosted().compareTo(a.getPosted()))
                .map(tweetMapper::entityToResponseDto)
                .collect(Collectors.toList());
    }
}
