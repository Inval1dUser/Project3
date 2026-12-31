package com.carddraft.draftsim.auth.model;

import com.carddraft.draftsim.drafts.Draft;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Maps the existing "users" table in Neon
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class AuthModel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    // BCrypt hash only, never the raw password
    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private int balance;

    private LocalDate lastAllowanceDate;

    @Version
    @Column(nullable = false)
    private long version;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "owner")
    private List<Draft> drafts = new ArrayList<>();

}
