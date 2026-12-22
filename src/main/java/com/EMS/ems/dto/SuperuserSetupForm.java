package com.EMS.ems.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SuperuserSetupForm(

        @NotBlank(message = "Username is required")
        @Pattern(
                regexp = "[a-zA-Z0-9_]{4,30}",
                message = "Username must contain 4-30 letters, numbers or underscores"
        )
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 10, max = 72, message = "Password must contain 10-72 characters")
        String password,

        @NotBlank(message = "Please confirm the password")
        String confirmPassword
) {
    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordConfirmationValid() {
        return password != null && password.equals(confirmPassword);
    }
}
