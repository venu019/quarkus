package org.auth.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.auth.entity.User;

@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {

    public User findByEmail(String email) {
        return find("email", email).firstResult();
    }

    public boolean existsByEmail(String email) {
        return count("email", email) > 0;
    }

    public boolean existsByPhoneNo(String phoneNo) {
        return count("phoneNo", phoneNo) > 0;
    }

    public User findByResetToken(String token) {
        return find("resetToken", token).firstResult();
    }
}
