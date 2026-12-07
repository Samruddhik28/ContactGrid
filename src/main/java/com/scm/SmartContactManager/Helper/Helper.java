package com.scm.SmartContactManager.Helper;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;

public class Helper {

    public static String getEmailOfLoggedInUser(Authentication authentication) {

        // Check if user authenticated via OAuth2 (Google / GitHub)
        if (authentication instanceof OAuth2AuthenticationToken oauth2Token) {

            OAuth2User oauthUser = oauth2Token.getPrincipal();
            String clientId = oauth2Token.getAuthorizedClientRegistrationId();

            if (clientId.equalsIgnoreCase("google")) {
                System.out.println("Getting email from Google");
                return oauthUser.getAttribute("email");

            } else if (clientId.equalsIgnoreCase("github")) {
                System.out.println("Getting email from GitHub");
                
                String email = oauthUser.getAttribute("email");
                if (email == null || email.isEmpty()) {
                    // Fallback to username@github.com if public email is not set on GitHub profile
                    email = oauthUser.getAttribute("login") + "@github.com";
                }
                return email;
            }
        }

        // Standard Email/Password login from local database
        System.out.println("Getting data from local database");
        return authentication.getName();
    }
}