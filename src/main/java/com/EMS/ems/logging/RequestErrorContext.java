package com.EMS.ems.logging;

import jakarta.servlet.http.HttpServletRequest;

/** Carries safe, handled error details from MVC exception handling to the request logger. */
public final class RequestErrorContext {

    private static final String ATTRIBUTE = RequestErrorContext.class.getName() + ".details";

    private RequestErrorContext() {}

<<<<<<< HEAD
    public static void set(HttpServletRequest request, String errorType, String message, String location) {
        request.setAttribute(ATTRIBUTE, new Details(errorType, message, location));
=======
    public static void set(HttpServletRequest request, String errorType, String message) {
        request.setAttribute(ATTRIBUTE, new Details(errorType, message));
>>>>>>> origin/main
    }

    public static Details get(HttpServletRequest request) {
        Object value = request.getAttribute(ATTRIBUTE);
        return value instanceof Details details ? details : null;
    }

<<<<<<< HEAD
    public record Details(String errorType, String message, String location) {}
=======
    public record Details(String errorType, String message) {}
>>>>>>> origin/main
}
