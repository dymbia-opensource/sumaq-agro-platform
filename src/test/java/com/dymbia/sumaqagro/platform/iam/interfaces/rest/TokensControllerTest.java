package com.dymbia.sumaqagro.platform.iam.interfaces.rest;

import com.dymbia.sumaqagro.platform.iam.application.commandservices.UserCommandService;
import com.dymbia.sumaqagro.platform.iam.domain.model.aggregates.User;
import com.dymbia.sumaqagro.platform.iam.domain.model.commands.SignInCommand;
import com.dymbia.sumaqagro.platform.iam.domain.model.entities.Role;
import com.dymbia.sumaqagro.platform.iam.domain.model.valueobjects.EmailAddress;
import com.dymbia.sumaqagro.platform.iam.domain.model.valueobjects.Roles;
import com.dymbia.sumaqagro.platform.iam.interfaces.rest.resources.AuthenticatedUserResource;
import com.dymbia.sumaqagro.platform.iam.interfaces.rest.resources.SignInResource;
import com.dymbia.sumaqagro.platform.iam.application.internal.outboundservices.acl.ExternalProfilesService;
import com.dymbia.sumaqagro.platform.shared.application.result.ApplicationError;
import com.dymbia.sumaqagro.platform.shared.application.result.Result;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokensControllerTest {

    @Mock
    private UserCommandService userCommandService;

    @Mock
    private ExternalProfilesService externalProfilesService;

    private TokensController tokensController;

    @BeforeEach
    void setUp() {
        tokensController = new TokensController(userCommandService, externalProfilesService);
    }

    @Test
    void generateTokenReturnsOkWhenCredentialsValid() {
        var user = User.reconstitute(1L, new EmailAddress("ana@example.com"), "hashedPassword",
                Set.of(new Role(1L, Roles.ROLE_FARMER)));
        when(userCommandService.handle(any(SignInCommand.class)))
                .thenReturn(Result.success(new ImmutablePair<>(user, "jwt.token.value")));
        when(externalProfilesService.fetchFullNameByUserId(1L)).thenReturn(Optional.of("Ana Quispe"));

        ResponseEntity<?> response = tokensController.generateToken(new SignInResource("ana@example.com", "password123"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        var authenticatedUser = (AuthenticatedUserResource) response.getBody();
        assertNotNull(authenticatedUser);
        assertEquals(1L, authenticatedUser.id());
        assertEquals("ana@example.com", authenticatedUser.email());
        assertEquals(List.of("ROLE_FARMER"), authenticatedUser.roles());
        assertEquals("jwt.token.value", authenticatedUser.token());
        assertEquals("Ana Quispe", authenticatedUser.fullName());
        verify(userCommandService).handle(any(SignInCommand.class));
    }

    @Test
    void generateTokenReturnsErrorWhenCredentialsInvalid() {
        when(userCommandService.handle(any(SignInCommand.class)))
                .thenReturn(Result.failure(ApplicationError.notFound("User", "ana@example.com")));

        ResponseEntity<?> response = tokensController.generateToken(new SignInResource("ana@example.com", "wrong"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        var problem = (ProblemDetail) response.getBody();
        assertNotNull(problem);
        assertEquals(404, problem.getStatus());
        verify(userCommandService).handle(any(SignInCommand.class));
    }
}
