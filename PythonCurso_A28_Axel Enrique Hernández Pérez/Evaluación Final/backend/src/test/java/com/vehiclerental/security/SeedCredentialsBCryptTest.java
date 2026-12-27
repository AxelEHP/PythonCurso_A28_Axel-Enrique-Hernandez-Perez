package com.vehiclerental.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class SeedCredentialsBCryptTest {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void preloadedEmployeePasswordHashes_shouldMatchPlaintextTestCredentials() {
        assertTrue(passwordEncoder.matches(
                "Emp2026!",
                "$2a$10$sNTONSIT3Q/1og191scvJOyxpbQ1tgRIId4toOHXbS/3jIvPVNd2a"
        ));
        assertTrue(passwordEncoder.matches(
                "Renta2026!",
                "$2a$10$QWQRNB247NtNhTc0gMsFMegfIiB5SXPfUrpenv840a0uCOjZRWaoy"
        ));
        assertTrue(passwordEncoder.matches(
                "Vehiculo2026!",
                "$2a$10$YZvU640L5H92rKDTQD0uAOSXAOoMlaZ4IpjDSzyIBZgQpwljQgQNS"
        ));
    }
}
