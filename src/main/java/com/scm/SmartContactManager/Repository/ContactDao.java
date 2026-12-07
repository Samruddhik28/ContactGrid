package com.scm.SmartContactManager.Repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.scm.SmartContactManager.Entity.Contact;
import com.scm.SmartContactManager.Entity.User;

@Repository
public interface ContactDao extends JpaRepository<Contact, String> {

    Page<Contact> findByUser(User user, Pageable pageable);

    List<Contact> findByUser(User user);

    @Query("SELECT c FROM Contact c WHERE c.user.userId = :userId")
    List<Contact> findByUserId(@Param("userId") String userId);

    @Query("SELECT c FROM Contact c WHERE c.user = :user AND (" +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "c.phoneNumber LIKE CONCAT('%', :keyword, '%'))")
    Page<Contact> searchByUserAndKeyword(@Param("user") User user, @Param("keyword") String keyword, Pageable pageable);

    long countByUser(User user);

    long countByUserAndFavoriteTrue(User user);

    Page<Contact> findByUserAndNameContainingIgnoreCase(User user, String nameKeyword, Pageable pageable);

    Page<Contact> findByUserAndEmailContainingIgnoreCase(User user, String emailKeyword, Pageable pageable);

    Page<Contact> findByUserAndPhoneNumberContaining(User user, String phoneNumberKeyword, Pageable pageable);

    List<Contact> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneNumberContaining(
            String name, String email, String phoneNumber);
}