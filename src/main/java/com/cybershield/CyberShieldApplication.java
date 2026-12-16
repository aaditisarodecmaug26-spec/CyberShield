package com.cybershield;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class CyberShieldApplication {

    public static void main(String[] args) {
        SpringApplication.run(CyberShieldApplication.class, args);
    }

    @Bean
    CommandLineRunner generatePasswords(PasswordEncoder passwordEncoder) {
        return args -> {

            System.out.println("==================================");

            System.out.println("ADMIN PASSWORD HASH: "
                    + passwordEncoder.encode("Admin@123"));

            System.out.println("OFFICER PASSWORD HASH: "
                    + passwordEncoder.encode("Officer@123"));

            System.out.println("==================================");
        };
    }
}