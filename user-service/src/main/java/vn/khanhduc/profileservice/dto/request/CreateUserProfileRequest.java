package vn.khanhduc.profileservice.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserProfileRequest {
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String email;
}
