package com.agri.marketplace.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.agri.marketplace.entity.User;
import com.agri.marketplace.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
      this.userRepository = userRepository;
    }
    
    public Optional<User> findByEmail(String email) {
      return userRepository.findByEmail(email);
    }
    
    

}
