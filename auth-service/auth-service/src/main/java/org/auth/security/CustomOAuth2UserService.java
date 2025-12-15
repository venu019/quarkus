package org.auth.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.RequiredArgsConstructor;
import org.auth.entity.AuthProvider;
import org.auth.entity.User;
import org.auth.entity.UserRole;
import org.auth.entity.UserStatus;
import org.auth.repository.UserRepository;
import org.auth.security.UserPrincipal;

import java.util.Map;

@ApplicationScoped
@RequiredArgsConstructor
public class CustomOAuth2UserService {

    @Inject
    UserRepository userRepository;

    public UserPrincipal processOAuthUser(Map<String, Object> oAuthAttributes) {
        String email = (String) oAuthAttributes.get("email");
        String providerId = (String) oAuthAttributes.get("sub");
        String name = (String) oAuthAttributes.get("name");

        User user = userRepository.findByEmail(email);

        if (user != null) {
            // Update existing user's provider info
            if (!user.getProvider().equals(AuthProvider.GOOGLE)) {
                user.setProvider(AuthProvider.GOOGLE);
                user.setProviderId(providerId);
            }
        } else {
            // Register new user
            user = registerNewOAuthUser(email, providerId, name);
        }

        return UserPrincipal.create(user, oAuthAttributes);
    }

    private User registerNewOAuthUser(String email, String providerId, String name) {
        User user = new User();
        user.setProvider(AuthProvider.GOOGLE);
        user.setProviderId(providerId);
        user.setUsername(name);
        user.setEmail(email);
        user.setRole(UserRole.ROLE_USER);  // Fixed enum
        user.setStatus(UserStatus.AWAITING_DETAILS);

        userRepository.persist(user);  // Panache persist
        return user;
    }
}
