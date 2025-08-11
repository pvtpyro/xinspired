package com.cooksys.socialmedia.repositories;

import com.cooksys.socialmedia.entities.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.*;

import java.util.*;

@Repository
public interface TweetRepository extends JpaRepository<Tweet, Long> {

    List<Tweet> findAllByDeletedFalseOrderByPostedDesc();

    Tweet findByIdAndDeletedFalse(Long id);

    List<Tweet> findByInReplyToAndDeletedFalseOrderByPostedDesc(Tweet repliedTo);

    List<Tweet> findByRepostOfAndDeletedFalseOrderByPostedDesc(Tweet repostedFrom);
}