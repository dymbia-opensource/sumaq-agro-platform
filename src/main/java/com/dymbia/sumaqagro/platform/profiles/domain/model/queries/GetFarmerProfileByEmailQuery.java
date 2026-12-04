package com.dymbia.sumaqagro.platform.profiles.domain.model.queries;

/**
 * Query to retrieve the profile of the producer account that uses an email.
 *
 * @param email email of the producer account
 * @since 1.3
 */
public record GetFarmerProfileByEmailQuery(String email) {
    public GetFarmerProfileByEmailQuery {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email must not be null or blank");
        }
    }
}