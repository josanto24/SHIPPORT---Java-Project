package com.shipportmanagement.service;

import com.shipportmanagement.controller.AuthenticationController;
import com.shipportmanagement.exception.OperationalApiException;
import com.shipportmanagement.model.User;
import com.shipportmanagement.model.UserRole;
import com.shipportmanagement.repository.UserRepository;
import com.shipportmanagement.security.BcryptSha256PasswordEncoder;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AuthenticationServiceTest {

    @Test
    void passwordChangeVerifiesCurrentPasswordAndStoresOnlyEncodedValue() {
        UserRepository users = mock(UserRepository.class);
        UserOperations userOperations = mock(UserOperations.class);
        BcryptSha256PasswordEncoder encoder = new BcryptSha256PasswordEncoder();
        AuthenticationService service = new AuthenticationService(users, userOperations, encoder);
        String oldHash = encoder.encode("current-pass");
        User account = new User("Current Admin", "admin", oldHash, UserRole.ADMIN);
        when(users.findByUsernameIgnoreCase("admin")).thenReturn(Optional.of(account));

        service.changePassword("admin", "current-pass", "new-pass-123", "new-pass-123");

        assertTrue(encoder.isEncoded(account.getPassword()));
        assertTrue(encoder.matches("new-pass-123", account.getPassword()));
        assertFalse("new-pass-123".equals(account.getPassword()));
        verify(users).save(account);
    }

    @Test
    void passwordChangeRejectsIncorrectCurrentPasswordWithoutSaving() {
        UserRepository users = mock(UserRepository.class);
        BcryptSha256PasswordEncoder encoder = mock(BcryptSha256PasswordEncoder.class);
        AuthenticationService service = new AuthenticationService(users, mock(UserOperations.class), encoder);
        User account = new User("Ship User", "ship-user", "existing-hash", UserRole.USER);
        when(users.findByUsernameIgnoreCase("ship-user")).thenReturn(Optional.of(account));
        when(encoder.matches("wrong-current", "existing-hash")).thenReturn(false);

        OperationalApiException error = assertThrows(OperationalApiException.class,
                () -> service.changePassword("ship-user", "wrong-current", "new-pass-123", "new-pass-123"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verify(users, never()).save(account);
    }

    @Test
    void passwordChangeRejectsMismatchedConfirmationBeforeLoadingAccount() {
        UserRepository users = mock(UserRepository.class);
        AuthenticationService service = new AuthenticationService(users, mock(UserOperations.class),
                mock(BcryptSha256PasswordEncoder.class));

        OperationalApiException error = assertThrows(OperationalApiException.class,
                () -> service.changePassword("admin", "current-pass", "new-pass-123", "different-pass"));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verifyNoInteractions(users);
    }

    @Test
    void passwordEndpointUsesOnlyTheAuthenticatedSessionIdentity() {
        AuthenticationService auth = mock(AuthenticationService.class);
        AuthenticationSessionService sessions = mock(AuthenticationSessionService.class);
        AuthenticationController controller = new AuthenticationController(auth, sessions);
        HttpSession session = mock(HttpSession.class);
        when(sessions.hasValidRole(session)).thenReturn(true);
        when(session.getAttribute("username")).thenReturn("session-user");

        controller.changePassword(new AuthenticationController.PasswordChangeRequest(
                "current-pass", "new-pass-123", "new-pass-123"), session);

        verify(auth).changePassword("session-user", "current-pass", "new-pass-123", "new-pass-123");
    }

    @Test
    void passwordEndpointRejectsUnauthenticatedSessions() {
        AuthenticationService auth = mock(AuthenticationService.class);
        AuthenticationSessionService sessions = mock(AuthenticationSessionService.class);
        AuthenticationController controller = new AuthenticationController(auth, sessions);

        OperationalApiException error = assertThrows(OperationalApiException.class,
                () -> controller.changePassword(new AuthenticationController.PasswordChangeRequest(
                        "current-pass", "new-pass-123", "new-pass-123"), null));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatus());
        verifyNoInteractions(auth);
    }
}
