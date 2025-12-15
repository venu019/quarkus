package org.auth.security;

import org.auth.entity.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import lombok.RequiredArgsConstructor;
import org.auth.repository.UserRepository;

import java.util.Optional;

@ApplicationScoped
@RequiredArgsConstructor
public class CustomUserDetailsService {

    @Inject
    UserRepository userRepository;

    public UserPrincipal loadUserByEmail(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("User not found with email: " + email);
        }
        return UserPrincipal.create(user);
    }

    public UserPrincipal loadUserById(Long id) {
        User user = User.findById(id);
        if (user == null) {
            throw new RuntimeException("User not found with id: " + id);
        }
        return UserPrincipal.create(user);
    }
}
