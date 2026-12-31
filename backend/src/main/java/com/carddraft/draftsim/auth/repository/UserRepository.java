package com.carddraft.draftsim.auth.repository;

import com.carddraft.draftsim.auth.model.AuthModel;
import com.carddraft.draftsim.users.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    boolean findByUsername(String username);
    boolean findByEmail(String email);
}
