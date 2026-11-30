package com.dymbia.sumaqagro.platform.iam.application.internal.queryservices;

import com.dymbia.sumaqagro.platform.iam.application.queryservices.UserQueryService;
import com.dymbia.sumaqagro.platform.iam.domain.model.aggregates.User;
import com.dymbia.sumaqagro.platform.iam.domain.model.queries.GetUserByEmailQuery;
import com.dymbia.sumaqagro.platform.iam.domain.model.queries.GetUserByIdQuery;
import com.dymbia.sumaqagro.platform.iam.domain.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Resolves user lookups through the IAM repository port. */
@Service
public class UserQueryServiceImpl implements UserQueryService {

    private final UserRepository users;

    public UserQueryServiceImpl(UserRepository users) {
        this.users = users;
    }

    @Override
    public Optional<User> handle(GetUserByIdQuery query) {
        return users.findById(query.userId());
    }

    @Override
    public Optional<User> handle(GetUserByEmailQuery query) {
        return users.findByEmail(query.email());
    }
}
