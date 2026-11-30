package com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Checkout reference assigned by Sumaq Agro. */
public record ReconcileCheckoutResource(
        @NotBlank @Pattern(regexp = "mp-[a-f0-9-]{36}") String reference
) {
}
