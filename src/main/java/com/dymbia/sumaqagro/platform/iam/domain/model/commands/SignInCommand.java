package com.dymbia.sumaqagro.platform.iam.domain.model.commands;

import com.dymbia.sumaqagro.platform.iam.domain.model.valueobjects.EmailAddress;

/**
 * Command to sign in with an email address and a password.
 *
 * @param email    the email address
 * @param password the raw password
 */
public record SignInCommand(EmailAddress email, String password) {

    @Override
    public String toString() {
        return "SignInCommand";
    }
}
