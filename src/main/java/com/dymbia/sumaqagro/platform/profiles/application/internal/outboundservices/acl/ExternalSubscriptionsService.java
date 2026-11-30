package com.dymbia.sumaqagro.platform.profiles.application.internal.outboundservices.acl;

import com.dymbia.sumaqagro.platform.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Translates profiles calls to the public subscriptions context contract. */
@Service("profilesExternalSubscriptionsService")
public class ExternalSubscriptionsService {

    private final SubscriptionsContextFacade facade;

    public ExternalSubscriptionsService(SubscriptionsContextFacade facade) {
        this.facade = facade;
    }

    public Optional<Integer> lockCooperativeMemberLimit(long userId) {
        return facade.lockCooperativeMemberLimit(userId);
    }

    public Optional<Integer> lockAdvisorPlotLimit(long userId) {
        return facade.lockAdvisorPlotLimit(userId);
    }
}
