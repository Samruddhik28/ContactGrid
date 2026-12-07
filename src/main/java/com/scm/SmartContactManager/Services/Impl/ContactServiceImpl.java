package com.scm.SmartContactManager.Services.Impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.scm.SmartContactManager.Entity.Contact;
import com.scm.SmartContactManager.Entity.User;
import com.scm.SmartContactManager.Helper.ResourceNotFoundException;
import com.scm.SmartContactManager.Repository.ContactDao;
import com.scm.SmartContactManager.Services.ContactService;

@Service
public class ContactServiceImpl implements ContactService {

    @Autowired
    private ContactDao contactDao;

    @Override
    public Contact save(Contact contact) {
        String contactId = UUID.randomUUID().toString();
        contact.setId(contactId);
        return contactDao.save(contact);
    }

    @Override
    public Contact update(Contact contact) {
        Contact existingContact = contactDao.findById(contact.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with given id " + contact.getId()));

        existingContact.setName(contact.getName());
        existingContact.setEmail(contact.getEmail());
        existingContact.setPhoneNumber(contact.getPhoneNumber());
        existingContact.setAddress(contact.getAddress());
        existingContact.setDescription(contact.getDescription());
        existingContact.setPicture(contact.getPicture());
        existingContact.setFavorite(contact.isFavorite());
        existingContact.setWebsiteLink(contact.getWebsiteLink());
        existingContact.setLinkedLink(contact.getLinkedLink());

        return contactDao.save(existingContact);
    }

    @Override
    public List<Contact> getAll() {
        return contactDao.findAll();
    }

    @Override
    public Contact getById(String id) {
        return contactDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with given id " + id));
    }

    @Override
    public void delete(String id) {
        Contact contact = contactDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact not found with given id " + id));
        contactDao.delete(contact);
    }

    @Override
    public List<Contact> search(String name, String email, String phoneNumber) {
        return contactDao.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneNumberContaining(name, email, phoneNumber);
    }

    @Override
    public List<Contact> getByUserId(String userId) {
        return contactDao.findByUserId(userId);
    }

    @Override
    public Page<Contact> getByUser(User user, int page, int size, String sortBy, String direction) {
        Sort sort = "desc".equalsIgnoreCase(direction) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return contactDao.findByUser(user, pageable);
    }

    @Override
    public Page<Contact> searchByUser(User user, String keyword, int page, int size, String sortBy, String direction) {
        Sort sort = "desc".equalsIgnoreCase(direction) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return contactDao.searchByUserAndKeyword(user, keyword, pageable);
    }

    @Override
    public List<Contact> getAllByUser(User user) {
        return contactDao.findByUser(user);
    }

    @Override
    public long countByUser(User user) {
        return contactDao.countByUser(user);
    }

    @Override
    public long countFavoritesByUser(User user) {
        return contactDao.countByUserAndFavoriteTrue(user);
    }

    @Override
    public Page<Contact> searchByName(String nameKeyword, int page, int size, String sortBy, String direction, User user) {
        Sort sort = "desc".equalsIgnoreCase(direction) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return contactDao.findByUserAndNameContainingIgnoreCase(user, nameKeyword, pageable);
    }

    @Override
    public Page<Contact> searchByEmail(String emailKeyword, int page, int size, String sortBy, String direction, User user) {
        Sort sort = "desc".equalsIgnoreCase(direction) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return contactDao.findByUserAndEmailContainingIgnoreCase(user, emailKeyword, pageable);
    }

    @Override
    public Page<Contact> searchByPhoneNumber(String phoneNumberKeyword, int page, int size, String sortBy, String direction, User user) {
        Sort sort = "desc".equalsIgnoreCase(direction) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return contactDao.findByUserAndPhoneNumberContaining(user, phoneNumberKeyword, pageable);
    }
}