package com.dymbia.sumaqagro.platform.profiles.interfaces.rest;

import com.dymbia.sumaqagro.platform.iam.interfaces.acl.IamContextFacade;
import com.dymbia.sumaqagro.platform.profiles.application.commandservices.ProfileCommandService;
import com.dymbia.sumaqagro.platform.profiles.application.queryservices.ProfileQueryService;
import com.dymbia.sumaqagro.platform.profiles.domain.model.aggregates.Profile;
import com.dymbia.sumaqagro.platform.profiles.domain.model.queries.GetProfileByIdQuery;
import com.dymbia.sumaqagro.platform.profiles.domain.model.queries.GetProfileByUserIdQuery;
import com.dymbia.sumaqagro.platform.profiles.interfaces.rest.resources.ProfileResource;
import com.dymbia.sumaqagro.platform.profiles.interfaces.rest.resources.UpdateProfileResource;
import com.dymbia.sumaqagro.platform.profiles.interfaces.rest.transform.ProfileResourceFromEntityAssembler;
import com.dymbia.sumaqagro.platform.profiles.interfaces.rest.transform.UpdateProfileCommandFromResourceAssembler;
import com.dymbia.sumaqagro.platform.shared.application.result.ApplicationError;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for user profiles.
 * <p>
 * The owner of a profile reads and updates it; other users only see the public name.
 * </p>
 */
@RestController
@RequestMapping(value = "/api/v1/profiles", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Profiles", description = "User profile endpoints")
public class ProfilesController {

    private final ProfileCommandService profileCommandService;
    private final ProfileQueryService profileQueryService;
    private final IamContextFacade iamContextFacade;

    public ProfilesController(ProfileCommandService profileCommandService,
                              ProfileQueryService profileQueryService,
                              IamContextFacade iamContextFacade) {
        this.profileCommandService = profileCommandService;
        this.profileQueryService = profileQueryService;
        this.iamContextFacade = iamContextFacade;
    }

    @GetMapping("/{profileId}")
    @Operation(summary = "Get profile by ID", description = "Retrieves a user profile by its unique identifier.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile found",
                    content = @Content(schema = @Schema(implementation = ProfileResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid profile id"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    public ResponseEntity<?> getProfileById(
            @PathVariable
            @Parameter(description = "Profile unique identifier", example = "1", required = true)
            Long profileId) {
        var profile = profileQueryService.handle(new GetProfileByIdQuery(profileId));
        if (profile.isEmpty()) {
            var error = ApplicationError.notFound("Profile", profileId.toString());
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(error);
        }
        return ResponseEntity.ok(toResource(profile.get(), iamContextFacade.fetchAuthenticatedUserId()));
    }

    @GetMapping
    @Operation(summary = "Get profiles",
            description = "Returns the profile of the user given in 'userId', or the caller's own profile when it is not sent. "
                    + "Always returns a list. The phone, email and DNI are only shown to the owner; other users only see the name.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profiles retrieved",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ProfileResource.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid user id")
    })
    public ResponseEntity<List<ProfileResource>> getProfiles(
            @RequestParam(required = false)
            @Parameter(description = "IAM user id (optional filter)", example = "1")
            Long userId) {
        var authenticatedUserId = iamContextFacade.fetchAuthenticatedUserId();
        // The whole directory of users is never listed: only one profile, the caller's own by default
        var requested = userId != null ? userId : authenticatedUserId;
        List<Profile> profiles = requested == null || requested <= 0
                ? List.of()
                : profileQueryService.handle(new GetProfileByUserIdQuery(requested)).map(List::of).orElse(List.of());
        return ResponseEntity.ok(profiles.stream().map(profile -> toResource(profile, authenticatedUserId)).toList());
    }

    @PatchMapping("/{profileId}")
    @Operation(summary = "Update profile",
            description = "Updates name, phone, photo and language of a profile (US-16). photoUrl and preferredLanguage are optional: when they are missing the current values are kept. The email belongs to IAM and is not changed here.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profile updated",
                    content = @Content(schema = @Schema(implementation = ProfileResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "The profile belongs to another user"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    public ResponseEntity<?> updateProfile(
            @PathVariable
            @Parameter(description = "Profile unique identifier", example = "1", required = true)
            Long profileId,
            @Valid @RequestBody UpdateProfileResource resource) {
        var authenticatedUserId = iamContextFacade.fetchAuthenticatedUserId();
        var command = UpdateProfileCommandFromResourceAssembler.toCommandFromResource(
                profileId, resource, authenticatedUserId);
        var result = profileCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result, profile -> toResource(profile, authenticatedUserId), HttpStatus.OK);
    }

    private ProfileResource toResource(Profile profile, Long authenticatedUserId) {
        var owner = profile.getUserId().equals(authenticatedUserId);
        // The email is only read from IAM for the owner, the only one who sees it
        var email = owner ? iamContextFacade.fetchEmailByUserId(profile.getUserId()) : null;
        if (email != null && email.isBlank()) email = null;
        return ProfileResourceFromEntityAssembler.toResourceFromEntity(profile, email, owner);
    }
}