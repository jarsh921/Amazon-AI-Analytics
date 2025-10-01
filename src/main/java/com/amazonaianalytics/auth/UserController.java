package com.amazonaianalytics.auth;

import jakarta.inject.Inject;
import jakarta.persistence.OptimisticLockException;
import java.security.Principal;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Controller class for User. */
//@CrossOrigin
@RestController("userController")
public class UserController {
  private final UserService userService;
  private static final String USER_URL = "users";

  private static final Logger logger = LoggerFactory.getLogger(UserController.class);

  @Inject
  public UserController(
      @Qualifier("userService") UserService userService) {
    this.userService = userService;
  }

  @PutMapping(
      value = USER_URL + "/{userId}",
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<UserDTO> put(
      @PathVariable UUID userId, @RequestBody UserDTO dto,
      Errors errors, Principal principal) {
    Optional<User> userCheck =
            userService.getUser(userId);
    if (userCheck.isPresent() && !principal.getName().equals(userCheck.get().getEmailAddress())) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
    }

    if (errors.hasErrors() || !userId.equals(dto.getId())) {
      return ResponseEntity.badRequest().build();
    }

    Optional<User> returnDto;
    try {
      User user = UserConverter.toDomain(dto);
      returnDto = userService.update(userId, user);
      if (returnDto.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
      }
    } catch (OptimisticLockException | ObjectOptimisticLockingFailureException ex) {
      return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
    }

    return ResponseEntity.status(HttpStatus.OK)
        .body(UserConverter.toDto(returnDto.get()));
  }

  @GetMapping(
          value = {USER_URL + "/me"},
          produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<UserDTO> get(Principal principal) {
    Optional<User> user =
            userService.getUserByEmail(principal.getName());
    if (user.isPresent() && !principal.getName().equals(user.get().getEmailAddress())) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
    }
    return user
            .map(ol -> ResponseEntity.status(HttpStatus.OK).body(UserConverter.toDto(ol)))
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));
  }

//  @GetMapping(
//      value = {USER_URL + "/{userId}"},
//      produces = MediaType.APPLICATION_JSON_VALUE)
//  public ResponseEntity<UserDTO> get(@PathVariable UUID userId, Principal principal) {
//    Optional<User> user =
//        userService.getUser(userId);
//    if (user.isPresent() && !principal.getName().equals(user.get().getEmailAddress())) {
//      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
//    }
//    return user
//        .map(ol -> ResponseEntity.status(HttpStatus.OK).body(UserConverter.toDto(ol)))
//        .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));
//  }

  @DeleteMapping(
      value = USER_URL + "/{userId}",
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> delete(@PathVariable UUID userId, Principal principal) {
    Optional<User> user =
            userService.getUser(userId);
    if (user.isEmpty()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
    }
    if (!principal.getName().equals(user.get().getEmailAddress())) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
    }
    userService.delete(userId);
    return ResponseEntity.status(HttpStatus.OK).body(null);
  }
}
