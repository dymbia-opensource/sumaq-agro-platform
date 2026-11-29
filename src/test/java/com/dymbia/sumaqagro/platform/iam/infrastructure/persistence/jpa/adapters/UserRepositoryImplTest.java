package com.dymbia.sumaqagro.platform.iam.infrastructure.persistence.jpa.adapters;

import com.dymbia.sumaqagro.platform.iam.domain.model.aggregates.User;
import com.dymbia.sumaqagro.platform.iam.domain.model.entities.Role;
import com.dymbia.sumaqagro.platform.iam.domain.model.valueobjects.EmailAddress;
import com.dymbia.sumaqagro.platform.iam.domain.model.valueobjects.Roles;
import com.dymbia.sumaqagro.platform.iam.infrastructure.persistence.jpa.entities.RolePersistenceEntity;
import com.dymbia.sumaqagro.platform.iam.infrastructure.persistence.jpa.entities.UserPersistenceEntity;
import com.dymbia.sumaqagro.platform.iam.infrastructure.persistence.jpa.repositories.UserPersistenceRepository;
import com.dymbia.sumaqagro.platform.shared.infrastructure.events.DomainEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRepositoryImplTest {

    @Mock
    private UserPersistenceRepository userPersistenceRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private UserRepositoryImpl userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepositoryImpl(userPersistenceRepository, new DomainEventPublisher(eventPublisher));
    }

    private static UserPersistenceEntity persistedUser() {
        var entity = new UserPersistenceEntity();
        entity.setId(1L);
        entity.setEmail("ana@example.com");
        entity.setPasswordHash("hashedPassword");
        var role = new RolePersistenceEntity();
        role.setId(1L);
        role.setName(Roles.ROLE_FARMER);
        entity.setRoles(Set.of(role));
        return entity;
    }

    @Test
    void saveShouldPersistUserAndClearDomainEvents() {
        var user = new User(new EmailAddress("ana@example.com"), "hashedPassword", new Role(1L, Roles.ROLE_FARMER));
        when(userPersistenceRepository.save(any(UserPersistenceEntity.class))).thenReturn(persistedUser());

        var saved = userRepository.save(user);

        assertThat(saved.getId()).isEqualTo(1L);
        assertThat(saved.getEmail().value()).isEqualTo("ana@example.com");
        assertThat(user.domainEvents()).isEmpty();
    }

    @Test
    void findByEmailShouldReturnUserWhenFound() {
        when(userPersistenceRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(persistedUser()));

        var found = userRepository.findByEmail(new EmailAddress("ana@example.com"));

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(1L);
    }

    @Test
    void findByEmailShouldReturnEmptyWhenMissing() {
        when(userPersistenceRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThat(userRepository.findByEmail(new EmailAddress("missing@example.com"))).isEmpty();
    }
}
