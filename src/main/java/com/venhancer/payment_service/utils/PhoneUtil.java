package com.venhancer.payment_service.utils;

public class PhoneUtil {
    public static String normalize(String raw) {
        if (raw == null) return null;
        String p = raw.replaceAll("[^\\d+]", "");
        if (p.startsWith("0")) p = "+9" + p; // örnek
        if (!p.startsWith("+")) p = "+" + p;
        return p;
    }
}
