package com.dymbia.sumaqagro.platform.iam.application.internal.commandservices;

import com.dymbia.sumaqagro.platform.iam.application.commandservices.PasswordRecoveryCommandService;
import com.dymbia.sumaqagro.platform.iam.application.internal.outboundservices.email.PasswordResetEmailSender;
import com.dymbia.sumaqagro.platform.iam.application.internal.outboundservices.hashing.HashingService;
import com.dymbia.sumaqagro.platform.iam.application.internal.outboundservices.tokens.PasswordResetTokenCodec;
import com.dymbia.sumaqagro.platform.iam.domain.model.commands.RequestPasswordResetCommand;
import com.dymbia.sumaqagro.platform.iam.domain.model.commands.ResetPasswordCommand;
import com.dymbia.sumaqagro.platform.iam.domain.model.entities.PasswordResetToken;
import com.dymbia.sumaqagro.platform.iam.domain.repositories.PasswordResetTokenRepository;
import com.dymbia.sumaqagro.platform.iam.domain.repositories.UserRepository;
import com.dymbia.sumaqagro.platform.shared.application.result.ApplicationError;
import com.dymbia.sumaqagro.platform.shared.application.result.Result;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Implementation of {@link PasswordRecoveryCommandService}.
 * <p>
 * It issues single-use recovery tokens, emails the recovery link and resets the password
 * with a valid token. Only the hash of each token is stored.
 * </p>
 */
@Service
public class PasswordRecoveryCommandServiceImpl implements PasswordRecoveryCommandService {

    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(30);
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_BCRYPT_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordResetTokenCodec tokenCodec;
    private final HashingService hashingService;
    private final ObjectProvider<PasswordResetEmailSender> senders;
    private final TransactionTemplate transaction;
    private final URI frontendUrl;

    public PasswordRecoveryCommandServiceImpl(
            UserRepository userRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordResetTokenCodec tokenCodec,
            HashingService hashingService,
            ObjectProvider<PasswordResetEmailSender> senders,
            TransactionTemplate transaction,
            @Value("${iam.password-reset.frontend-url}") URI frontendUrl
    ) {
        this.userRepository = userRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.tokenCodec = tokenCodec;
        this.hashingService = hashingService;
        this.senders = senders;
        this.transaction = transaction;
        this.frontendUrl = frontendUrl;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The token is stored in its own transaction and the email is sent after it commits,
     * so a slow email provider never keeps a database transaction open. When the email
     * does not belong to an account, nothing is sent.
     * </p>
     */
    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public Result<Boolean, ApplicationError> handle(RequestPasswordResetCommand command) {
        var sender = senders.getIfAvailable();
        if (sender == null) {
            return Result.success(false);
        }
        try {
            var token = issueToken(command);
            token.ifPresent(value -> {
                var link = UriComponentsBuilder.fromUri(frontendUrl)
                        .queryParam("token", value)
                        .build(true)
                        .toUri();
                sender.send(command.email(), link);
            });
            return Result.success(token.isPresent());
        } catch (RuntimeException e) {
            return Result.failure(ApplicationError.unexpected("request-password-reset", e.getMessage()));
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * The password changes and the token is consumed in the same transaction, so a token
     * can only be used once.
     * </p>
     */
    @Override
    @Transactional
    public Result<Long, ApplicationError> handle(ResetPasswordCommand command) {
        String password = command.newPassword();
        if (password == null || password.isBlank() || password.length() < MIN_PASSWORD_LENGTH
                || password.getBytes(StandardCharsets.UTF_8).length > MAX_BCRYPT_PASSWORD_BYTES) {
            return Result.failure(ApplicationError.validationError(
                    "newPassword", "The password must have at least 8 characters and at most 72 UTF-8 bytes"));
        }

        String rawToken = command.token();
        if (rawToken == null || !rawToken.matches("[A-Za-z0-9_-]{43}")) {
            return invalidToken();
        }

        String tokenHash = tokenCodec.hash(rawToken);
        var token = passwordResetTokenRepository.findByTokenHash(tokenHash);
        if (token.isEmpty() || !token.get().canBeUsedAt(Instant.now())) {
            return invalidToken();
        }

        var user = userRepository.findById(token.get().getUserId());
        if (user.isEmpty()) {
            return invalidToken();
        }

        String newPasswordHash = hashingService.encode(password);
        if (!passwordResetTokenRepository.consumeIfUsable(tokenHash, Instant.now())) {
            return invalidToken();
        }

        var account = user.get();
        account.changePasswordHash(newPasswordHash);
        userRepository.save(account);
        return Result.success(account.getId());
    }

    /**
     * Stores a new token for the account of the email, if there is one.
     *
     * @param command the recovery request
     * @return the raw token, only used to build the emailed link
     */
    private Optional<String> issueToken(RequestPasswordResetCommand command) {
        return transaction.execute(status -> userRepository.findByEmail(command.email()).map(user -> {
            String rawToken = tokenCodec.generate();
            passwordResetTokenRepository.insert(new PasswordResetToken(
                    user.getId(), tokenCodec.hash(rawToken), Instant.now().plus(TOKEN_LIFETIME)));
            return rawToken;
        }));
    }

    private Result<Long, ApplicationError> invalidToken() {
        return Result.failure(ApplicationError.validationError(
                "token", "The password reset link is invalid or has expired"));
    }
}