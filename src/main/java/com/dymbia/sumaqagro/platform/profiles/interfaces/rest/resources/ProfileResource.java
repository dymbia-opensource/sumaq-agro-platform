package com.dymbia.sumaqagro.platform.profiles.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * User profile. The contact data is only filled for the owner of the profile.
 *
 * @param id                the identifier
 * @param userId            the IAM user identifier
 * @param firstName         the first name
 * @param lastName          the last name
 * @param fullName          the full name
 * @param email             the email address
 * @param phoneNumber       the phone number
 * @param photoUrl          the URL of the profile photo
 * @param preferredLanguage the preferred language (ES or EN)
 * @param dni               the national identity document (8 digits)
 */
@Schema(name = "ProfileResponse", description = "Profile information response")
public record ProfileResource(
        @Schema(description = "Profile unique identifier", example = "1")
        Long id,
        @Schema(description = "IAM user id that owns the profile", example = "1")
        Long userId,
        @Schema(description = "First name", example = "Guillermo")
        String firstName,
        @Schema(description = "Last name", example = "Quispe")
        String lastName,
        @Schema(description = "Full name", example = "Guillermo Quispe")
        String fullName,
        @Schema(description = "Account email, read-only (owned by IAM); only shown to the owner", example = "guillermo@sumaqagro.pe", nullable = true)
        String email,
        @Schema(description = "Phone number; only shown to the owner", example = "+51 987 654 321", nullable = true)
        String phoneNumber,
        @Schema(description = "Profile photo URL", example = "https://cdn.sumaqagro.pe/photos/1.png")
        String photoUrl,
        @Schema(description = "Interface language", example = "ES", allowableValues = {"ES", "EN"})
        String preferredLanguage,
        @Schema(description = "DNI, only shown to the owner of the profile", example = "45678912", nullable = true)
        String dni,
        @Schema(description = "Residential sector or community; only shown to the owner", maxLength = 100, nullable = true)
        String sector
) {
}
