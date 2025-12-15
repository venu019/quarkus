package org.auth.service;

import io.quarkus.security.credential.PasswordCredential;
import org.auth.dto.LoginRequest;
import org.auth.dto.RegisterRequest;
import org.auth.entity.AuthProvider;
import org.auth.entity.User;
import org.auth.entity.UserRole;
import org.auth.entity.UserStatus;
import org.auth.exception.DuplicateResourceException;
import org.auth.repository.UserRepository;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey; // correct package[web:116][web:52]

import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.identity.IdentityProviderManager;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.request.AuthenticationRequest;
import io.quarkus.security.identity.request.UsernamePasswordAuthenticationRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.mindrot.jbcrypt.BCrypt;

@ApplicationScoped
public class AuthService {

    @Inject
    UserRepository userRepository;

    @Inject
    IdentityProviderManager identityProviderManager;

    @Inject
    MfaService mfaService; // make sure you have this bean implemented

    @Transactional
    public User registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new DuplicateResourceException("Error: Email is already in use!");
        }
        if (userRepository.existsByPhoneNo(registerRequest.getPhoneNo())) {
            throw new DuplicateResourceException("Error: Phone number is already in use!");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPhoneNo(registerRequest.getPhoneNo());
        user.setPasswordHash(BCrypt.hashpw(registerRequest.getPassword(), BCrypt.gensalt()));
        user.setRole(UserRole.ROLE_USER);
        user.setProvider(AuthProvider.LOCAL);
        user.setStatus(UserStatus.AWAITING_DETAILS);

        userRepository.persist(user);
        return user;
    }

    public SecurityIdentity authenticateUser(LoginRequest loginRequest) {
        AuthenticationRequest authRequest =
                new UsernamePasswordAuthenticationRequest(
                        loginRequest.getEmail(),
                        new PasswordCredential(loginRequest.getPassword().toCharArray())                );

        SecurityIdentity identity = identityProviderManager.authenticateBlocking(authRequest);

        if (identity.isAnonymous()) {
            throw new AuthenticationFailedException("Invalid credentials");
        }

        return identity;
    }

    @Transactional
    public String initiateMfaSetup(String userEmail) {
        // Adjust repository to return User, not Optional<User>, or call .orElseThrow() here
        User user = userRepository.findByEmail(userEmail);

        GoogleAuthenticatorKey key = mfaService.generateNewSecret();

        user.setMfaSecret(key.getKey());
        // Panache tracks entity; changes are flushed on transaction commit.

        return mfaService.generateQrCodeImageUri(key, user.getEmail(), "MyBankingApp");
    }

    @Transactional
    public void finalizeMfaSetup(String userEmail, int verificationCode) {
        User user = userRepository.findByEmail(userEmail);

        if (mfaService.isOtpValid(user.getMfaSecret(), verificationCode)) {
            user.setMfaEnabled(true);
        } else {
            user.setMfaSecret(null);
            throw new AuthenticationFailedException("Invalid verification code. Please try again.");
        }
    }
}
