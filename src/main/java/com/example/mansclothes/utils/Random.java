package com.example.mansclothes.utils;

import java.util.UUID;

public class Random {
    public static final int LENGTH_DEFAULT = 32;
    public static final String STRING_DEFAULT = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    public static final String HOADON = "HOADON";
//    public static String randomString(Integer length) {
//        java.util.Random random = new java.util.Random();
//        StringBuilder sb = new StringBuilder();
//        if (length == null) {
//            length = LENGTH_DEFAULT;
//        }
//        for (int i = 0; i < length; i++) {
//            int number = random.nextInt(62);
//            sb.append(STRING_DEFAULT.charAt(number));
//        }
//        return sb.toString();
//    }
    public static String randomString() {
        StringBuilder sb = new StringBuilder();
        String uuid = UUID.randomUUID().toString();
        sb.append(HOADON);
        sb.append(uuid);
        return sb.toString();
    }

}
