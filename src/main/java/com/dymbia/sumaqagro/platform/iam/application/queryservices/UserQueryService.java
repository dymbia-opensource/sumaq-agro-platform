package com.dymbia.sumaqagro.platform.iam.application.queryservices;

import com.dymbia.sumaqagro.platform.iam.domain.model.aggregates.User;
import com.dymbia.sumaqagro.platform.iam.domain.model.queries.GetAllUsersQuery;
import com.dymbia.sumaqagro.platform.iam.domain.model.queries.GetUserByEmailQuery;
import com.dymbia.sumaqagro.platform.iam.domain.model.queries.GetUserByIdQuery;

import java.util.List;
import java.util.Optional;

/**
 * Application service contract for IAM user read queries.
 */
public interface UserQueryService {
    /**
     * Handles retrieval of all users.
     *
     * @param query query marker
     * @return list of users
     */
    List<User> handle(GetAllUsersQuery query);

    /**
     * Handles retrieval of a user by id.
     *
     * @param query user-id query
     * @return matching user, if found
     */
    Optional<User> handle(GetUserByIdQuery query);

    /**
     * Handles retrieval of a user by email (the username of SumaqAgro).
     *
     * @param query email query
     * @return matching user, if found
     */
    Optional<User> handle(GetUserByEmailQuery query);
}