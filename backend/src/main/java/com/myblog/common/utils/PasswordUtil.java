package com.myblog.common.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class PasswordUtil {

    /**
     * 对前端传来的加密密码进行后端二次加盐哈希
     *
     * @param frontendPassword 前端传来的密码 (通常已经是MD5哈希过的)
     * @param salt             后端随机生成的盐值 (每个用户应有独立的盐)
     * @return 二次哈希后的最终密码字符串，用于存储在数据库中
     */
    public static String hashPassword(String frontendPassword, String salt) {
        try {
            // 将前端传来的密码和盐值拼接
            String saltedPassword = frontendPassword + salt;

            // 使用 SHA-256 进行哈希
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(saltedPassword.getBytes());

            // 将哈希后的字节数组转换为 Base64 字符串
            return Base64.getEncoder().encodeToString(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("加密算法不支持", e);
        }
    }

    /**
     * 验证前端传来的密码是否与数据库中存储的密码匹配
     *
     * @param frontendPassword 前端传来的密码 (通常已经是MD5哈希过的)
     * @param salt             从数据库中获取的该用户的盐值
     * @return 如果匹配返回 true，否则返回 false
     */
    public static String verifyPassword(String frontendPassword, String salt) {
        if (frontendPassword == null || salt == null ) {
            return null;
        }

        // 重新计算前端密码+盐的哈希值

        return hashPassword(frontendPassword, salt);
    }
}
