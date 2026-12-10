package com.corpu.corpu_api.controller;

import com.corpu.corpu_api.service.ProfileService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corpu.corpu_api.dto.ProfileResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/api")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/profile")
    public ProfileResponse profile(@RequestHeader(value = "X-User-Nip", required = false) String nip) {
        return profileService.getProfile(nip);
    }

}
