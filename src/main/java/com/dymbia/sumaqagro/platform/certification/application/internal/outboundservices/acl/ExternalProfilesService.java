package com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl;

import com.dymbia.sumaqagro.platform.profiles.interfaces.acl.ProfilesContextFacade;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Outbound service to the Profiles context.
 * <p>
 * Certification uses it to check that a member belongs to the receiving cooperative and that
 * a user manages it. It only uses {@link ProfilesContextFacade}: certification never sees the
 * cooperative aggregate.
 * </p>
 *
 * @since 1.0
 */
@Service("certificationExternalProfilesService")
public class ExternalProfilesService {

    private final ProfilesContextFacade profilesContextFacade;

    public ExternalProfilesService(ProfilesContextFacade profilesContextFacade) {
        this.profilesContextFacade = profilesContextFacade;
    }

    /**
     * Checks that the member is registered in the cooperative padrón.
     *
     * @param cooperativeId cooperative that receives the harvest batch
     * @param memberId      delivering member
     * @return {@code true} when the member belongs to that cooperative
     */
    public boolean memberBelongsToCooperative(Long cooperativeId, Long memberId) {
        if (cooperativeId == null || cooperativeId <= 0 || memberId == null || memberId <= 0) {
            throw new IllegalArgumentException("Cooperative id and member id must be greater than zero");
        }
        return profilesContextFacade.isActiveMemberOfCooperative(cooperativeId, memberId);
    }

    /**
     * Checks that the user manages the cooperative.
     *
     * @param userId        the user that makes the request
     * @param cooperativeId the cooperative
     * @return {@code true} when the user is the director of that cooperative
     */
    public boolean managesCooperative(Long userId, Long cooperativeId) {
        return profilesContextFacade.managesCooperative(userId, cooperativeId);
    }

    /**
     * Finds the user behind an active member of the cooperative.
     *
     * @param cooperativeId the cooperative
     * @param memberId      the member
     * @return the user id, or empty when the member is not an active member of that cooperative
     */
    public Optional<Long> fetchUserIdOfActiveMember(Long cooperativeId, Long memberId) {
        var userId = profilesContextFacade.fetchUserIdOfActiveCooperativeMember(cooperativeId, memberId);
        return userId == null || userId == 0L ? Optional.empty() : Optional.of(userId);
    }

    /**
     * Finds the active memberships of a user in a cooperative.
     *
     * @param userId        the user
     * @param cooperativeId the cooperative
     * @return the member ids, or an empty list
     */
    public List<Long> fetchActiveMemberIds(Long userId, Long cooperativeId) {
        return profilesContextFacade.fetchActiveMemberIdsByUserIdAndCooperativeId(userId, cooperativeId);
    }
}
