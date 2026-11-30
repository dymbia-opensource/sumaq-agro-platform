package com.dymbia.sumaqagro.platform.iam.domain.model.commands;

import com.dymbia.sumaqagro.platform.iam.domain.model.valueobjects.EmailAddress;
import com.dymbia.sumaqagro.platform.iam.domain.model.valueobjects.Roles;

/**
 * Command to create a user account with one role and its profile names.
 *
 * @param email         the email address
 * @param password      the raw password
 * @param requestedRole the role requested at sign up
 * @param firstName     the first name
 * @param lastName      the last name
 */
public record SignUpCommand(
        EmailAddress email,
        String password,
        Roles requestedRole,
        String firstName,
        String lastName
) {
    @Override
    public String toString() {
        return "SignUpCommand";
    }
}
