package com.amazonaianalytics.auth;


import java.security.Principal;
import java.util.Optional;
import java.util.UUID;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin
@RestController
@RequestMapping("/api/auth")
public class AuthController {
  @Autowired
  AuthenticationManager authenticationManager;

  @Autowired
  UserService userService;

  @Autowired
  LoginService loginService;

  @Autowired
  PasswordEncoder encoder;

  @Autowired
  JwtUtils jwtUtils;

  @Autowired
  RefreshTokenService refreshTokenService;

  @PostMapping("/login")
  public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
    try {
      Authentication authentication = authenticationManager
              .authenticate(new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.password()));

      SecurityContextHolder.getContext().setAuthentication(authentication);

      UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

      String jwt = jwtUtils.generateJwtToken(userDetails);

//    List<String> roles = userDetails.getAuthorities().stream()
//            .map(GrantedAuthority::getAuthority).toList();

      RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());

      String userId = null;
      Optional<User> userByEmail = userService.getUserByEmail(userDetails.getEmail());
      if (userByEmail.isPresent()) {
        userId = userByEmail.get().getId().toString();
      }

      loginService.addLoginAttempt(userDetails.getEmail(), true);
      return ResponseEntity.ok(new LoginResponse(userDetails.getEmail(), jwt, refreshToken.getToken(),
              userId));
    } catch (AuthenticationException e) {
      loginService.addLoginAttempt(loginRequest.email(), false);
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Wrong username or password.");
    }
  }

  @PostMapping("/signup")
  public ResponseEntity<?> registerUser(@Valid @RequestBody UserDTO dto) {
    User user = UserConverter.toDomain(dto);
    try {
      userService.save(user);
      return ResponseEntity.status(HttpStatus.CREATED).build();
    } catch (DuplicateException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User with this email address " +
              "already exists");
    }
  }

  @PostMapping("/signout")
  public ResponseEntity<?> logoutUser() {
    UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    UUID userId = userDetails.getId();
    refreshTokenService.deleteByUserId(userId);
    return ResponseEntity.ok(new MessageResponse("Log out successful!"));
  }

  @PostMapping(value = "/password-reset")
  public ResponseEntity<?> passwordReset(@Valid @RequestBody PasswordResetRequest request) {
    Optional<User> userByEmail = userService.getUserByEmail(request.email());
    if (userByEmail.isPresent()) {
      String token = jwtUtils.generateTokenFromUsername(request.email());
      //emailService.sendPasswordResetEmail(request.email(), token);
      return ResponseEntity.ok().build();
    } else {
      return ResponseEntity.badRequest().build();
    }
  }

  @PostMapping("/changePassword")
  public ResponseEntity<?> changePassword(@Valid @RequestBody NewPasswordRequest request, Principal principal) {
    Optional<User> user =
            userService.getUserByEmail(principal.getName());
    if (user.isEmpty() || !principal.getName().equals(user.get().getEmailAddress())) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    } else {
      userService.updatePassword(user.get().getId(), request.password());
      return ResponseEntity.ok().build();
    }
  }

  @PostMapping("/refreshtoken")
  public ResponseEntity<?> refreshtoken(@Valid @RequestBody TokenRefreshRequest request) {
    String requestRefreshToken = request.getRefreshToken();

    return refreshTokenService.findByToken(requestRefreshToken)
            .map(refreshTokenService::verifyExpiration)
            .map(RefreshToken::getUserId)
            .map(userId -> {
              Optional<User> userOptional = userService.getUser(userId);
              if (userOptional.isEmpty()) {
                throw new TokenRefreshException(requestRefreshToken, "User not found");
              }
              return userOptional.get();
            })
            .map(user -> {
              String token = jwtUtils.generateTokenFromUsername(user.getEmailAddress());
              return ResponseEntity.ok(new TokenRefreshResponse(token, requestRefreshToken));
            })
            .orElseThrow(() -> new TokenRefreshException(requestRefreshToken,
                    "Refresh token is not in database!"));
  }
}
