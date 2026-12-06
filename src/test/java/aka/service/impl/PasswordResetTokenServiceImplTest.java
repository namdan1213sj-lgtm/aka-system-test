package aka.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import aka.model.PasswordResetToken;
import aka.model.User;
import aka.repository.PasswordResetTokenRepository;

@ExtendWith(MockitoExtension.class)
class PasswordResetTokenServiceImplTest {

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @InjectMocks
    private PasswordResetTokenServiceImpl tokenService;

    @Test
    @DisplayName("createTokenForUser() xóa token cũ, tạo UUID token mới có hạn ~15 phút và lưu lại")
    void createTokenForUser_deletesOldAndSavesNewToken() {
        User user = User.builder().id(1).username("teacher01").build();
        when(tokenRepository.save(any(PasswordResetToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LocalDateTime before = LocalDateTime.now();
        PasswordResetToken created = tokenService.createTokenForUser(user);
        LocalDateTime after = LocalDateTime.now();

        verify(tokenRepository).deleteByUser(user);
        verify(tokenRepository).save(created);
        assertNotNull(created.getToken());
        assertEquals(user, created.getUser());
        assertTrue(created.getExpiryDate().isAfter(before.plusMinutes(14)));
        assertTrue(created.getExpiryDate().isBefore(after.plusMinutes(16)));
    }

    @Test
    @DisplayName("isValidToken() trả về true khi token còn hạn và false khi hết hạn hoặc null")
    void isValidToken_checksExpiryAndNulls() {
        PasswordResetToken validToken = PasswordResetToken.builder()
                .expiryDate(LocalDateTime.now().plusMinutes(5))
                .build();
        PasswordResetToken expiredToken = PasswordResetToken.builder()
                .expiryDate(LocalDateTime.now().minusSeconds(1))
                .build();
        PasswordResetToken noExpiryToken = PasswordResetToken.builder().build();

        assertTrue(tokenService.isValidToken(validToken));
        assertFalse(tokenService.isValidToken(expiredToken));
        assertFalse(tokenService.isValidToken(noExpiryToken));
        assertFalse(tokenService.isValidToken(null));
    }

    @Test
    @DisplayName("deleteToken() và deleteByUser() bỏ qua khi tham số null")
    void deleteMethods_ignoreNulls() {
        tokenService.deleteToken(null);
        tokenService.deleteByUser(null);
        verifyNoInteractions(tokenRepository);

        User user = User.builder().id(1).build();
        PasswordResetToken token = PasswordResetToken.builder().id(2).build();
        tokenService.deleteToken(token);
        tokenService.deleteByUser(user);

        verify(tokenRepository).delete(token);
        verify(tokenRepository).deleteByUser(user);
    }

    @Test
    @DisplayName("getCooldownSecondsRemaining() trả về số giây còn lại khi vừa tạo token")
    void getCooldownSecondsRemaining_recentlyCreatedToken_returnsPositiveSeconds() {
        User user = User.builder().id(1).build();
        // Token được tạo cách đây ~10 giây => expiryDate = now + 15m - 10s
        PasswordResetToken latest = PasswordResetToken.builder()
                .user(user)
                .expiryDate(LocalDateTime.now().plusMinutes(15).minusSeconds(10))
                .build();
        when(tokenRepository.findByUser(user)).thenReturn(Optional.of(latest));

        long remaining = tokenService.getCooldownSecondsRemaining(user, 60);

        assertTrue(remaining >= 45 && remaining <= 50, "Expected ~50s remaining, got: " + remaining);
    }

    @Test
    @DisplayName("getCooldownSecondsRemaining() trả về 0 khi hết thời gian chờ hoặc chưa có token")
    void getCooldownSecondsRemaining_expiredCooldownOrMissing_returnsZero() {
        User user = User.builder().id(1).build();
        PasswordResetToken oldToken = PasswordResetToken.builder()
                .user(user)
                .expiryDate(LocalDateTime.now().plusMinutes(10)) // đã tạo 5 phút trước
                .build();

        when(tokenRepository.findByUser(user)).thenReturn(Optional.of(oldToken));
        assertEquals(0, tokenService.getCooldownSecondsRemaining(user, 60));

        when(tokenRepository.findByUser(user)).thenReturn(Optional.empty());
        assertEquals(0, tokenService.getCooldownSecondsRemaining(user, 60));
        assertEquals(0, tokenService.getCooldownSecondsRemaining(null, 60));
    }
}
