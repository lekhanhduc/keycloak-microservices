package vn.khanhduc.profileservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vn.khanhduc.profileservice.dto.request.CreateUserProfileRequest;
import vn.khanhduc.profileservice.dto.request.UpdateUserProfileRequest;
import vn.khanhduc.profileservice.dto.response.ApiResponse;
import vn.khanhduc.profileservice.dto.response.UpdateUserProfileResponse;
import vn.khanhduc.profileservice.entity.UserProfile;
import vn.khanhduc.profileservice.service.UserProfileService;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/profiles")
public class UserProfileController {

    private final UserProfileService userProfileService;

    @PostMapping
    ApiResponse<Void> registration(@RequestBody CreateUserProfileRequest request) {
        userProfileService.registerUser(request);
        return ApiResponse.<Void>builder()
                .code(HttpStatus.CREATED.value())
                .message("Profile created successfully")
                .build();
    }

    @GetMapping("/users")
    ApiResponse<List<UserProfile>> getAllProfiles() {
        return ApiResponse.<List<UserProfile>>builder()
                .code(HttpStatus.OK.value())
                .message("Get all profiles successfully")
                .result(userProfileService.getAllProfiles())
                .build();
    }

    @PutMapping
    ApiResponse<UpdateUserProfileResponse> updateProfile(@AuthenticationPrincipal Jwt jwt, @RequestBody UpdateUserProfileRequest request) {

        var userId = jwt.getSubject();
        var result = userProfileService.updateProfile(userId, request);
        return ApiResponse.<UpdateUserProfileResponse>builder()
                .code(HttpStatus.OK.value())
                .message("Profile updated successfully")
                .result(result)
                .build();
    }

}
