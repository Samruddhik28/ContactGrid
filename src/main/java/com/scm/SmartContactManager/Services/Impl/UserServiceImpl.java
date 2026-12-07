package com.scm.SmartContactManager.Services.Impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.scm.SmartContactManager.Entity.User;
import com.scm.SmartContactManager.Helper.ResourceNotFoundException;
import com.scm.SmartContactManager.Repository.UserDao;
import com.scm.SmartContactManager.Services.UserService;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDao userDao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User saveUser(User user) {
        String userId = UUID.randomUUID().toString();
        user.setUserId(userId);

        // Check if raw password needs encoding (only encode if not already BCrypt hashed)
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            if (!user.getPassword().startsWith("$2a$") && !user.getPassword().startsWith("$2b$")) {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            }
        }

        user.setEnabled(true);
        user.setEmailVerified(true);

        return userDao.save(user);
    }

    @Override
    public Optional<User> getUserById(String id) {
        return userDao.findById(id);
    }

    @Override
    public Optional<User> updateUser(User user) {
        User existingUser = userDao.findById(user.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + user.getUserId()));

        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            if (!user.getPassword().startsWith("$2a$") && !user.getPassword().startsWith("$2b$")) {
                existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
            } else {
                existingUser.setPassword(user.getPassword());
            }
        }
        existingUser.setPhoneNO(user.getPhoneNO());
        existingUser.setAbout(user.getAbout());
        existingUser.setProfilePic(user.getProfilePic());
        existingUser.setEnabled(user.isEnabled());
        existingUser.setEmailVerified(user.isEmailVerified());
        existingUser.setPhoneVerified(user.isPhoneVerified());

        return Optional.of(userDao.save(existingUser));
    }

    @Override
    public void deleteUser(String id) {
        User existingUser = userDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        userDao.delete(existingUser);
    }

    @Override
    public boolean isUserExist(String userId) {
        return userDao.existsById(userId);
    }

    @Override
    public boolean isUserExistByEmail(String email) {
        return userDao.findByEmail(email).isPresent();
    }

    @Override
    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    @Override
    public User getUserByEmail(String email) {
        // Return null if not present so RootController's null check works properly
        return userDao.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}