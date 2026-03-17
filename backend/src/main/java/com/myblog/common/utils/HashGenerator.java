package com.myblog.common.utils;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.UUID;

public class HashGenerator {

    private static final String CHARSET_62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int LENGTH = 6; // 目标长度
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public static String generate6BitHash() {
        try {
            // 1. 生成高随机原始数据：UUID + 时间戳 + 随机数
            String rawData = UUID.randomUUID().toString() + System.currentTimeMillis() + SECURE_RANDOM.nextLong();

            // 2. MD5哈希：生成128位（16字节）的哈希值，转为16进制字符串
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md5.digest(rawData.getBytes(StandardCharsets.UTF_8));
            String hexHash = new BigInteger(1, hashBytes).toString(16);

            // 3. 转换为62进制，并补足/截取到6位
            return convertTo62Radix(hexHash, LENGTH);

        } catch (NoSuchAlgorithmException e) {
            // Spring项目中可抛出运行时异常，或记录日志
            throw new RuntimeException("生成哈希值失败", e);
        }
    }

    private static String convertTo62Radix(String hexStr, int targetLength) {
        // 将16进制字符串转为十进制大数
        BigInteger decimalNum = new BigInteger(hexStr, 16);
        // 62进制的基数
        BigInteger radix62 = BigInteger.valueOf(62);
        // 存储62进制字符的缓冲区
        StringBuilder sb = new StringBuilder();

        // 十进制转62进制
        while (decimalNum.compareTo(BigInteger.ZERO) > 0) {
            // 取余，得到对应62进制字符的索引
            BigInteger[] divideAndRemainder = decimalNum.divideAndRemainder(radix62);
            sb.append(CHARSET_62.charAt(divideAndRemainder[1].intValue()));
            // 更新为商，继续循环
            decimalNum = divideAndRemainder[0];
        }

        // 补足前导0，确保长度为targetLength
        while (sb.length() < targetLength) {
            sb.append('0');
        }

        // 截取前targetLength位（防止超长），并返回
        return sb.substring(0, targetLength);
    }
}
