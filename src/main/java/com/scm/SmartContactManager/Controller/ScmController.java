package com.scm.SmartContactManager.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.scm.SmartContactManager.Entity.User;
import com.scm.SmartContactManager.Forms.UserForm;
import com.scm.SmartContactManager.Helper.Message;
import com.scm.SmartContactManager.Helper.MessageType;
import com.scm.SmartContactManager.Services.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class ScmController {

    private final UserService userService;

    @Autowired
    public ScmController(UserService userService) {
        this.userService = userService;
    }

    @RequestMapping({"/", "/home"})
    public String home(Model model) {
        return "home";
    }

    @RequestMapping("/about")
    public String aboutPage() {
        return "about";
    }

    @RequestMapping("/services")
    public String servicesPage() {
        return "services";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String signup(Model model) {
        model.addAttribute("userForm", new UserForm());
        return "signup";
    }

    @PostMapping("/do-register")
    public String processRegister(@Valid @ModelAttribute("userForm") UserForm userForm,
                                  BindingResult bindingResult,
                                  HttpSession session) {

        if (bindingResult.hasErrors()) {
            return "signup";
        }

        try {
            User user = User.builder()
                    .name(userForm.getName())
                    .email(userForm.getEmail())
                    .password(userForm.getPassword())
                    .about(userForm.getAbout())
                    .phoneNO(userForm.getPhone())
                    .profilePic("/images/telephone.png")
                    .enabled(true)
                    .build();

            userService.saveUser(user);

            session.setAttribute("message", Message.builder()
                    .content("Registration successful! Please log in.")
                    .type(MessageType.GREEN)
                    .build());

            return "redirect:/login";

        } catch (DataIntegrityViolationException e) {
            session.setAttribute("message", Message.builder()
                    .content("An account with this email already exists.")
                    .type(MessageType.RED)
                    .build());
            return "redirect:/signup";
        }
    }
}