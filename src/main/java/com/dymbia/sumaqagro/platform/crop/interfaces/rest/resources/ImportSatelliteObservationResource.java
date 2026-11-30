package com.dymbia.sumaqagro.platform.crop.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

/**
 * Request to import a satellite observation for a plot.
 *
 * @param plotId the field plot identifier
 * @param start  the start of the period to search for scenes
 * @param end    the end of the period to search for scenes
 * @param mode   the search mode, defaulting to DATE_RANGE for existing clients
 */
public record ImportSatelliteObservationResource(
        @NotNull @Positive Long plotId,
        @Schema(description = "Required for DATE_RANGE; omit for LATEST") Instant start,
        @Schema(description = "Required for DATE_RANGE; omit for LATEST") Instant end,
        @Schema(defaultValue = "DATE_RANGE") SearchMode mode
) {
    public enum SearchMode {
        DATE_RANGE, LATEST
    }
}
