package com.dymbia.sumaqagro.platform.iam.interfaces.rest;

import com.dymbia.sumaqagro.platform.iam.application.commandservices.PasswordRecoveryCommandService;
import com.dymbia.sumaqagro.platform.iam.domain.model.commands.RequestPasswordResetCommand;
import com.dymbia.sumaqagro.platform.iam.domain.model.commands.ResetPasswordCommand;
import com.dymbia.sumaqagro.platform.iam.domain.model.valueobjects.EmailAddress;
import com.dymbia.sumaqagro.platform.iam.interfaces.rest.resources.RequestPasswordResetResource;
import com.dymbia.sumaqagro.platform.iam.interfaces.rest.resources.ResetPasswordResource;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that recovers the password of an account through an emailed link.
 */
@RestController
@RequestMapping(value = "/api/v1/authentication/password-recovery", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Password Recovery", description = "Password recovery for accounts that cannot sign in")
public class PasswordRecoveryController {

    private final PasswordRecoveryCommandService passwordRecoveryCommandService;

    public PasswordRecoveryController(PasswordRecoveryCommandService passwordRecoveryCommandService) {
        this.passwordRecoveryCommandService = passwordRecoveryCommandService;
    }

    /**
     * Accepts a recovery request without disclosing account existence.
     *
     * @param resource the email of the account
     * @return always 202
     */
    @PostMapping("/requests")
    @Operation(summary = "Request a password reset",
            description = "Emails a reset link when the account exists. It always answers the same, so it does not reveal which emails have an account.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Request accepted"),
            @ApiResponse(responseCode = "400", description = "Invalid email")
    })
    public ResponseEntity<Void> requestReset(@Valid @RequestBody RequestPasswordResetResource resource) {
        var command = new RequestPasswordResetCommand(new EmailAddress(resource.email()));
        // The answer does not depend on the result, so it does not reveal which emails have an account
        passwordRecoveryCommandService.handle(command);
        return ResponseEntity.accepted().build();
    }

    /**
     * Updates the password when the supplied token is still usable.
     *
     * @param resource the token of the reset email and the new password
     * @return 204 when the password changed
     */
    @PostMapping("/resets")
    @Operation(summary = "Reset the password",
            description = "Sets a new password with the token of the reset email, while the token is still valid.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Password changed"),
            @ApiResponse(responseCode = "400", description = "Invalid password, or the token is invalid, used or expired")
    })
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordResource resource) {
        var command = new ResetPasswordCommand(resource.token(), resource.newPassword());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                passwordRecoveryCommandService.handle(command),
                _ -> null,
                HttpStatus.NO_CONTENT);
    }
}
