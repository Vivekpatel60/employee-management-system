
package com.EMS.ems.dto;

import java.util.List;

/** Authentication result returned after successful login. */
public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn,
        String username,
        List<String> roles
) {}
