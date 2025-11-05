package com.gameplane.util;

import java.security.SecureRandom;
import java.util.Random;

/**
 * 随机工具类
 * 实现随机字符串、激活码等生成功能
 */
public class RandomUtil {
    
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final String NUMBERS = "0123456789";
    private static final String SPECIAL_CHARACTERS = "@$!%*?&";
    private static final Random RANDOM = new SecureRandom();
    
    /**
     * 生成随机字符串
     * @param length 字符串长度
     * @param includeSpecial 是否包含特殊字符
     * @return 随机字符串
     */
    public static String generateRandomString(int length, boolean includeSpecial) {
        String chars = includeSpecial ? CHARACTERS + SPECIAL_CHARACTERS : CHARACTERS;
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    /**
     * 生成激活码
     * @return 激活码（32位）
     */
    public static String generateActivationCode() {
        return generateRandomString(32, false);
    }
    
    /**
     * 生成验证码
     * @return 验证码（6位数字）
     */
    public static String generateCaptcha() {
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(NUMBERS.charAt(RANDOM.nextInt(NUMBERS.length())));
        }
        return sb.toString();
    }
    
    /**
     * 生成密码
     * @return 随机密码（12位，包含大小写字母、数字和特殊字符）
     */
    public static String generatePassword() {
        return generateRandomString(12, true);
    }
    
    /**
     * 生成随机数字
     * @param min 最小值
     * @param max 最大值
     * @return 随机数字
     */
    public static int generateRandomNumber(int min, int max) {
        return RANDOM.nextInt(max - min + 1) + min;
    }
    
    /**
     * 生成随机UUID
     * @return 随机UUID（36位）
     */
    public static String generateUUID() {
        return java.util.UUID.randomUUID().toString();
    }
}
