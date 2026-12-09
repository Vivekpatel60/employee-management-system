
package com.EMS.ems.dto;

import jakarta.validation.constraints.NotBlank;

/** Login credentials submitted to the authentication API. */
public record LoginRequest(

        @NotBlank(message = "Username is required")
        String username,

        @NotBlank(message = "Password is required")
        String password

) {}
