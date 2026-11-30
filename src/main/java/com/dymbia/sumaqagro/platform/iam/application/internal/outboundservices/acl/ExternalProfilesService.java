package com.dymbia.sumaqagro.platform.iam.application.internal.outboundservices.acl;

import com.dymbia.sumaqagro.platform.profiles.interfaces.acl.ProfilesContextFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Translates iam calls to the public profiles context contract. */
@Service("iamExternalProfilesService")
public class ExternalProfilesService {

    private final ProfilesContextFacade facade;

    public ExternalProfilesService(ProfilesContextFacade facade) {
        this.facade = facade;
    }

    public Long createProfile(Long userId, String firstName, String lastName) {
        return facade.createProfile(userId, firstName, lastName);
    }

    public int acceptAgronomistInvitations(Long userId, String email) {
        return facade.acceptAgronomistInvitations(userId, email);
    }

    public Optional<String> fetchFullNameByUserId(Long userId) {
        return facade.fetchFullNameByUserId(userId);
    }
}
