package io.github.jossegonnza.pase.auth;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long restaurantId;
    private String email;
    private String passwordHash;
    private boolean enabled;

    protected UserAccount() {
    }

    public UserAccount(long restaurantId, String email, String passwordHash) {
        this.restaurantId = restaurantId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.enabled = true;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
