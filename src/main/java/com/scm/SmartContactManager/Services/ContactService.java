package com.scm.SmartContactManager.Services;

import java.util.List;
import org.springframework.data.domain.Page;
import com.scm.SmartContactManager.Entity.Contact;
import com.scm.SmartContactManager.Entity.User;

public interface ContactService {

    Contact save(Contact contact);

    Contact update(Contact contact);

    List<Contact> getAll();

    Contact getById(String id);

    void delete(String id);

    List<Contact> search(String name, String email, String phoneNumber);

    List<Contact> getByUserId(String userId);

    Page<Contact> getByUser(User user, int page, int size, String sortBy, String direction);

    // Unified keyword search across name, email, and phone number
    Page<Contact> searchByUser(User user, String keyword, int page, int size, String sortBy, String direction);

    // Fetch all contacts for a user (used for CSV export)
    List<Contact> getAllByUser(User user);

    // Dashboard metrics
    long countByUser(User user);

    long countFavoritesByUser(User user);

    // Search contacts by specific field with pagination
    Page<Contact> searchByName(String nameKeyword, int page, int size, String sortBy, String direction, User user);

    Page<Contact> searchByEmail(String emailKeyword, int page, int size, String sortBy, String direction, User user);

    Page<Contact> searchByPhoneNumber(String phoneNumberKeyword, int page, int size, String sortBy, String direction, User user);
}