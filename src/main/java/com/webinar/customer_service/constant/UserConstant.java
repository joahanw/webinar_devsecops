package com.webinar.customer_service.constant;

public class UserConstant {
    private UserConstant() {}

    public static final class Error{
        public static final String TITLE_USER_NOT_FOUND = "USER NOT FOUND";
        public static final String MESSAGE_USER_NOT_FOUND = "User not found with userId %s";

        public static final String TITLE_EMAIL_ALREADY_EXISTS = "EMAIL ALREADY EXISTS";
        public static final String MESSAGE_EMAIL_ALREADY_EXISTS = "Email already exists with email %s";
        private Error() {}
    }
}