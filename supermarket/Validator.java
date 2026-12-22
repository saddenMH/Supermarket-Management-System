package supermarket;

import java.time.LocalDate;

/**
 * Shared input validation used by ProductPage, BakeryPage,
 * InventoryPage, and SalesPage. Each method either returns
 * the parsed value or throws ValidationException with a
 * user-friendly message that can be shown directly in a
 * status label.
 */
public class Validator {

    public static class ValidationException extends RuntimeException {
        public ValidationException(String message) {
            super(message);
        }
    }

    public static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static int requirePositiveInt(String value, String fieldName) {
        String trimmed = requireText(value, fieldName);
        int parsed;
        try {
            parsed = Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a whole number.");
        }
        if (parsed <= 0) {
            throw new ValidationException(fieldName + " must be greater than 0.");
        }
        return parsed;
    }

    // Allows 0 (e.g. waste quantity, units in stock can legitimately be 0)
    public static int requireNonNegativeInt(String value, String fieldName) {
        String trimmed = requireText(value, fieldName);
        int parsed;
        try {
            parsed = Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a whole number.");
        }
        if (parsed < 0) {
            throw new ValidationException(fieldName + " cannot be negative.");
        }
        return parsed;
    }

    public static double requirePositiveDouble(String value, String fieldName) {
        String trimmed = requireText(value, fieldName);
        double parsed;
        try {
            parsed = Double.parseDouble(trimmed);
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a valid number.");
        }
        if (parsed <= 0) {
            throw new ValidationException(fieldName + " must be greater than 0.");
        }
        return parsed;
    }

    public static LocalDate requireDate(LocalDate value, String fieldName) {
        if (value == null) {
            throw new ValidationException("Please select a " + fieldName + ".");
        }
        if (value.isAfter(LocalDate.now())) {
            throw new ValidationException(fieldName + " cannot be in the future.");
        }
        return value;
    }
}