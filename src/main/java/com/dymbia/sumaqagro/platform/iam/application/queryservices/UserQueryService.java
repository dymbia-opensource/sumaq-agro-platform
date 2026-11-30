package com.dymbia.sumaqagro.platform.iam.application.queryservices;

import com.dymbia.sumaqagro.platform.iam.domain.model.aggregates.User;
import com.dymbia.sumaqagro.platform.iam.domain.model.queries.GetUserByEmailQuery;
import com.dymbia.sumaqagro.platform.iam.domain.model.queries.GetUserByIdQuery;

import java.util.Optional;

/** Handles IAM user lookups. */
public interface UserQueryService {

    Optional<User> handle(GetUserByIdQuery query);

    Optional<User> handle(GetUserByEmailQuery query);
}
