package com.cooksys.socialmedia.services.impl;

import com.cooksys.socialmedia.repositories.*;
import com.cooksys.socialmedia.services.*;
import lombok.*;
import org.springframework.stereotype.*;

@Service
@RequiredArgsConstructor
public class ValidateServiceImpl implements ValidateService {

    private final HashtagRepository hashtagRepository;
    private final UserRepository userRepository;

    @Override
    public boolean hashtagExists(String label) {
        return hashtagRepository.findByLabelIgnoreCase(label).isPresent();
    }

    @Override
    public boolean usernameExists(String username) {
        return userRepository.findByCredentialsUsername(username).isPresent();
    }

    @Override
    public boolean usernameAvailable(String username) {
        return userRepository.findByCredentialsUsername(username).isEmpty();
    }
}
