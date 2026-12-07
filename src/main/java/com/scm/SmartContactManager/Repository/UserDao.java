package com.scm.SmartContactManager.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.scm.SmartContactManager.Entity.User;
@Repository
public interface UserDao extends JpaRepository<User,String>{
     Optional<User> findByEmail(String email);
     Optional<User> findByEmailAndPassword(String email,String password);
}
