package com.amazonaianalytics;

import com.amazonaianalytics.auth.User;
import com.amazonaianalytics.auth.UserService;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("exampleDataService")
public class ExampleDataService {
  private final UserService userService;
  private static final Logger logger = LoggerFactory.getLogger(ExampleDataService.class);

  @Autowired
  public ExampleDataService(UserService userService) {
    this.userService = userService;
    // only add example data if it has not already been added
    Optional<User> userCheck = userService.getUserByEmail("user@test.com");
    if (userCheck.isEmpty()) {
      User user1 = new User();
      user1.setEmailAddress("user@test.com");
      user1.setPassword("test");
      this.userService.save(user1);
    }
    Optional<User> userCheck2 = userService.getUserByEmail("fieldsofprofit@test.com");
    if (userCheck2.isEmpty()) {
      User user1 = new User();
      user1.setEmailAddress("fieldsofprofit@test.com");
      user1.setPassword("warner");
      this.userService.save(user1);

    }
    Optional<User> userCheck3 = userService.getUserByEmail("amzpilots@test.com");
    if (userCheck3.isEmpty()) {
      User user1 = new User();
      user1.setEmailAddress("amzpilots@test.com");
      user1.setPassword("alex");
      this.userService.save(user1);

    }
  }
}
