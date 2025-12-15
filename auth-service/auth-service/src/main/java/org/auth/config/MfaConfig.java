package org.auth.config;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

@ApplicationScoped
public class MfaConfig {

    @Produces
    @ApplicationScoped
    public GoogleAuthenticator googleAuthenticator() {
        return new GoogleAuthenticator();
    }
}
