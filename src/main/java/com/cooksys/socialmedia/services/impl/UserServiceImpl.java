package com.cooksys.socialmedia.services.impl;

import com.cooksys.socialmedia.NullAwareBeanUtils;
import com.cooksys.socialmedia.dtos.*;
import com.cooksys.socialmedia.entities.Tweet;
import com.cooksys.socialmedia.entities.User;
import com.cooksys.socialmedia.exceptions.BadRequestException;
import com.cooksys.socialmedia.exceptions.NotAuthorizedException;
import com.cooksys.socialmedia.exceptions.NotFoundException;
import com.cooksys.socialmedia.mappers.ProfileMapper;
import com.cooksys.socialmedia.mappers.TweetMapper;
import com.cooksys.socialmedia.mappers.UserMapper;
import com.cooksys.socialmedia.repositories.UserRepository;
import com.cooksys.socialmedia.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final ProfileMapper profileMapper;
    private final TweetMapper tweetMapper;

    private User getUserByUsername (String username) {
        return userRepository.findByCredentialsUsernameAndDeletedFalse(username).orElseThrow(() -> new NotFoundException("User not found or is deleted"));
    }

    private void didSendCreds(CredentialsDto credentialsDto) {
        if (credentialsDto == null || credentialsDto.getUsername() == null || credentialsDto.getPassword() == null) {
            throw new BadRequestException("Credentials are required");
        }
    }

    private void validatePassword(User user, CredentialsDto credentialsDto) {
        if (!user.getCredentials().getPassword().equals(credentialsDto.getPassword())) {
            throw new NotAuthorizedException("Invalid credentials");
        }
    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        return userMapper.entitiesToResponseDtos(userRepository.findAllByDeletedFalse());
    }

    /**
     * Creates a new user. If any required fields are missing or the username provided is already taken,
     * an error should be sent in lieu of a response.
     * If the given credentials match a previously-deleted user, re-activate the deleted user instead of creating a new one.
     */
    @Override
    public UserResponseDto createUser(CredentialsDto credentialsDto, ProfileDto profileDto) {
        didSendCreds(credentialsDto);
        if(profileDto == null) throw new BadRequestException("Profile is required");
        if (credentialsDto.getUsername() == null || credentialsDto.getPassword() == null || profileDto.getEmail() == null) {
            throw new BadRequestException("Required fields are missing");
        }

        Optional<User> optionalExistingUser = userRepository.findByCredentialsUsername(credentialsDto.getUsername());
        if (optionalExistingUser.isPresent()) {
            User existingUser = optionalExistingUser.get();
            if (existingUser.isDeleted()) {
                existingUser.setDeleted(false);
                userRepository.saveAndFlush(existingUser);
                return userMapper.entityToResponseDto(existingUser);
            }
            throw new BadRequestException("Username already exists");
        }

        User user = userMapper.credentialsDtoAndProfileDtoToEntity(credentialsDto, profileDto);
        System.out.println(user);

        userRepository.saveAndFlush(user);
        return userMapper.entityToResponseDto(user);

    }

    // Retrieves a user with the given username. If no such user exists or is deleted, an error should be sent in lieu of a response.
    @Override
    public UserResponseDto getUser(String username) {
        return userMapper.entityToResponseDto(getUserByUsername(username));
    }

    /**
     * Updates the profile of a user with the given username.
     * If no such user exists, the user is deleted, or the provided credentials do not match the user, an error should be sent in lieu of a response.
     * In the case of a successful update, the returned user should contain the updated data.
     */
    @Override
    public UserResponseDto updateUser(String username, CredentialsDto credentialsDto, ProfileDto profileDto) {
        if (username == null) throw new BadRequestException("username is required");

        Optional<User> optUser = userRepository.findByCredentialsUsername(username);
        if(optUser.isPresent()) {
            User user = optUser.get();
            if (user.isDeleted()) throw new BadRequestException("User is deleted");
            didSendCreds(credentialsDto);
            if (!user.getCredentials().getUsername().equals(credentialsDto.getUsername())) {
                throw new BadRequestException("Provided credentials do not match the user");
            }
            validatePassword(user,credentialsDto);
            if (profileDto == null) throw new BadRequestException("Profile is required");

            NullAwareBeanUtils.copyNonNullProperties(profileDto, user.getProfile());

            userRepository.saveAndFlush(user);
            return userMapper.entityToResponseDto(user);

        }

        throw new BadRequestException("User not found");
    }

    @Override
    public UserResponseDto deleteUser(String username, CredentialsDto credentialsDto) {
        // We're assuming the user sending the request has authorization to delete any user I suppose?
        Optional<User> optUser = userRepository.findByCredentialsUsername(credentialsDto.getUsername());
        optUser.ifPresent(user -> validatePassword(user, credentialsDto));

        Optional<User> optionalUserToDelete = userRepository.findByCredentialsUsername(username);
        if(optionalUserToDelete.isPresent()) {
            User userToDelete = optionalUserToDelete.get();
            if (userToDelete.isDeleted()) {
                throw new BadRequestException("User not found or already deleted");
            }
            userToDelete.setDeleted(true);
            userRepository.saveAndFlush(userToDelete);
            return userMapper.entityToResponseDto(userToDelete);
        }

        throw new NotFoundException("User not found");

    }

    @Override
    public void followUser(String username, CredentialsDto credentialsDto) {
        //todo this is suddenly failing when running for a second time
        didSendCreds(credentialsDto);
        if (username == null) throw new BadRequestException("a username is required");

        User user = getUserByUsername(credentialsDto.getUsername());
        validatePassword(user, credentialsDto);
        User userToFollow = getUserByUsername(username);

        if(user.getFollowing().contains(userToFollow)) throw new BadRequestException("You are already following this user");
        user.getFollowing().add(userToFollow);
        userRepository.saveAndFlush(user);

    }

    @Override
    public void unfollowUser(String username, CredentialsDto credentialsDto) {
        didSendCreds(credentialsDto);
        if (username == null) throw new BadRequestException("a username is required");

        User user = getUserByUsername(credentialsDto.getUsername());
        validatePassword(user, credentialsDto);
        User userToUnfollow = getUserByUsername(username);

        if(!user.getFollowing().contains(userToUnfollow)) {
            throw new BadRequestException("You aren't following" + username);
        }

        user.getFollowing().remove(userToUnfollow);
        userRepository.saveAndFlush(user);
    }

    /**
     * Retrieves all (non-deleted) tweets authored by the user with the given username,
     * as well as all (non-deleted) tweets authored by users the given user is following.
     * This includes simple tweets, reposts, and replies.
     * The tweets should appear in reverse-chronological order.
     * If no active user with that username exists (deleted or never created), an error should be sent in lieu of a response.
     */
    @Override
    public List<TweetResponseDto> getUserFeed(String username) {
        if (username == null) throw new BadRequestException("a username is required");
        User user = getUserByUsername(username);
        Stream<TweetResponseDto> tweets = userMapper.entitiesToTweetResponseDtos(user.getTweets()).stream();

        Stream<TweetResponseDto> followingTweets = user.getFollowing().stream()
                .flatMap(followingUser -> userMapper.entitiesToTweetResponseDtos(followingUser.getTweets()).stream());

        return Stream.concat(tweets, followingTweets)
                .filter(tweet -> !tweet.isDeleted())
                .sorted((t1, t2) -> t2.getPosted().compareTo(t1.getPosted()))
                .toList();
    }

    /**
     * Retrieves all (non-deleted) tweets authored by the user with the given username.
     * This includes simple tweets, reposts, and replies.
     * The tweets should appear in reverse-chronological order.
     * If no active user with that username exists (deleted or never created), an error should be sent in lieu of a response.
     */
    @Override
    public List<TweetResponseDto> getAllTweetsByUser(String username) {
        if (username == null) throw new BadRequestException("A username is required");

        List<TweetResponseDto> tweets = getUserByUsername(username).getTweets().stream()
                .filter(tweet -> !tweet.isDeleted())
                .sorted(Comparator.comparing(Tweet::getPosted).reversed())
                .map(tweetMapper::entityToResponseDto)
                .collect(Collectors.toList());

        tweets.sort((t1, t2) -> t2.getPosted().compareTo(t1.getPosted())); // Sort in reverse-chronological order

        return tweets;
    }

    /**
     * Retrieves all (non-deleted) tweets in which the user with the given username is mentioned.
     * The tweets should appear in reverse-chronological order.
     * If no active user with that username exists, an error should be sent in lieu of a response.
     * A user is considered "mentioned" by a tweet if the tweet has content and the user's username appears in that content following a @.
     */
    @Override
    public List<TweetResponseDto> getMentionedTweets(String username) {
        if (username == null) throw new BadRequestException("A username is required");
        User user = getUserByUsername(username);
        return user.getMentionedInTweets().stream()
                .filter(tweet -> !tweet.isDeleted())
                .map(tweetMapper::entityToResponseDto)
                .sorted(Comparator.comparing(TweetResponseDto::getPosted).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Retrieves the followers of the user with the given username.
     * Only active users should be included in the response.
     * If no active user with the given username exists, an error should be sent in lieu of a response.
     */
    @Override
    public List<UserResponseDto> getFollowers(String username) {
        if (username == null) throw new BadRequestException("A username is required");

        User user = getUserByUsername(username);
        return user.getFollowers().stream()
                .filter(follower -> !follower.isDeleted())
                .map(userMapper::entityToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves the users followed by the user with the given username.
     * Only active users should be included in the response.
     * If no active user with the given username exists, an error should be sent in lieu of a response.
     */
    @Override
    public List<UserResponseDto> getFollowing(String username) {
        if (username == null) throw new BadRequestException("A username is required");

        User user = getUserByUsername(username);
        return user.getFollowing().stream()
                .filter(followingUser -> !followingUser.isDeleted())
                .map(userMapper::entityToResponseDto)
                .collect(Collectors.toList());
    }

}
