package com.project.toeicmvp.util;

import java.util.regex.Pattern;

public class ValidationUtils {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@(.+)$"
    );
    
    private static final Pattern CORRECT_OPTION_PATTERN = Pattern.compile("^[A-D]$");
    
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
    
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
    
    public static boolean isValidCorrectOption(String option) {
        return option != null && CORRECT_OPTION_PATTERN.matcher(option).matches();
    }
    
    public static boolean isValidQuestionContent(String content) {
        return content != null && !content.trim().isEmpty() && content.length() >= 10;
    }
    
    public static void validateEmail(String email) throws ValidationException {
        if (!isValidEmail(email)) {
            throw new ValidationException("Email không hợp lệ");
        }
    }
    
    public static void validatePassword(String password) throws ValidationException {
        if (!isValidPassword(password)) {
            throw new ValidationException("Mật khẩu phải có ít nhất 6 ký tự");
        }
    }
    
    public static void validateCorrectOption(String option) throws ValidationException {
        if (!isValidCorrectOption(option)) {
            throw new ValidationException("Đáp án đúng phải là A, B, C hoặc D");
        }
    }
    
    public static void validateQuestionContent(String content) throws ValidationException {
        if (!isValidQuestionContent(content)) {
            throw new ValidationException("Nội dung câu hỏi phải có ít nhất 10 ký tự");
        }
    }
}
