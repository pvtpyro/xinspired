package com.cooksys.socialmedia.repositories;

import com.cooksys.socialmedia.entities.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.*;

import java.util.*;

@Repository
public interface HashtagRepository extends JpaRepository<Hashtag, Long> {

    Optional<Hashtag> findByLabelIgnoreCase(String label);
}
