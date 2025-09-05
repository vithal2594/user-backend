package org.users.exception;

public class UserNotFoundException extends BaseException {
    public UserNotFoundException(Long id) {
        super("User not found with id: " + id, "USER_NOT_FOUND");
    }

    public UserNotFoundException(String email) {
        super("User not found with email: " + email, "USER_NOT_FOUND");
    }
}
