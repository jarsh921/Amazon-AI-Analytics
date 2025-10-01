package com.amazonaianalytics.auth;

import jakarta.validation.constraints.NotNull;

/** Converter class for User. */
public class UserConverter {
  private UserConverter() {}

  /**
   * Converts a User to a UserDTO.
   *
   * @param domain User
   * @return UserDTO
   */
  public static UserDTO toDto(final User domain) {
    if (domain == null) {
      return null;
    }
    UserDTO dto = new UserDTO();
    dto.setId(domain.getId());
    dto.setEmailAddress(domain.getEmailAddress());
    return dto;
  }

  /**
   * Converts a UserDTO to a User.
   *
   * @param dto UserDTO
   * @return User
   */
  public static User toDomain(final UserDTO dto) {
    if (dto == null) {
      return null;
    }
    User domain = new User();
    domain.setId(dto.getId());
    applyDTO(dto, domain);
    return domain;
  }

  /**
   * Updates an existing User with values from an UserDTO.
   *
   * @param dto UserDTO
   * @param domain User
   */
  @SuppressWarnings("AbbreviationAsWordInName")
  public static void applyDTO(@NotNull UserDTO dto, @NotNull User domain) {
    domain.setEmailAddress(dto.getEmailAddress());
    domain.setPassword(dto.getPassword());
  }
}
