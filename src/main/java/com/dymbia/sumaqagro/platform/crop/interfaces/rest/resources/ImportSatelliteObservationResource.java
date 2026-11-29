package com.dymbia.sumaqagro.platform.crop.interfaces.rest.resources;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

/**
 * Request to import a satellite observation for a plot.
 *
 * @param plotId the field plot identifier
 * @param start  the start of the period to search for scenes
 * @param end    the end of the period to search for scenes
 */
public record ImportSatelliteObservationResource(
        @NotNull @Positive Long plotId,
        @NotNull Instant start,
        @NotNull Instant end
) {
}
