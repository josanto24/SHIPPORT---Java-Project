package com.shipportmanagement.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.regex.Pattern;

/** BCrypt with a SHA-256 pre-hash so long existing passwords are not truncated at BCrypt's 72-byte limit. */
@Component
public class BcryptSha256PasswordEncoder implements PasswordEncoder {
    private static final String PREFIX = "{bcrypt-sha256}";
    private static final Pattern BCRYPT_HASH = Pattern.compile("\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}");

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder(12);

    @Override
    public String encode(CharSequence rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Password cannot be null.");
        }
        return PREFIX + bcrypt.encode(preHash(rawPassword));
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (rawPassword == null || !isEncoded(encodedPassword)) {
            return false;
        }
        if (encodedPassword.startsWith(PREFIX)) {
            return bcrypt.matches(preHash(rawPassword), encodedPassword.substring(PREFIX.length()));
        }
        if (encodedPassword.startsWith("{bcrypt}")) {
            return bcrypt.matches(rawPassword, encodedPassword.substring("{bcrypt}".length()));
        }
        return false;
    }

    /** Recognizes only complete, validly shaped BCrypt encodings; all other stored values are legacy plaintext. */
    public boolean isEncoded(String value) {
        if (value == null) {
            return false;
        }
        if (value.startsWith(PREFIX)) {
            return BCRYPT_HASH.matcher(value.substring(PREFIX.length())).matches();
        }
        if (value.startsWith("{bcrypt}")) {
            return BCRYPT_HASH.matcher(value.substring("{bcrypt}".length())).matches();
        }
        return false;
    }

    private String preHash(CharSequence rawPassword) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawPassword.toString().getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }
}
