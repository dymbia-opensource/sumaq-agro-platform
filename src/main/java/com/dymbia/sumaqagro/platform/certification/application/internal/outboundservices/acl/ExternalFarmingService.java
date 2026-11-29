package com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl;

import com.dymbia.sumaqagro.platform.farming.interfaces.acl.FarmingContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Outbound service to the Farming context.
 * <p>
 * Certification uses it to show the plot origin on the public traceability view and to find
 * the producer that owns a plot. It only uses {@link FarmingContextFacade}: certification never
 * sees the field plot aggregate.
 * </p>
 *
 * @since 1.0
 */
@Service("certificationExternalFarmingService")
public class ExternalFarmingService {

    private final FarmingContextFacade farmingContextFacade;

    public ExternalFarmingService(FarmingContextFacade farmingContextFacade) {
        this.farmingContextFacade = farmingContextFacade;
    }

    /**
     * Reads the public origin of a plot.
     *
     * @param plotId source plot of the harvest batch
     * @return the plot name, region and planted variety, or empty when the plot does not exist
     */
    public Optional<FieldOrigin> findOriginByPlotId(Long plotId) {
        if (plotId == null || plotId <= 0) {
            throw new IllegalArgumentException("Plot id must be greater than zero");
        }
        if (!farmingContextFacade.existsFieldPlotById(plotId)) {
            return Optional.empty();
        }
        return Optional.of(new FieldOrigin(farmingContextFacade.fetchFieldPlotNameById(plotId),
                farmingContextFacade.fetchFieldPlotRegionById(plotId), null));
    }

    /**
     * Finds the producer that owns a plot.
     *
     * @param plotId the plot
     * @return the owner user id, or empty when the plot does not exist
     */
    public Optional<Long> fetchOwnerUserIdByPlotId(Long plotId) {
        var ownerUserId = farmingContextFacade.fetchOwnerUserIdByFieldPlotId(plotId);
        return ownerUserId == null || ownerUserId == 0L ? Optional.empty() : Optional.of(ownerUserId);
    }

    /**
     * Public origin of a plot. The planted variety is absent when field management has no campaign for the plot.
     *
     * @param plotName    plot name
     * @param region      plot region
     * @param seedVariety planted variety, may be null
     */
    public record FieldOrigin(String plotName, String region, String seedVariety) {
    }
}
