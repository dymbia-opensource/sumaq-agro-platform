package com.dymbia.sumaqagro.platform.iam.domain.model.queries;

import com.dymbia.sumaqagro.platform.iam.domain.model.valueobjects.EmailAddress;

/** Looks up a user by email address. */
public record GetUserByEmailQuery(EmailAddress email) {
}
