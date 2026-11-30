package com.dymbia.sumaqagro.platform.farming.application.internal.outboundservices.acl;

import com.dymbia.sumaqagro.platform.profiles.interfaces.acl.ProfilesContextFacade;
import org.springframework.stereotype.Service;

/** Translates farming calls to the public profiles context contract. */
@Service("farmingExternalProfilesService")
public class ExternalProfilesService {

    private final ProfilesContextFacade facade;

    public ExternalProfilesService(ProfilesContextFacade facade) {
        this.facade = facade;
    }

    public boolean managesCooperativeMember(long directorId, long cooperativeId, long memberId) {
        return facade.managesCooperativeMember(directorId, cooperativeId, memberId);
    }
}
