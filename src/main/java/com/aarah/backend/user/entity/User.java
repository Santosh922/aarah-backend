package com.aarah.backend.user.entity;

import com.aarah.backend.common.entity.BaseEntity;
import com.aarah.backend.role.entity.Role;
import com.aarah.backend.user.enums.UserStatus;
import jakarta.persistence.*;

/**
 * User Entity
 *
 * <p>
 * Represents application users in the system.
 *
 * Each user can login, place orders,
 * manage cart, and update profile.
 *
 * This entity maps to the "users" table in the database.
 */
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id")
    private Role role;

    /**
     * Primary key of the user.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phone_verified", nullable = false)
    private Boolean phoneVerified = false;

    /**
     * User first name.
     */
    @Column(name = "first_name", nullable = false)
    private String firstName;

    /**
     * User last name.
     */
    @Column(name = "last_name", nullable = false)
    private String lastName;

    /**
     * Unique email address used for login.
     */
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    /**
     * Encrypted password of the user.
     */
    @Column(name = "password", nullable = false)
    private String password;

    /**
     * Phone number of the user.
     */
    @Column(name = "phone_number", nullable = false, unique = true)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private UserStatus status = UserStatus.PENDING_VERIFICATION;

    public User() {
    }

    public Boolean getPhoneVerified() {
        return phoneVerified;
    }

    public void setPhoneVerified(Boolean phoneVerified) {
        this.phoneVerified = phoneVerified;
    }
    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }


    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }
}