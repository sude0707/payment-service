package com.venhancer.payment_service.utils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public class HashGenerator {

    private HashGenerator() {}

    public static String generateHashKey(
            String total,
            String installment,
            String currencyCode,
            String merchantKey,
            String invoiceId,
            String appSecret
    ) {
        try {
            String data = total + "|" + installment + "|" + currencyCode + "|" + merchantKey + "|" + invoiceId;

            String ivHex = sha1Hex(String.valueOf(Math.random())).substring(0, 16);
            byte[] ivBytes = ivHex.getBytes(StandardCharsets.UTF_8);

            String passwordHex = sha1Hex(appSecret);

            String saltHex = sha1Hex(String.valueOf(Math.random())).substring(0, 4);

            String saltWithPasswordHex = sha256Hex(passwordHex + saltHex).substring(0, 32);
            byte[] keyBytes = saltWithPasswordHex.getBytes(StandardCharsets.UTF_8);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, "AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, new IvParameterSpec(ivBytes));

            byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            String encryptedBase64 = Base64.getEncoder().encodeToString(encryptedBytes);

            String msg = ivHex + ":" + saltHex + ":" + encryptedBase64;

            return msg.replace("/", "__");

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String sha1Hex(String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(hash);
    }

    private static String sha256Hex(String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(hash);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
