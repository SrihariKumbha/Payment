package payment.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class User {
    private final UUID userId;
    private final String fullName;
    private final String email;
    private final boolean active;
    private final LocalDateTime createdAt;

    public User(UUID userId, String fullName, String email, boolean active, LocalDateTime createdAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.active = active;
        this.createdAt = createdAt;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

