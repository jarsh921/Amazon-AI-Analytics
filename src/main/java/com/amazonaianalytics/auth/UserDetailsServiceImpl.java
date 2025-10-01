package com.amazonaianalytics.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
  @Autowired
  UserRepository userRepository;

  @Override
  public UserDetails loadUserByUsername(String email) {

    User user = userRepository.findByEmailAddress(email).orElseThrow(() ->
            new NotFoundException(String.format("User does not exist, email: %s", email)));

    return UserDetailsImpl.build(user);
  }
}
