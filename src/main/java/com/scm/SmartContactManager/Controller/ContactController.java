package com.scm.SmartContactManager.Controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.scm.SmartContactManager.Entity.Contact;
import com.scm.SmartContactManager.Entity.User;
import com.scm.SmartContactManager.Forms.ContactForm;
import com.scm.SmartContactManager.Helper.Helper;
import com.scm.SmartContactManager.Helper.Message;
import com.scm.SmartContactManager.Helper.MessageType;
import com.scm.SmartContactManager.Services.ContactService;
import com.scm.SmartContactManager.Services.ImageService;
import com.scm.SmartContactManager.Services.UserService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/user/contacts")
public class ContactController {

    private static final Logger logger = LoggerFactory.getLogger(ContactController.class);

    private final ContactService contactService;
    private final ImageService imageService;
    private final UserService userService;

    @Autowired
    public ContactController(ContactService contactService, ImageService imageService, UserService userService) {
        this.contactService = contactService;
        this.imageService = imageService;
        this.userService = userService;
    }

    // 1. Render Add Contact View
    @GetMapping("/add")
    public String addContactForm(Model model) {
        model.addAttribute("title", "Add Contact");
        model.addAttribute("contactForm", new ContactForm());
        return "user/add_contact";
    }

    // 2. Process Add Contact Form Submission
    @PostMapping("/add")
    public String saveContact(
            @Valid @ModelAttribute("contactForm") ContactForm contactForm,
            BindingResult bindingResult,
            Authentication authentication,
            HttpSession session) {

        if (bindingResult.hasErrors()) {
            logger.warn("Validation errors while adding contact: {}", bindingResult.getAllErrors());
            session.setAttribute("message", new Message("Please correct the errors in the form.", MessageType.RED));
            return "user/add_contact";
        }

        String userEmail = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(userEmail);

        String fileURL = null;
        if (contactForm.getContactImage() != null && !contactForm.getContactImage().isEmpty()) {
            fileURL = imageService.uploadImage(contactForm.getContactImage());
        }

        Contact contact = new Contact();
        contact.setName(contactForm.getName());
        contact.setFavorite(contactForm.isFavorite());
        contact.setEmail(contactForm.getEmail());
        contact.setPhoneNumber(contactForm.getPhoneNumber());
        contact.setAddress(contactForm.getAddress());
        contact.setDescription(contactForm.getDescription());
        contact.setUser(user);
        contact.setWebsiteLink(contactForm.getWebsiteLink());
        contact.setLinkedLink(contactForm.getLinkedInLink());
        contact.setPicture(fileURL);

        contactService.save(contact);
        logger.info("Saved contact '{}' for user '{}'", contactForm.getName(), userEmail);

        session.setAttribute("message", new Message("Contact added successfully!", MessageType.GREEN));
        return "redirect:/user/contacts/add";
    }
    
    
    @org.springframework.web.bind.annotation.ExceptionHandler(com.scm.SmartContactManager.Helper.ResourceNotFoundException.class)
    public String handleNotFound(HttpSession session) {
        session.setAttribute("message", new Message("Contact not found.", MessageType.RED));
        return "redirect:/user/contacts";
    }

    // 3. Render Contacts Table with Pagination
    @GetMapping
    public String viewContacts(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(value = "direction", defaultValue = "asc") String direction,
            Model model,
            Authentication authentication) {

        String email = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(email);

        if (user != null) {
            Page<Contact> pageOfContacts = contactService.getByUser(user, page, size, sortBy, direction);
            model.addAttribute("pageOfContacts", pageOfContacts);
        } else {
            model.addAttribute("pageOfContacts", Page.empty());
        }

        model.addAttribute("pageSize", size);
        return "user/contacts";
    }

    // 4. Search Contacts by Name, Email, or Phone
    @GetMapping("/search")
    public String searchContacts(
            @RequestParam(value = "keyword", defaultValue = "") String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "sortBy", defaultValue = "name") String sortBy,
            @RequestParam(value = "direction", defaultValue = "asc") String direction,
            Model model,
            Authentication authentication) {

        String email = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(email);

        if (user != null && !keyword.trim().isEmpty()) {
            Page<Contact> pageOfContacts = contactService.searchByUser(user, keyword.trim(), page, size, sortBy, direction);
            model.addAttribute("pageOfContacts", pageOfContacts);
        } else if (user != null) {
            return "redirect:/user/contacts";
        } else {
            model.addAttribute("pageOfContacts", Page.empty());
        }

        model.addAttribute("keyword", keyword);
        model.addAttribute("pageSize", size);
        return "user/contacts";
    }

    // 5. Open Edit Contact Form
    @GetMapping("/view/{id}")
    public String updateContactFormView(
            @PathVariable("id") String id,
            Model model,
            Authentication authentication,
            HttpSession session) {

        String email = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(email);
        Contact contact = contactService.getById(id);

        if (contact == null || user == null || !contact.getUser().getUserId().equals(user.getUserId())) {
            session.setAttribute("message", new Message("Contact not found or unauthorized access.", MessageType.RED));
            return "redirect:/user/contacts";
        }

        ContactForm contactForm = new ContactForm();
        contactForm.setName(contact.getName());
        contactForm.setEmail(contact.getEmail());
        contactForm.setPhoneNumber(contact.getPhoneNumber());
        contactForm.setAddress(contact.getAddress());
        contactForm.setDescription(contact.getDescription());
        contactForm.setFavorite(contact.isFavorite());
        contactForm.setWebsiteLink(contact.getWebsiteLink());
        contactForm.setLinkedInLink(contact.getLinkedLink());

        model.addAttribute("contactForm", contactForm);
        model.addAttribute("contactId", id);
        model.addAttribute("existingPicture", contact.getPicture());
        return "user/update_contact";
    }

    // 6. Process Edit Contact Form Submission
    @PostMapping("/update/{id}")
    public String updateContact(
            @PathVariable("id") String id,
            @Valid @ModelAttribute("contactForm") ContactForm contactForm,
            BindingResult bindingResult,
            Model model,
            Authentication authentication,
            HttpSession session) {

        String email = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(email);
        Contact existingContact = contactService.getById(id);

        if (existingContact == null || user == null || !existingContact.getUser().getUserId().equals(user.getUserId())) {
            session.setAttribute("message", new Message("Unauthorized update attempt.", MessageType.RED));
            return "redirect:/user/contacts";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("contactId", id);
            model.addAttribute("existingPicture", existingContact.getPicture());
            return "user/update_contact";
        }

        existingContact.setName(contactForm.getName());
        existingContact.setEmail(contactForm.getEmail());
        existingContact.setPhoneNumber(contactForm.getPhoneNumber());
        existingContact.setAddress(contactForm.getAddress());
        existingContact.setDescription(contactForm.getDescription());
        existingContact.setFavorite(contactForm.isFavorite());
        existingContact.setWebsiteLink(contactForm.getWebsiteLink());
        existingContact.setLinkedLink(contactForm.getLinkedInLink());

        if (contactForm.getContactImage() != null && !contactForm.getContactImage().isEmpty()) {
            String newImageUrl = imageService.uploadImage(contactForm.getContactImage());
            existingContact.setPicture(newImageUrl);
        }

        contactService.update(existingContact);
        session.setAttribute("message", new Message("Contact updated successfully!", MessageType.GREEN));
        return "redirect:/user/contacts";
    }

    // 7. Delete Contact Endpoint
    @GetMapping("/delete/{id}")
    public String deleteContact(
            @PathVariable("id") String id,
            HttpSession session,
            Authentication authentication) {

        try {
            String email = Helper.getEmailOfLoggedInUser(authentication);
            User user = userService.getUserByEmail(email);
            Contact contact = contactService.getById(id);

            if (contact != null && user != null && contact.getUser().getUserId().equals(user.getUserId())) {
                contactService.delete(id);
                session.setAttribute("message", new Message("Contact deleted successfully!", MessageType.GREEN));
            } else {
                session.setAttribute("message", new Message("Unauthorized access or contact not found.", MessageType.RED));
            }
        } catch (Exception e) {
            logger.error("Error deleting contact ID: {}", id, e);
            session.setAttribute("message", new Message("Error occurred while deleting contact.", MessageType.RED));
        }

        return "redirect:/user/contacts";
    }

    // 8. Export User Contacts to CSV
    @GetMapping("/export")
    public void exportContactsToCsv(HttpServletResponse response, Authentication authentication) throws IOException {
        String email = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(email);

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"ContactGrid_Contacts.csv\"");

        try (PrintWriter writer = response.getWriter()) {
            writer.println("Name,Email,Phone Number,Address,Favorite,Website,LinkedIn");
            if (user != null) {
                List<Contact> contacts = contactService.getAllByUser(user);
                for (Contact c : contacts) {
                    writer.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                            escapeCsv(c.getName()),
                            escapeCsv(c.getEmail()),
                            escapeCsv(c.getPhoneNumber()),
                            escapeCsv(c.getAddress()),
                            c.isFavorite() ? "Yes" : "No",
                            escapeCsv(c.getWebsiteLink()),
                            escapeCsv(c.getLinkedLink()));
                }
            }
        }
    }

    // 9. REST Endpoint for JS Modal Data
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Contact> getContactDetails(@PathVariable("id") String id, Authentication authentication) {
        String email = Helper.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(email);
        Contact contact = contactService.getById(id);

        if (contact != null && user != null && contact.getUser().getUserId().equals(user.getUserId())) {
            return ResponseEntity.ok(contact);
        }
        return ResponseEntity.notFound().build();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
}