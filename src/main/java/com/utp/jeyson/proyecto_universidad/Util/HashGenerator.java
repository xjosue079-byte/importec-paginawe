package com.utp.jeyson.proyecto_universidad.Util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class HashGenerator {

    public static void main(String[] args) {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("eladmin123");
        System.out.println("Hash de eladmin123: " + hash);
    }
}