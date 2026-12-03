package com.shiguang.takeout.common;

public class PasswordValidator {

    private static final String SPECIAL_CHARS = "!@#$%^&*()_+-=[]{}|;:',.<>?/`~";

    public static void validate(String password) {
        if (password == null || password.length() < 8) {
            throw new BusinessException("密码长度至少8位");
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (c >= 'A' && c <= 'Z') hasUpper = true;
            else if (c >= 'a' && c <= 'z') hasLower = true;
            else if (c >= '0' && c <= '9') hasDigit = true;
            else if (SPECIAL_CHARS.indexOf(c) >= 0) hasSpecial = true;
        }
        if (!hasUpper) {
            throw new BusinessException("密码必须包含大写字母");
        }
        if (!hasLower) {
            throw new BusinessException("密码必须包含小写字母");
        }
        if (!hasDigit) {
            throw new BusinessException("密码必须包含数字");
        }
        if (!hasSpecial) {
            throw new BusinessException("密码必须包含特殊字符");
        }
    }
}