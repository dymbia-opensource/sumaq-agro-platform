package com.dymbia.sumaqagro.platform.profiles.application.acl;

import com.dymbia.sumaqagro.platform.profiles.application.commandservices.CooperativeCommandService;
import com.dymbia.sumaqagro.platform.profiles.application.commandservices.ProfileCommandService;
import com.dymbia.sumaqagro.platform.profiles.application.queryservices.AgronomistAssignmentQueryService;
import com.dymbia.sumaqagro.platform.profiles.application.queryservices.CooperativeQueryService;
import com.dymbia.sumaqagro.platform.profiles.application.queryservices.ProfileQueryService;
import com.dymbia.sumaqagro.platform.profiles.domain.model.aggregates.AgronomistAssignment;
import com.dymbia.sumaqagro.platform.profiles.domain.model.aggregates.Profile;
import com.dymbia.sumaqagro.platform.profiles.domain.model.commands.AcceptAgronomistInvitationsCommand;
import com.dymbia.sumaqagro.platform.profiles.domain.model.commands.CreateProfileCommand;
import com.dymbia.sumaqagro.platform.profiles.domain.model.queries.GetAgronomistAssignedToPlotQuery;
import com.dymbia.sumaqagro.platform.profiles.domain.model.entities.CooperativeMember;
import com.dymbia.sumaqagro.platform.profiles.domain.model.queries.GetCooperativeByIdQuery;
import com.dymbia.sumaqagro.platform.profiles.domain.model.queries.GetCooperativeMembersByCooperativeIdQuery;
import com.dymbia.sumaqagro.platform.profiles.domain.model.queries.GetCooperativeMembersByUserIdQuery;
import com.dymbia.sumaqagro.platform.profiles.domain.model.queries.GetProfileByUserIdQuery;
import com.dymbia.sumaqagro.platform.profiles.interfaces.acl.ProfilesContextFacade;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link ProfilesContextFacade}. Like the professor's facade, it only talks
 * to command and query services, never to repositories.
 *
 * @since 1.0
 */
@Service
public class ProfilesContextFacadeImpl implements ProfilesContextFacade {

    @Override
    @Transactional(readOnly = true)
    public boolean managesCooperativeMember(long directorId, long cooperativeId, long memberId) {
        return cooperativeQueryService.handle(new GetCooperativeByIdQuery(cooperativeId))
                .filter(cooperative -> cooperative.getManagerUserId().equals(directorId))
                .map(cooperative -> cooperative.getMembers().stream()
                        .anyMatch(member -> Long.valueOf(memberId).equals(member.getId())))
                .orElse(false);
    }

    private final ProfileCommandService profileCommandService;
    private final ProfileQueryService profileQueryService;
    private final CooperativeQueryService cooperativeQueryService;
    private final AgronomistAssignmentQueryService agronomistAssignmentQueryService;
    private final CooperativeCommandService cooperativeCommandService;

    public ProfilesContextFacadeImpl(ProfileCommandService profileCommandService,
                                     ProfileQueryService profileQueryService,
                                     CooperativeQueryService cooperativeQueryService,
                                     AgronomistAssignmentQueryService agronomistAssignmentQueryService,
                                     CooperativeCommandService cooperativeCommandService) {
        this.cooperativeCommandService = cooperativeCommandService;
        this.profileCommandService = profileCommandService;
        this.profileQueryService = profileQueryService;
        this.cooperativeQueryService = cooperativeQueryService;
        this.agronomistAssignmentQueryService = agronomistAssignmentQueryService;
    }

    @Override
    public Long createProfile(Long userId, String firstName, String lastName) {
        try {
            var existing = profileQueryService.handle(new GetProfileByUserIdQuery(userId));
            if (existing.isPresent()) {
                return existing.get().getId();
            }
            var result = profileCommandService.handle(new CreateProfileCommand(userId, firstName, lastName));
            return result.toOptional().map(Profile::getId).orElse(0L);
        } catch (IllegalArgumentException e) {
            return 0L;
        }
    }

    @Override
    public int acceptAgronomistInvitations(Long agronomistUserId, String email) {
        try {
            return cooperativeCommandService.handle(new AcceptAgronomistInvitationsCommand(agronomistUserId, email))
                    .getOrElse(0);
        } catch (IllegalArgumentException e) {
            return 0;
        }
    }

    @Override
    public Optional<String> fetchFullNameByUserId(Long userId) {
        return profileQueryService.handle(new GetProfileByUserIdQuery(userId))
                .map(profile -> profile.getName().fullName());
    }

    @Override
    public Optional<Long> fetchAgronomistUserIdByPlotId(Long plotId) {
        if (plotId == null || plotId <= 0) return Optional.empty();
        return agronomistAssignmentQueryService.handle(new GetAgronomistAssignedToPlotQuery(plotId))
                .map(AgronomistAssignment::getAgronomistUserId);
    }

    @Override
    public boolean isMemberOfCooperative(Long cooperativeId, String dni) {
        if (cooperativeId == null || cooperativeId <= 0 || dni == null || dni.isBlank()) return false;
        return cooperativeQueryService.handle(new GetCooperativeByIdQuery(cooperativeId))
                .map(cooperative -> cooperative.hasActiveMemberWithDni(dni))
                .orElse(false);
    }

    @Override
    public Optional<String> fetchPhoneNumberByUserId(Long userId) {
        if (userId == null || userId <= 0) return Optional.empty();
        return profileQueryService.handle(new GetProfileByUserIdQuery(userId))
                .map(Profile::getPhoneNumber)
                .filter(phone -> !phone.isBlank());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean managesCooperative(Long userId, Long cooperativeId) {
        if (userId == null || userId <= 0 || cooperativeId == null || cooperativeId <= 0) return false;
        return cooperativeQueryService.handle(new GetCooperativeByIdQuery(cooperativeId))
                .filter(cooperative -> userId.equals(cooperative.getManagerUserId()))
                .isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActiveMemberOfCooperative(Long cooperativeId, Long memberId) {
        if (cooperativeId == null || cooperativeId <= 0 || memberId == null || memberId <= 0) return false;
        return cooperativeQueryService.handle(new GetCooperativeMembersByCooperativeIdQuery(cooperativeId)).stream()
                .anyMatch(member -> memberId.equals(member.getId()) && member.isActive());
    }

    @Override
    @Transactional(readOnly = true)
    public Long fetchUserIdOfActiveCooperativeMember(Long cooperativeId, Long memberId) {
        if (cooperativeId == null || cooperativeId <= 0 || memberId == null || memberId <= 0) return 0L;
        return cooperativeQueryService.handle(new GetCooperativeMembersByCooperativeIdQuery(cooperativeId)).stream()
                .filter(member -> memberId.equals(member.getId()) && member.isActive())
                .map(CooperativeMember::getUserId)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(0L);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> fetchActiveMemberIdsByUserIdAndCooperativeId(Long userId, Long cooperativeId) {
        if (userId == null || userId <= 0 || cooperativeId == null || cooperativeId <= 0) return List.of();
        return cooperativeQueryService.handle(new GetCooperativeMembersByUserIdQuery(userId)).stream()
                .filter(member -> member.isActive() && cooperativeId.equals(member.getCooperativeId()))
                .map(CooperativeMember::getId)
                .toList();
    }
    @Override
    @Transactional(readOnly = true)
    public boolean canViewProducerPlot(Long viewerUserId, Long producerUserId, Long plotId) {
        if (viewerUserId == null || producerUserId == null || plotId == null) return false;
        var assignment = agronomistAssignmentQueryService.handle(new GetAgronomistAssignedToPlotQuery(plotId));
        if (assignment.filter(item -> item.isActive() && producerUserId.equals(item.getProducerUserId())
                && viewerUserId.equals(item.getAgronomistUserId())).isPresent()) return true;
        return cooperativeQueryService.handle(new GetCooperativeMembersByUserIdQuery(producerUserId)).stream()
                .filter(CooperativeMember::isActive)
                .anyMatch(member -> managesCooperative(viewerUserId, member.getCooperativeId()));
    }
}
