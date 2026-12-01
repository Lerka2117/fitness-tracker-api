package com.fitness.controller;

import com.fitness.dto.profile.ProfileResponse;
import com.fitness.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProfileController {

    @GetMapping("/profile")
    public ProfileResponse getCurrentProfile(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return new ProfileResponse(
                userDetails.user().getUsername(),
                userDetails.user().getUserCredentials().getEmail());
    }
}
