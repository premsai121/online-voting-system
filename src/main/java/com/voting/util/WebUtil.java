package com.voting.util;

import com.voting.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Small helpers shared by the servlets. */
public final class WebUtil {

    public static final String SESSION_USER = "user";

    private WebUtil() {
    }

    /** Returns the logged-in user, or null. */
    public static User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute(SESSION_USER);
    }

    /** Stores a one-time message that the next page shows (flash message). */
    public static void flash(HttpServletRequest req, String type, String message) {
        HttpSession session = req.getSession();
        session.setAttribute("flashType", type);
        session.setAttribute("flash", message);
    }

    /** Parses an integer request parameter; returns -1 when missing or invalid. */
    public static int intParam(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        if (value == null) {
            return -1;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Returns the trimmed parameter, or an empty string. */
    public static String param(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null ? "" : value.trim();
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.length() <= 120
                && email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    }

    /** Validates the fields of a new account. Returns an error message, or null when valid. */
    public static String validateAccount(String fullName, String email, String password, String confirm) {
        if (fullName.length() < 2 || fullName.length() > 100) {
            return "Please enter a full name (2-100 characters).";
        }
        if (!isValidEmail(email)) {
            return "Please enter a valid email address.";
        }
        if (password == null || password.length() < 6 || password.length() > 100) {
            return "Password must be at least 6 characters.";
        }
        if (!password.equals(confirm)) {
            return "Passwords do not match.";
        }
        return null;
    }

    /** Escapes a string for use inside a JSON string literal. */
    public static String json(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '<' -> sb.append("\\u003c");
                case '>' -> sb.append("\\u003e");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}
