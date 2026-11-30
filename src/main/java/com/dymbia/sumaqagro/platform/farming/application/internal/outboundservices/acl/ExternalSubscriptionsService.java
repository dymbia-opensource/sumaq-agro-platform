package com.dymbia.sumaqagro.platform.farming.application.internal.outboundservices.acl;

import com.dymbia.sumaqagro.platform.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Translates farming calls to the public subscriptions context contract. */
@Service("farmingExternalSubscriptionsService")
public class ExternalSubscriptionsService {

    private final SubscriptionsContextFacade facade;

    public ExternalSubscriptionsService(SubscriptionsContextFacade facade) {
        this.facade = facade;
    }

    public Optional<Integer> lockSeedPlotLimit(long userId) {
        return facade.lockSeedPlotLimit(userId);
    }

    public Optional<Integer> lockCooperativePlotLimit(long userId) {
        return facade.lockCooperativePlotLimit(userId);
    }
}
