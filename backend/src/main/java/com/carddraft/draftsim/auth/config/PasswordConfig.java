package com.carddraft.draftsim.auth.config;

import org.springframework.beans.InvalidPropertyException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.InvalidPropertiesFormatException;
import java.util.regex.Pattern;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private static final Pattern BCRYPT_PATTERN =
            Pattern.compile("\\A\\$2(a|y|b)?\\$(\\d\\d)\\$[./0-9A-Za-z]{53}");


    public static boolean isSequenceInBCryptPattern(String string) {
        if (string == null) {
            throw new FieldArgumentException.NullArgumentException("password cannot be null");
        }
        if (string.isBlank()) {
            throw new FieldArgumentException.BlankPasswordException("password cannot be blank");
        }

        return BCRYPT_PATTERN.matcher(string).matches();
    }


    public static class FieldArgumentException extends IllegalArgumentException {

        public FieldArgumentException(String message) {
            super(message);
        }

        public FieldArgumentException(String message, Throwable cause) {
            super(message, cause);
        }

        public static class NullArgumentException extends FieldArgumentException {
            public NullArgumentException(String message) {
                super(message);
            }

            public NullArgumentException(String message, Throwable cause) {
                super(message, cause);
            }
        }

        public static class BlankPasswordException extends FieldArgumentException {
            public BlankPasswordException(String message) {
                super(message);
            }

            public BlankPasswordException(String message, Throwable cause) {
                super(message, cause);
            }
        }
    }
}


