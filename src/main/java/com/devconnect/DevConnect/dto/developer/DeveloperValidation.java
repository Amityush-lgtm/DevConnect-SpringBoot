package com.devconnect.DevConnect.dto.developer;

// The validation patterns (regex) used by all three developer request DTOs.
// Keeping them in one place means the rules are the same for create, PUT and PATCH.
final class DeveloperValidation {

    static final String PHONE_REGEX = "^\\+?[0-9]{10,15}$";
    static final String PHONE_MESSAGE =
            "Phone number must contain 10 to 15 digits, optionally starting with '+'";

    // A GitHub username, or "" (empty means "no username" / clear it)
    static final String GITHUB_REGEX = "^$|^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$";
    static final String GITHUB_MESSAGE =
            "GitHub username must be 1–39 characters and may only contain " +
            "alphanumeric characters or single hyphens, and cannot begin or end with a hyphen";

    // "Not blank": the text must have at least one real character (not just spaces).
    // Used in PATCH, where @NotBlank can't be used because the field is allowed to be missing.
    static final String NOT_BLANK_REGEX = "(?s).*\\S.*";

    private DeveloperValidation() {
    }
}
