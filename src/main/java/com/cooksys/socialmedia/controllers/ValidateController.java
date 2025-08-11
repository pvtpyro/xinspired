package com.cooksys.socialmedia.controllers;

import com.cooksys.socialmedia.services.*;
import lombok.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/validate")
@RequiredArgsConstructor
public class ValidateController {

    private final ValidateService validateService;

    @GetMapping("/tag/exists/{label}")
    public boolean hashtagExists(@PathVariable String label) {
        return validateService.hashtagExists(label);
    }

    @GetMapping("/username/exists/@{username}")
    public boolean usernameExists(@PathVariable("username") String username) {
        return validateService.usernameExists(username);
    }

    @GetMapping("/username/available/@{username}")
    public boolean usernameAvailable(@PathVariable("username") String username) {
        return validateService.usernameAvailable(username);
    }
}