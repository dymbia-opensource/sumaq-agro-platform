package com.dymbia.sumaqagro.platform.profiles.application.queryservices;

import com.dymbia.sumaqagro.platform.profiles.domain.model.aggregates.Profile;
import com.dymbia.sumaqagro.platform.profiles.domain.model.queries.GetAllProfilesQuery;
import com.dymbia.sumaqagro.platform.profiles.domain.model.queries.GetFarmerProfileByEmailQuery;
import com.dymbia.sumaqagro.platform.profiles.domain.model.queries.GetProfileByIdQuery;
import com.dymbia.sumaqagro.platform.profiles.domain.model.queries.GetProfileByUserIdQuery;

import java.util.List;
import java.util.Optional;

/**
 * Read operations of the {@link Profile} aggregate.
 *
 * @since 1.0
 */
public interface ProfileQueryService {
    Optional<Profile> handle(GetProfileByIdQuery query);

    Optional<Profile> handle(GetProfileByUserIdQuery query);

    List<Profile> handle(GetAllProfilesQuery query);

    /**
     * Finds the profile of the producer account that uses an email.
     *
     * @param query email query
     * @return the profile, empty when no producer account uses the email
     */
    Optional<Profile> handle(GetFarmerProfileByEmailQuery query);
}