package com.examoraa.util;

/**
 * Centralised email validation for new account creation.
 *
 * New accounts created anywhere in Examorraa must use a Gmail address.
 * Existing accounts are not validated or modified by this class.
 */
public final class EmailValidator {

    /**
     * Gmail address:
     * - local part starts and ends with a letter or digit
     * - local part may contain letters, digits, dots, %, +, -, _
     * - exactly one @ separator
     * - domain is exactly gmail.com (case-insensitive)
     */
    private static final String GMAIL_PATTERN =
            "(?i)^[A-Za-z0-9](?:[A-Za-z0-9._%+-]*[A-Za-z0-9])?@gmail\\.com$";

    /**
     * General email shape used only to choose the most helpful message.
     */
    private static final String EMAIL_PATTERN =
            "(?i)^[A-Za-z0-9](?:[A-Za-z0-9._%+-]*[A-Za-z0-9])?"
                    + "@[A-Za-z0-9](?:[A-Za-z0-9.-]*[A-Za-z0-9])?"
                    + "\\.[A-Za-z]{2,}$";

    private EmailValidator() {
    }

    /**
     * Removes leading and trailing whitespace.
     *
     * @return the trimmed email, or an empty string when the value is null.
     */
    public static String normalize(String email) {

        return email == null
                ? ""
                : email.trim();
    }

    /**
     * @return true when the trimmed email is a valid @gmail.com address.
     */
    public static boolean isValidGmailAddress(String email) {

        String normalized = normalize(email);

        return !normalized.isEmpty()
                && normalized.matches(GMAIL_PATTERN);
    }

    /**
     * Returns a user-facing validation message, or null when the address
     * is a valid Gmail address.
     */
    public static String getValidationMessage(String email) {

        String normalized = normalize(email);

        if (normalized.isEmpty()) {
            return "Email address is required.";
        }

        if (!normalized.matches(EMAIL_PATTERN)) {
            return "Please enter a valid email address.";
        }

        if (!isValidGmailAddress(normalized)) {
            return "Please enter a valid Gmail address ending with @gmail.com.";
        }

        return null;
    }
}
