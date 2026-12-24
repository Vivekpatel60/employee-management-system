package com.EMS.ems.logging;

import jakarta.servlet.http.HttpServletRequest;

/** Carries safe, handled error details from MVC exception handling to the request logger. */
public final class RequestErrorContext {

    private static final String ATTRIBUTE = RequestErrorContext.class.getName() + ".details";

    private RequestErrorContext() {}

    public static void set(HttpServletRequest request, String errorType, String message, String location) {
        request.setAttribute(ATTRIBUTE, new Details(errorType, message, location));
    }

    public static Details get(HttpServletRequest request) {
        Object value = request.getAttribute(ATTRIBUTE);
        return value instanceof Details details ? details : null;
    }

    public static String applicationLocation(Throwable error, String fallback) {
        return java.util.Arrays.stream(error.getStackTrace())
                .filter(frame -> frame.getClassName().startsWith("com.EMS.ems."))
                .findFirst()
                .map(frame -> frame.getClassName() + "." + frame.getMethodName()
                        + ":" + frame.getLineNumber())
                .orElse(fallback);
    }

    public record Details(String errorType, String message, String location) {}
}
