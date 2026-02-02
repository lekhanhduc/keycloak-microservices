package vn.khanhduc.profileservice.service;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.khanhduc.profileservice.dto.request.CreateUserProfileRequest;
import vn.khanhduc.profileservice.dto.request.UpdateUserProfileRequest;
import vn.khanhduc.profileservice.dto.response.UpdateUserProfileResponse;
import vn.khanhduc.profileservice.entity.UserProfile;
import vn.khanhduc.profileservice.exception.AppException;
import vn.khanhduc.profileservice.exception.ErrorCode;
import vn.khanhduc.profileservice.repository.UserProfileRepository;
import java.net.URI;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileService {

    @Value("${keycloak.realm}")
    private String realm;

    private final Keycloak keycloak;
    private final UserProfileRepository userProfileRepository;

    @Transactional
    public void registerUser(CreateUserProfileRequest request) {

        if(userProfileRepository.existsByEmail(request.getEmail())){
             log.error("User profile already exists");
             throw new RuntimeException("User profile already exists");
        }

        UserProfile userProfile = UserProfile.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .build();

        try {
            UserRepresentation representation = new UserRepresentation();
            representation.setUsername(request.getUsername());
            representation.setEmail(request.getEmail());
            representation.setFirstName(request.getFirstName());
            representation.setLastName(request.getLastName());
            representation.setEnabled(true);
            representation.setEmailVerified(true);

            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(request.getPassword());
            credential.setTemporary(false);

            representation.setCredentials(List.of(credential));

            Response response = keycloak.realm(realm).users().create(representation);

            if(response.getStatus() != Response.Status.CREATED.getStatusCode()) {
                throw new RuntimeException("Error creating user");
            }

            String userId = extractUserId(response);
            userProfile.setId(userId);

            userProfileRepository.save(userProfile);
            log.info("User profile created successfully");

        }catch (Exception e){
            log.error("Error creating user profile: {}", e.getMessage());
            userProfileRepository.delete(userProfile);

            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Transactional
    public UpdateUserProfileResponse updateProfile(String userId, UpdateUserProfileRequest request) {
        UserProfile userProfile = userProfileRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.PROFILE_NOT_FOUND));

        try {
            UserRepresentation representation = new UserRepresentation();
            Optional.ofNullable(request.getUsername()).ifPresent(representation::setUsername);
            Optional.ofNullable(request.getEmail()).ifPresent(representation::setEmail);
            Optional.ofNullable(request.getFirstName()).ifPresent(representation::setFirstName);
            Optional.ofNullable(request.getLastName()).ifPresent(representation::setLastName);

            keycloak.realm(realm).users().get(userProfile.getId()).update(representation);

            userProfile.setUsername(request.getUsername());
            userProfile.setEmail(request.getEmail());
            userProfile.setFirstName(request.getFirstName());
            userProfile.setLastName(request.getLastName());

            userProfileRepository.save(userProfile);
        }catch (WebApplicationException e){
            UserRepresentation rollback = new UserRepresentation();
            rollback.setEmail(userProfile.getEmail());
            rollback.setFirstName(userProfile.getFirstName());
            rollback.setLastName(userProfile.getLastName());
            keycloak.realm(realm).users().get(userId).update(rollback);

            log.info("Successfully rolled back Keycloak changes");
        } catch (DataIntegrityViolationException exception) {
            throw new AppException(ErrorCode.EMAIL_EXISTED);
        }

        return UpdateUserProfileResponse.builder()
                .id(userProfile.getId())
                .username(userProfile.getUsername())
                .email(userProfile.getEmail())
                .firstName(userProfile.getFirstName())
                .lastName(userProfile.getLastName())
                .phoneNumber(userProfile.getPhoneNumber())
                .bio(userProfile.getBio())
                .birthDate(userProfile.getBirthDate())
                .build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public List<UserProfile> getAllProfiles() {
        return userProfileRepository.findAll();
    }

    private String extractUserId(Response response) {
        URI location = response.getLocation();
        String path = location.getPath();

        return path.substring(path.lastIndexOf("/") + 1);
    }
}
