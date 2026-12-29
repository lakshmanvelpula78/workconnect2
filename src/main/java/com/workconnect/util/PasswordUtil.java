package com.workconnect.util;

import java.security.SecureRandom;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final int ITERATIONS = 600000;

    private static final int KEY_LENGTH = 256;

    private static final int SALT_LENGTH = 16;

    private static final SecureRandom RANDOM =
            new SecureRandom();

    private PasswordUtil() {
    }

    // 1. Generate password hash

    private static byte[] derive(
            String password, byte[] salt) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH);

        try {

            return SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Password hashing failed", e);

        } finally {

            spec.clearPassword();
        }
    }

    // 2. Hash password during registration

    public static String hash(String password) {

        if (password == null || password.isEmpty()
                || password.length() > 128) {

            throw new IllegalArgumentException(
                    "Invalid password");
        }

        byte[] salt = new byte[SALT_LENGTH];

        RANDOM.nextBytes(salt);

        byte[] hashedPassword = derive(password, salt);

        return Base64.getEncoder().encodeToString(salt)
                + ":" +
                Base64.getEncoder()
                      .encodeToString(hashedPassword);
    }

    // 3. Verify password during login

    public static boolean verify(
            String password, String stored) {

        if (password == null ||
            password.isEmpty() ||
            password.length() > 128 ||
            stored == null ||
            stored.length() != 69) {

            return false;
        }

        try {

            String[] parts = stored.split(":", -1);

            if (parts.length != 2) {

                return false;
            }

            byte[] salt = Base64.getDecoder()
                                .decode(parts[0]);

            byte[] expected = Base64.getDecoder()
                                    .decode(parts[1]);

            // Validate stored salt and hash lengths

            if (salt.length != SALT_LENGTH ||
                expected.length != KEY_LENGTH / 8) {

                return false;
            }

            byte[] actual = derive(password, salt);

            return MessageDigest.isEqual(
                    expected, actual);

        } catch (IllegalArgumentException e) {

            return false;
        }
    }
}