package com.amazonaianalytics.auth;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface LoginAttemptRepository extends CrudRepository<LoginAttempt, UUID> {
  static final String FIND_RECENT = "SELECT * FROM LoginAttempt WHERE email = ?1 ORDER BY created_at DESC LIMIT 10";

  @Query(value=FIND_RECENT, nativeQuery = true)
  List<LoginAttempt> findRecent(String email);
}
