package com.atmsentinel;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GeneratePinHash {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String hash = encoder.encode("1234");

        System.out.println("Generated hash: " + hash);
        System.out.println("Length: " + hash.length());
    }
}