package com.scm.SmartContactManager.Controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.scm.SmartContactManager.Entity.User;
import com.scm.SmartContactManager.Helper.Helper;
import com.scm.SmartContactManager.Services.ContactService;
import com.scm.SmartContactManager.Services.UserService;

@Controller
@RequestMapping("/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final ContactService contactService;

    @Autowired
    public UserController(UserService userService, ContactService contactService) {
        this.userService = userService;
        this.contactService = contactService;
    }

    @GetMapping("/dashboard")
    public String userDashboard(Model model, Authentication authentication) {
        String email = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(email);

        if (user != null) {
            model.addAttribute("totalContacts", contactService.countByUser(user));
            model.addAttribute("favoriteContacts", contactService.countFavoritesByUser(user));
        } else {
            model.addAttribute("totalContacts", 0L);
            model.addAttribute("favoriteContacts", 0L);
        }

        model.addAttribute("title", "Dashboard - ContactGrid");
        return "user/dashboard";
    }

    @GetMapping("/profile")
    public String userProfile(Model model) {
        logger.info("Accessing User Profile Page");
        model.addAttribute("title", "User Profile - ContactGrid");
        return "user/profile";
    }
}