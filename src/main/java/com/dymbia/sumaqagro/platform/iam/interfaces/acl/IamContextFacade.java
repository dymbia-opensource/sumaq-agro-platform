package com.dymbia.sumaqagro.platform.iam.interfaces.acl;

import com.dymbia.sumaqagro.platform.iam.application.queryservices.UserQueryService;
import com.dymbia.sumaqagro.platform.iam.domain.model.aggregates.User;
import com.dymbia.sumaqagro.platform.iam.domain.model.queries.GetUserByEmailQuery;
import com.dymbia.sumaqagro.platform.iam.domain.model.queries.GetUserByIdQuery;
import com.dymbia.sumaqagro.platform.iam.domain.model.valueobjects.EmailAddress;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * ACL facade that exposes IAM bounded context capabilities to other contexts.
 *
 * <p>Provides a simplified integration surface for querying identity data
 * without leaking IAM internal model details.</p>
 *
 * @since 1.0
 */
@Service
public class IamContextFacade {

    private final UserQueryService userQueryService;

    public IamContextFacade(UserQueryService userQueryService) {
        this.userQueryService = userQueryService;
    }

    /**
     * Fetches the identifier for an email.
     *
     * @param email email to search
     * @return user identifier, or {@code 0L} when no user has that email
     */
    public Long fetchUserIdByEmail(String email) {
        if (email == null || email.isBlank()) return 0L;
        return userQueryService.handle(new GetUserByEmailQuery(new EmailAddress(email)))
                .map(User::getId)
                .orElse(0L);
    }

    /**
     * Fetches the email for a user identifier.
     *
     * @param userId user identifier
     * @return email, or an empty string when the user is not found
     */
    public String fetchEmailByUserId(Long userId) {
        if (userId == null || userId <= 0) return "";
        return userQueryService.handle(new GetUserByIdQuery(userId))
                .map(user -> user.getEmail().value())
                .orElse("");
    }

    /**
     * Checks whether a user has a role.
     *
     * @param userId   user identifier
     * @param roleName role name, for example {@code ROLE_FARMER}
     * @return true when the user exists and has the role
     */
    public boolean userHasRole(Long userId, String roleName) {
        if (userId == null || userId <= 0 || roleName == null) return false;
        return userQueryService.handle(new GetUserByIdQuery(userId))
                .map(user -> user.getRoles().stream()
                        .anyMatch(role -> role.getStringName().equals(roleName)))
                .orElse(false);
    }

    /**
     * Fetches the identifier of the user who sent the current request.
     *
     * @return user identifier, or {@code 0L} when the request is not authenticated
     */
    public Long fetchAuthenticatedUserId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return 0L;
        }
        return fetchUserIdByEmail(authentication.getName());
    }

    /**
     * Checks whether the user who sent the current request has a role.
     *
     * @param roleName role name, for example {@code ROLE_FARMER}
     * @return true when the request is authenticated and carries the role
     */
    public boolean authenticatedUserHasRole(String roleName) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || roleName == null) return false;
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> roleName.equals(authority.getAuthority()));
    }
}