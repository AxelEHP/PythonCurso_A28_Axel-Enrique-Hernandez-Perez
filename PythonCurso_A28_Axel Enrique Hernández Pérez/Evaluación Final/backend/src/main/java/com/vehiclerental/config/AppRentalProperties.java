package com.vehiclerental.config;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades tipadas de configuracion general de seguridad, rentas, clientes y CORS.
 */
@ConfigurationProperties(prefix = "app")
public class AppRentalProperties {

    private final Jwt jwt = new Jwt();
    private final Rental rental = new Rental();
    private final Customer customer = new Customer();
    private final Cors cors = new Cors();

    public Jwt getJwt() {
        return jwt;
    }

    public Rental getRental() {
        return rental;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Cors getCors() {
        return cors;
    }

    public static class Jwt {
        private String secret;
        private long expirationMs = 28_800_000L;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpirationMs() {
            return expirationMs;
        }

        public void setExpirationMs(long expirationMs) {
            this.expirationMs = expirationMs;
        }
    }

    public static class Rental {
        private int minDays = 1;
        private BigDecimal lateFeeMultiplier = new BigDecimal("1.5");

        public int getMinDays() {
            return minDays;
        }

        public void setMinDays(int minDays) {
            this.minDays = minDays;
        }

        public BigDecimal getLateFeeMultiplier() {
            return lateFeeMultiplier;
        }

        public void setLateFeeMultiplier(BigDecimal lateFeeMultiplier) {
            this.lateFeeMultiplier = lateFeeMultiplier;
        }
    }

    public static class Customer {
        private int minAgeYears = 18;

        public int getMinAgeYears() {
            return minAgeYears;
        }

        public void setMinAgeYears(int minAgeYears) {
            this.minAgeYears = minAgeYears;
        }
    }

    public static class Cors {
        private List<String> allowedOrigins = List.of("http://localhost:4200");

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }
}
