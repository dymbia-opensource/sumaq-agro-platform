package com.dymbia.sumaqagro.platform.iam.application.internal.commandservices;

import com.dymbia.sumaqagro.platform.iam.application.internal.outboundservices.email.PasswordResetEmailSender;
import com.dymbia.sumaqagro.platform.iam.application.internal.outboundservices.hashing.HashingService;
import com.dymbia.sumaqagro.platform.iam.application.internal.outboundservices.tokens.PasswordResetTokenCodec;
import com.dymbia.sumaqagro.platform.iam.domain.model.aggregates.User;
import com.dymbia.sumaqagro.platform.iam.domain.model.commands.RequestPasswordResetCommand;
import com.dymbia.sumaqagro.platform.iam.domain.model.commands.ResetPasswordCommand;
import com.dymbia.sumaqagro.platform.iam.domain.model.entities.PasswordResetToken;
import com.dymbia.sumaqagro.platform.iam.domain.model.valueobjects.EmailAddress;
import com.dymbia.sumaqagro.platform.iam.domain.repositories.PasswordResetTokenRepository;
import com.dymbia.sumaqagro.platform.iam.domain.repositories.UserRepository;
import com.dymbia.sumaqagro.platform.shared.application.result.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.net.URI;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PasswordRecoveryCommandServiceImplTests {

    private static final EmailAddress EMAIL = new EmailAddress("farmer@sumaq.dev");
    private static final String RAW_TOKEN = "a".repeat(43);
    private static final String TOKEN_HASH = "ab".repeat(32);

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordResetTokenRepository tokenRepository = mock(PasswordResetTokenRepository.class);
    private final PasswordResetTokenCodec tokenCodec = mock(PasswordResetTokenCodec.class);
    private final HashingService hashingService = mock(HashingService.class);
    private final PasswordResetEmailSender sender = mock(PasswordResetEmailSender.class);
    @SuppressWarnings("unchecked")
    private final ObjectProvider<PasswordResetEmailSender> senders = mock(ObjectProvider.class);
    private final TransactionTemplate transaction = mock(TransactionTemplate.class);
    private final PasswordRecoveryCommandServiceImpl service = new PasswordRecoveryCommandServiceImpl(
            userRepository, tokenRepository, tokenCodec, hashingService, senders, transaction,
            URI.create("http://localhost:4200/iam/reset-password"));

    @BeforeEach
    void setUp() {
        when(transaction.execute(any())).thenAnswer(invocation ->
                invocation.<TransactionCallback<?>>getArgument(0).doInTransaction(mock(TransactionStatus.class)));
        when(senders.getIfAvailable()).thenReturn(sender);
        when(tokenCodec.generate()).thenReturn(RAW_TOKEN);
        when(tokenCodec.hash(anyString())).thenReturn(TOKEN_HASH);
    }

    @Test
    void requestingWithoutAnEmailSenderDoesNothing() {
        when(senders.getIfAvailable()).thenReturn(null);

        service.handle(new RequestPasswordResetCommand(EMAIL));

        verifyNoInteractions(userRepository, tokenRepository);
    }

    @Test
    void requestingForAnUnknownEmailSendsNothing() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        service.handle(new RequestPasswordResetCommand(EMAIL));

        verify(tokenRepository, never()).insert(any());
        verifyNoInteractions(sender);
    }

    @Test
    void requestingForAnAccountStoresTheTokenHashAndEmailsTheLink() {
        var user = mock(User.class);
        when(user.getId()).thenReturn(5L);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        service.handle(new RequestPasswordResetCommand(EMAIL));

        verify(tokenRepository).insert(any(PasswordResetToken.class));
        verify(sender).send(EMAIL, URI.create("http://localhost:4200/iam/reset-password?token=" + RAW_TOKEN));
    }

    @Test
    void resettingWithAShortPasswordIsAValidationError() {
        var result = service.handle(new ResetPasswordCommand(RAW_TOKEN, "short"));

        assertInstanceOf(Result.Failure.class, result);
        verifyNoInteractions(tokenRepository);
    }

    @Test
    void resettingWithAMalformedTokenIsAValidationError() {
        var result = service.handle(new ResetPasswordCommand("not-a-token", "NewPassword1"));

        assertInstanceOf(Result.Failure.class, result);
        verifyNoInteractions(tokenRepository);
    }

    @Test
    void resettingWithAValidTokenChangesThePassword() {
        var user = mock(User.class);
        when(user.getId()).thenReturn(5L);
        when(tokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(Optional.of(
                new PasswordResetToken(5L, TOKEN_HASH, Instant.now().plusSeconds(600))));
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(hashingService.encode("NewPassword1")).thenReturn("new-hash");
        when(tokenRepository.consumeIfUsable(any(), any())).thenReturn(true);

        var result = service.handle(new ResetPasswordCommand(RAW_TOKEN, "NewPassword1"));

        assertEquals(5L, assertInstanceOf(Result.Success.class, result).value());
        verify(user).changePasswordHash("new-hash");
        verify(userRepository).save(user);
    }
}