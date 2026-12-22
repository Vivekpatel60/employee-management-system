
package com.EMS.ems.dto;

import java.util.List;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn,
        String username,
        List<String> roles
) {}
