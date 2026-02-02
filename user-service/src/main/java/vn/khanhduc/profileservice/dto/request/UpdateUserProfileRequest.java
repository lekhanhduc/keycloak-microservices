package vn.khanhduc.profileservice.dto.request;

import lombok.Getter;

@Getter
public class UpdateUserProfileRequest {
    private String username;
    private String email;
    private String firstName;
    private String lastName;
}
