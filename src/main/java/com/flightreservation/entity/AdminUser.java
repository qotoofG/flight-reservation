package com.flightreservation.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "adminUser")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(exclude = "passwordHash")
public class AdminUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
     private Long id ;

    @Setter
    @NotBlank
    @Column(nullable = false)
    private String firstName;

    @Setter
    @NotBlank
    @Column(nullable = false)
    private String lastName;

    @Setter
    @Email
    @NotBlank
    @Column( nullable = false ,unique = true)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String passwordHash;


    @Column(nullable = false)
    private boolean enabled = true;


    private Instant lastLoginDateTime;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Builder
    private AdminUser(String firstName, String lastName, String email, String passwordHash) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public void recordLogin(){
        this.lastLoginDateTime = Instant.now();
    }

    public void disable(){
        this.enabled = false;
    }
    public void changePasswordHash(String newHash){
        this.passwordHash = newHash;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AdminUser other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
