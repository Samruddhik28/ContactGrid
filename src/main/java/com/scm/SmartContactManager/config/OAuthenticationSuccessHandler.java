package com.scm.SmartContactManager.config;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

// Updated imports to match your Provider enum
import com.scm.SmartContactManager.Entity.Provider;
import com.scm.SmartContactManager.Entity.User;
import com.scm.SmartContactManager.Services.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger logger = LoggerFactory.getLogger(OAuthenticationSuccessHandler.class);

    @Autowired
    @Lazy
    private UserService userService;

    @Autowired
    @Lazy
    private PasswordEncoder passwordEncoder;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        logger.info("OAuth2 Authentication Successful");

        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        String authorizedClientRegistrationId = oauthToken.getAuthorizedClientRegistrationId();

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();

        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setRoleList(List.of("ROLE_USER"));
        user.setEmailVerified(true);
        user.setEnabled(true);
        user.setPassword(passwordEncoder.encode("OAuth2_User_Secret_Password"));

        // Process Provider-Specific Attributes
        if ("google".equalsIgnoreCase(authorizedClientRegistrationId)) {
            user.setEmail(oauthUser.getAttribute("email"));
            user.setName(oauthUser.getAttribute("name"));
            user.setProfilePic(oauthUser.getAttribute("picture"));
            user.setProviderUserId(oauthUser.getName());
            
            // Updated from Providers.GOOGLE to Provider.GOOGLE
            user.setProvider(Provider.GOOGLE); 
            user.setAbout("This user account was created using Google OAuth.");

        } else if ("github".equalsIgnoreCase(authorizedClientRegistrationId)) {
            String email = oauthUser.getAttribute("email") != null 
                ? oauthUser.getAttribute("email").toString()
                : oauthUser.getAttribute("login").toString() + "@github.com";
            
            String name = oauthUser.getAttribute("name") != null 
                ? oauthUser.getAttribute("name").toString() 
                : oauthUser.getAttribute("login").toString();

            user.setEmail(email);
            user.setName(name);
            user.setProfilePic(oauthUser.getAttribute("avatar_url"));
            user.setProviderUserId(oauthUser.getName());
            
            // Updated from Providers.GITHUB to Provider.GITHUB
            user.setProvider(Provider.GITHUB); 
            user.setAbout("This user account was created using GitHub OAuth.");
        } else {
            logger.warn("Unknown OAuth2 Provider detected: {}", authorizedClientRegistrationId);
            new DefaultRedirectStrategy().sendRedirect(request, response, "/login?error=unknown_provider");
            return;
        }

        // Save OAuth user to database if they don't exist yet
        boolean isUserExist = userService.isUserExistByEmail(user.getEmail());
        if (!isUserExist) {
            userService.saveUser(user);
            logger.info("New OAuth2 User saved to database: {}", user.getEmail());
        } else {
            logger.info("OAuth2 User already exists in database: {}", user.getEmail());
        }

        // Redirect user to the profile page
        new DefaultRedirectStrategy().sendRedirect(request, response, "/user/profile");
    }
}