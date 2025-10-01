package com.amazonaianalytics.auth;

import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Business logic for User. */
@Service("userService")
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  @Autowired
  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public Optional<User> save(User user) {
    String email = user.getEmailAddress();
    Optional<User> existingUser = userRepository.findByEmailAddress(email);
    if (existingUser.isPresent()) {
      throw new DuplicateException(String.format("User with the email address '%s' already exists.", email));
    }
    String hashedPassword = passwordEncoder.encode(user.getPassword());
    user.setPassword(hashedPassword);
    User savedUser = userRepository.save(user);
    return Optional.of(savedUser);
  }

  /**
   * Updates an existing User.
   *
   * @param userId userId of the User to update
   * @param user values used for updating
   * @return Optional containing the updated User. Empty Optional if the
   *     User cannot be found.
   */
  public Optional<User> update(
      UUID userId, User user) {
    Optional<User> existingUserOpt =
        localGetUser(userId);
    if (existingUserOpt.isEmpty()) {
      return Optional.empty();
    }

    User existingUser = existingUserOpt.get();
    existingUser.setEmailAddress(user.getEmailAddress());

    User updatedUser = userRepository.save(existingUser);

    return Optional.of(updatedUser);
  }

  public Optional<User> updatePassword(
          UUID userId, String password) {
    Optional<User> existingUserOpt =
            localGetUser(userId);
    if (existingUserOpt.isEmpty()) {
      return Optional.empty();
    }

    User existingUser = existingUserOpt.get();
    String hashedPassword = passwordEncoder.encode(password);
    existingUser.setPassword(hashedPassword);

    User updatedUser = userRepository.save(existingUser);

    return Optional.of(updatedUser);
  }

  /**
   * Deletes an User.
   *
   * @param userId userId of the User to delete
   * @return true if the User was successfully deleted
   */
  public boolean delete(UUID userId) {
    Optional<User> existingUser =
        localGetUser(userId);
    if (existingUser.isEmpty()) {
      return false;
    }

    userRepository.delete(existingUser.get());
    return true;
  }

  public Optional<User> getUser(UUID id) {
    return userRepository.findById(id);
  }

  public Optional<User> getUserByEmail(String email) {
    return userRepository.findByEmailAddress(email);
  }

  private Optional<User> localGetUser(UUID id) {
    return userRepository.findById(id);
  }
}
