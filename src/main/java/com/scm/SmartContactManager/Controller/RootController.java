package com.scm.SmartContactManager.Controller; // Adjust package name as needed

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.scm.SmartContactManager.Entity.User;
import com.scm.SmartContactManager.Services.UserService; // <-- Correct UserService import
import com.scm.SmartContactManager.Helper.Helper;

@ControllerAdvice // <-- Added '@' symbol
public class RootController { // <-- Added 'p' in public

    private Logger logger = LoggerFactory.getLogger(RootController.class);

    @Autowired
    private UserService userService; // <-- Fixed type from ExecutorService to UserService

    @ModelAttribute
    public void addLoggedInUserInformation(Model model, Authentication authentication) {
        if (authentication == null) {
            return;
        }

        String username = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(username);

        if (user != null) {
            model.addAttribute("loggedInUser", user);
        } else {
            logger.warn("User {} logged in but not found in DB. Adding null fallback.", username);
            model.addAttribute("loggedInUser", null);
        }
    }
}