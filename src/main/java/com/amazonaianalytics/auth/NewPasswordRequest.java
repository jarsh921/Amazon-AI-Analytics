package com.amazonaianalytics.auth;

import jakarta.validation.constraints.NotBlank;

public record NewPasswordRequest(
    @NotBlank(message = "Password cannot be blank")
    //@Size(min = 6, max = 20, message = "Password must be between 6 and 20 characters")
    String password) {

}
