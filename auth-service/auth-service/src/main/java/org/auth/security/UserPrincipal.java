package org.auth.security;

import org.auth.entity.User;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class UserPrincipal {
    private Long id;
    private String email;
    private String password;
    private Collection<String> authorities;  // Simplified to String roles
    private Map<String, Object> attributes;

    public UserPrincipal(Long id, String email, String password, Collection<String> authorities) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
    }

    public static UserPrincipal create(User user) {
        List<String> authorities = Collections.singletonList(user.getRole().name());
        return new UserPrincipal(user.getId(), user.getEmail(), user.getPasswordHash(), authorities);
    }

    public static UserPrincipal create(User user, Map<String, Object> attributes) {
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        userPrincipal.setAttributes(attributes);
        return userPrincipal;
    }

    // Getters
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Collection<String> getAuthorities() { return authorities; }
    public Map<String, Object> getAttributes() { return attributes; }
    public void setAttributes(Map<String, Object> attributes) { this.attributes = attributes; }

    // JWT claims helpers
    public String getRole() {
        return authorities.stream().findFirst().orElse("USER");
    }
}
