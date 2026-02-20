package application;

import java.util.regex.Pattern;

public class ValidationUtils {

    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    /**
     * Validates if the given email is in a valid format.
     */
    public static boolean isValidEmail(String email) {
        if (email == null)
            return false;
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validates if the password is between 6 and 8 characters.
     */
    public static boolean isValidPassword(String password) {
        if (password == null)
            return false;
        int len = password.length();
        return len >= 6 && len <= 8;
    }

    /**
     * Capitalizes the first letter of each word in the given string.
     */
    public static String capitalize(String text) {
        if (text == null || text.isEmpty())
            return text;

        StringBuilder result = new StringBuilder();
        boolean capitalizeNext = true;

        for (char c : text.toCharArray()) {
            if (Character.isSpaceChar(c)) {
                capitalizeNext = true;
                result.append(c);
            } else if (capitalizeNext) {
                result.append(Character.toUpperCase(c));
                capitalizeNext = false;
            } else {
                result.append(Character.toLowerCase(c));
            }
        }
        return result.toString();
    }

    /**
     * Validates Ethiopian phone number: 9 digits starting with 7 or 9 (after +251).
     */
    public static boolean isValidEthiopianPhone(String phone) {
        if (phone == null)
            return false;
        // Strip prefix if exists for easier validation
        String stripped = phone.replace("+251", "").replaceAll("\\s+", "").replaceAll("-", "");
        return stripped.matches("^[79][0-9]{8}$");
    }

    /**
     * Ensures the phone number starts with +251.
     */
    public static String formatEthiopianPhone(String phone) {
        if (phone == null || phone.isEmpty())
            return "+251";
        String stripped = phone.replace("+251", "").replaceAll("\\s+", "").replaceAll("-", "");
        return "+251" + stripped;
    }
}
