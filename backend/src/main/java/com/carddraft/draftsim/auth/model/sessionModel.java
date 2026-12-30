package com.carddraft.draftsim.auth.model;


import jakarta.persistence.*;
import jdk.jfr.Timestamp;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.mapping.PrimaryKey;
import org.w3c.dom.Text;

import java.util.UUID;

@Entity
@Table(name = "session")
public class sessionModel {

    @UuidGenerator
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private Timestamp expiresAt;

    @Column(nullable = false)
    private String token;

    @Timestamp
    @Column(nullable = false)
    private Timestamp createdAt;

    @Timestamp
    @Column(nullable = false)
    private Timestamp updatedAt;

    private UUID userId;

}
