package com.dymbia.sumaqagro.platform.crop.interfaces.rest;

import com.dymbia.sumaqagro.platform.crop.application.queryservices.SatelliteImageryQueryService;
import com.dymbia.sumaqagro.platform.crop.domain.model.queries.GetSatelliteObservationImageryQuery;
import com.dymbia.sumaqagro.platform.crop.domain.model.queries.GetSatelliteObservationTileQuery;
import com.dymbia.sumaqagro.platform.crop.domain.model.valueobjects.SatelliteIndex;
import com.dymbia.sumaqagro.platform.crop.interfaces.rest.resources.SatelliteImageryResource;
import com.dymbia.sumaqagro.platform.crop.interfaces.rest.transform.SatelliteImageryResourceFromEntityAssembler;
import com.dymbia.sumaqagro.platform.iam.interfaces.acl.IamContextFacade;
import com.dymbia.sumaqagro.platform.shared.application.result.ApplicationError;
import com.dymbia.sumaqagro.platform.shared.application.result.Result;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes the authenticated metadata and the original Web Mercator PNG tiles
 * of a saved satellite observation.
 */
@RestController
@RequestMapping("/api/v1/satellite-observations/{observationId}/imagery")
@Tag(name = "Satellite Observations")
@SecurityRequirement(name = "sumaqAgroBearer")
public class SatelliteImageryController {

    private final SatelliteImageryQueryService satelliteImageryQueryService;
    private final IamContextFacade iamContextFacade;

    public SatelliteImageryController(SatelliteImageryQueryService satelliteImageryQueryService,
                                      IamContextFacade iamContextFacade) {
        this.satelliteImageryQueryService = satelliteImageryQueryService;
        this.iamContextFacade = iamContextFacade;
    }

    /**
     * Retrieves the image layers available for the exact saved capture.
     *
     * @param observationId the satellite observation id
     * @param plotId        the plot of the observation
     * @return the available layers
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get available image layers for the exact saved capture")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Layers retrieved",
                    content = @Content(schema = @Schema(implementation = SatelliteImageryResource.class))),
            @ApiResponse(responseCode = "404", description = "Observation or plot unavailable to the requester")
    })
    public ResponseEntity<?> getSatelliteImagery(
            @PathVariable Long observationId,
            @RequestParam @Parameter(description = "Plot of the observation", example = "1", required = true) Long plotId) {
        var query = new GetSatelliteObservationImageryQuery(plotId, observationId, iamContextFacade.fetchAuthenticatedUserId());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                satelliteImageryQueryService.handle(query),
                SatelliteImageryResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    /**
     * Retrieves one original satellite index tile.
     *
     * @param observationId the satellite observation id
     * @param plotId        the plot of the observation
     * @param index         NDVI or NDWI
     * @param zoom          tile zoom
     * @param x             tile column
     * @param y             tile row
     * @return the PNG tile
     */
    @GetMapping(value = "/{index}/{zoom}/{x}/{y}", produces = MediaType.IMAGE_PNG_VALUE)
    @Operation(summary = "Get one original satellite index tile; indices are NDVI and NDWI",
            description = "Matches the saved capture date and satellite. Credentials are never returned.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PNG tile",
                    content = @Content(mediaType = MediaType.IMAGE_PNG_VALUE)),
            @ApiResponse(responseCode = "400", description = "Invalid tile coordinates"),
            @ApiResponse(responseCode = "404", description = "Tile or observation not found"),
            @ApiResponse(responseCode = "500", description = "The satellite provider failed")
    })
    public ResponseEntity<?> getSatelliteImageryTile(
            @PathVariable Long observationId,
            @RequestParam Long plotId,
            @PathVariable SatelliteIndex index,
            @PathVariable int zoom,
            @PathVariable int x,
            @PathVariable int y) {
        var imageryQuery = new GetSatelliteObservationImageryQuery(
                plotId, observationId, iamContextFacade.fetchAuthenticatedUserId());
        var result = satelliteImageryQueryService.handle(
                new GetSatelliteObservationTileQuery(imageryQuery, index, zoom, x, y));
        return switch (result) {
            case Result.Success<byte[], ApplicationError> success -> ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .cacheControl(CacheControl.noStore())
                    .header("X-Content-Type-Options", "nosniff")
                    .body(success.value());
            case Result.Failure<byte[], ApplicationError> failure ->
                    ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(failure.error());
        };
    }
}