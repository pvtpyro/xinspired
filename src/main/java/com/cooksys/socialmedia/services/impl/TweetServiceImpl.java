package com.cooksys.socialmedia.services.impl;

import com.cooksys.socialmedia.dtos.*;
import com.cooksys.socialmedia.entities.*;
import com.cooksys.socialmedia.exceptions.*;
import com.cooksys.socialmedia.mappers.*;
import com.cooksys.socialmedia.repositories.*;
import com.cooksys.socialmedia.services.*;
import lombok.*;
import org.springframework.stereotype.*;
import java.sql.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

@Service
@RequiredArgsConstructor
public class TweetServiceImpl implements TweetService {

    private final TweetRepository tweetRepository;
    private final UserRepository userRepository;
    private final HashtagRepository hashtagRepository;
    private final TweetMapper tweetMapper;
    private final UserMapper userMapper;
    private final HashtagMapper hashtagMapper;

    @Override
    public List<TweetResponseDto> getAllTweets() {
        return tweetRepository.findAllByDeletedFalseOrderByPostedDesc()
                .stream()
                .map(this::enrichNestedTweet)
                .collect(Collectors.toList());
    }

    @Override
    public TweetResponseDto createTweet(TweetRequestDto tweetRequest) {
        if (tweetRequest == null || tweetRequest.getCredentials() == null) {
            throw new BadRequestException("Missing credentials.");
        }

        if (tweetRequest.getContent() == null || tweetRequest.getContent().trim().isEmpty()) {
            throw new BadRequestException("Content cannot be empty.");
        }

        User author = findUserByCredentials(tweetRequest.getCredentials());

        Tweet tweet = tweetMapper.requestDtoToEntity(tweetRequest);
        tweet.setAuthor(author);
        tweet.setContent(tweetRequest.getContent().trim());

        processTagsAndMentions(tweet);

        Tweet saved = tweetRepository.saveAndFlush(tweet);
        return enrichNestedTweet(saved);
    }

    @Override
    public TweetResponseDto getTweetById(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if (tweet == null) throw new NotFoundException("Tweet not found");
        return enrichNestedTweet(tweet);
    }

    @Override
    public TweetResponseDto deleteTweet(Long id, CredentialsDto credentials) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if (tweet == null) throw new NotFoundException("Tweet not found");

        if (!isAuthorized(tweet.getAuthor(), credentials)) {
            throw new NotAuthorizedException("Unauthorized to delete this tweet");
        }

        tweet.setDeleted(true);
        Tweet saved = tweetRepository.saveAndFlush(tweet);
        return enrichNestedTweet(saved);
    }

    @Override
    public void likeTweet(Long id, CredentialsDto credentials) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if (tweet == null) throw new NotFoundException("Tweet not found");

        User user = findUserByCredentials(credentials);
        tweet.getLikes().add(user);
        tweetRepository.saveAndFlush(tweet);
    }

    @Override
    public TweetResponseDto replyToTweet(Long id, TweetRequestDto tweetRequest) {
        Tweet parent = tweetRepository.findByIdAndDeletedFalse(id);
        if (parent == null) throw new NotFoundException("Parent tweet not found");

        User author = findUserByCredentials(tweetRequest.getCredentials());

        Tweet reply = tweetMapper.requestDtoToEntity(tweetRequest);
        reply.setAuthor(author);
        reply.setInReplyTo(parent);

        processTagsAndMentions(reply);

        Tweet saved = tweetRepository.saveAndFlush(reply);
        return enrichNestedTweet(saved);
    }

    @Override
    public TweetResponseDto repostTweet(Long id, CredentialsDto credentials) {
        Tweet original = tweetRepository.findByIdAndDeletedFalse(id);
        if (original == null) throw new NotFoundException("Original tweet not found");

        User user = findUserByCredentials(credentials);

        Tweet repost = new Tweet();
        repost.setAuthor(user);
        repost.setRepostOf(original);

        Tweet saved = tweetRepository.saveAndFlush(repost);
        return enrichNestedTweet(saved);
    }

    @Override
    public List<HashtagDto> getTags(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if (tweet == null) throw new NotFoundException("Tweet not found");
        return tweet.getHashtags()
                .stream()
                .map(hashtagMapper::entityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserResponseDto> getLikes(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if (tweet == null) throw new NotFoundException("Tweet not found");
        return tweet.getLikes()
                .stream()
                .filter(user -> !user.isDeleted())
                .map(userMapper::entityToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public ContextDto getContext(Long id) {
        Tweet target = tweetRepository.findByIdAndDeletedFalse(id);
        if (target == null) throw new NotFoundException("Tweet not found");

        List<TweetResponseDto> before = new ArrayList<>();
        Tweet current = target.getInReplyTo();
        while (current != null) {
            if (!current.isDeleted()) {
                before.add(0, enrichNestedTweet(current));
            }
            current = current.getInReplyTo();
        }

        List<TweetResponseDto> after = new ArrayList<>();
        collectDescendantReplies(target, after);

        ContextDto context = new ContextDto();
        context.setTarget(enrichNestedTweet(target));
        context.setBefore(before);
        context.setAfter(after);

        return context;
    }

    private void collectDescendantReplies(Tweet parent, List<TweetResponseDto> collected) {
        List<Tweet> replies = tweetRepository.findByInReplyToAndDeletedFalseOrderByPostedDesc(parent);
        for (Tweet reply : replies) {
            collected.add(enrichNestedTweet(reply));
            collectDescendantReplies(reply, collected);
        }
    }

    @Override
    public List<TweetResponseDto> getReplies(Long id) {
        Tweet parent = tweetRepository.findByIdAndDeletedFalse(id);
        if (parent == null) throw new NotFoundException("Tweet not found");
        return tweetRepository.findByInReplyToAndDeletedFalseOrderByPostedDesc(parent)
                .stream()
                .map(this::enrichNestedTweet)
                .collect(Collectors.toList());
    }

    @Override
    public List<TweetResponseDto> getReposts(Long id) {
        Tweet original = tweetRepository.findByIdAndDeletedFalse(id);
        if (original == null) throw new NotFoundException("Tweet not found");
        return tweetRepository.findByRepostOfAndDeletedFalseOrderByPostedDesc(original)
                .stream()
                .map(this::enrichNestedTweet)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserResponseDto> getMentions(Long id) {
        Tweet tweet = tweetRepository.findByIdAndDeletedFalse(id);
        if (tweet == null) throw new NotFoundException("Tweet not found");
        return tweet.getUserMentions()
                .stream()
                .filter(user -> !user.isDeleted())
                .map(userMapper::entityToResponseDto)
                .collect(Collectors.toList());
    }

    private User findUserByCredentials(CredentialsDto credentials) {
        if (credentials == null || credentials.getUsername() == null || credentials.getPassword() == null) {
            throw new BadRequestException("Invalid credentials");
        }

        Optional<User> userOpt = userRepository.findByCredentialsUsername(credentials.getUsername());
        if (userOpt.isEmpty()) {
            throw new BadRequestException("User not found");
        }

        User user = userOpt.get();
        if (user.isDeleted() || !user.getCredentials().getPassword().equals(credentials.getPassword())) {
            throw new BadRequestException("Invalid credentials");
        }

        return user;
    }

    private boolean isAuthorized(User user, CredentialsDto credentials) {
        return user.getCredentials().getUsername().equals(credentials.getUsername())
                && user.getCredentials().getPassword().equals(credentials.getPassword());
    }

    private void processTagsAndMentions(Tweet tweet) {
        String content = tweet.getContent();
        if (content == null) return;

        Set<Hashtag> hashtags = new HashSet<>();
        Matcher tagMatcher = Pattern.compile("#(\\w+)").matcher(content);
        while (tagMatcher.find()) {
            String rawLabel = tagMatcher.group(1);
            String labelLower = rawLabel.toLowerCase();

            Hashtag hashtag = hashtagRepository.findByLabelIgnoreCase(labelLower).orElseGet(() -> {
                Hashtag newTag = new Hashtag();
                newTag.setLabel(rawLabel);
                newTag.setFirstUsed(new Timestamp(System.currentTimeMillis()));
                return newTag;
            });

            hashtag.setLastUsed(new Timestamp(System.currentTimeMillis()));
            hashtag = hashtagRepository.saveAndFlush(hashtag);
            hashtags.add(hashtag);
        }
        tweet.setHashtags(hashtags);

        Set<User> mentions = new HashSet<>();
        Matcher mentionMatcher = Pattern.compile("@(\\w+)").matcher(content);
        while (mentionMatcher.find()) {
            String username = mentionMatcher.group(1);
            Optional<User> mentionedUserOpt = userRepository.findByCredentialsUsername(username);
            if (mentionedUserOpt.isPresent()) {
                User mentionedUser = mentionedUserOpt.get();
                if (!mentionedUser.isDeleted()) {
                    mentions.add(mentionedUser);
                }
            }
        }
        tweet.setUserMentions(mentions);
    }

    private TweetResponseDto enrichNestedTweet(Tweet tweet) {
        if (tweet == null) return null;

        TweetResponseDto dto = tweetMapper.entityToResponseDto(tweet);

        if (tweet.getInReplyTo() != null && !tweet.getInReplyTo().isDeleted()) {
            dto.setInReplyTo(tweetMapper.entityToResponseDto(tweet.getInReplyTo()));
        }

        if (tweet.getRepostOf() != null && !tweet.getRepostOf().isDeleted()) {
            dto.setRepostOf(tweetMapper.entityToResponseDto(tweet.getRepostOf()));
        }

        return dto;
    }
}
