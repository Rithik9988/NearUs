
package com.nearus.nearus_api.auth.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String nickname;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    
    @Column(nullable = false)
private boolean discoverable = true;

    @Column(length = 300)
private String bio;
    protected User() {
        // Required by JPA
    }
@Column(name = "location_sharing_enabled", nullable = false)
private boolean locationSharingEnabled = false;

@Column(name = "latitude")
private Double latitude;

@Column(name = "longitude")
private Double longitude;

@Column(name = "location_updated_at")
private Instant locationUpdatedAt;
    public User(String nickname, String email, String passwordHash) {
        this.nickname = nickname;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = Instant.now();
    }
    public void updateNickname(String nickname) {
    this.nickname = nickname;
}

public void updateBio(String bio) {
    this.bio = bio;
}
    public Long getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getBio() {
    return bio;
}

public boolean isDiscoverable() {
    return discoverable;
}

public void setDiscoverable(boolean discoverable) {
    this.discoverable = discoverable;
}

public boolean isLocationSharingEnabled() {
    return locationSharingEnabled;
}

public void setLocationSharingEnabled(boolean enabled) {
    this.locationSharingEnabled = enabled;

    if (!enabled) {
        this.latitude = null;
        this.longitude = null;
        this.locationUpdatedAt = null;
    }
}

public Double getLatitude() {
    return latitude;
}

public Double getLongitude() {
    return longitude;
}

public Instant getLocationUpdatedAt() {
    return locationUpdatedAt;
}

public void updateLocation(double latitude, double longitude) {
    this.latitude = latitude;
    this.longitude = longitude;
    this.locationUpdatedAt = Instant.now();
}

}
