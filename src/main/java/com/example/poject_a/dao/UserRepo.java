package com.example.poject_a.dao;

import com.example.poject_a.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepo extends JpaRepository<User,Long> {

     User findByEmail(String email);

     User findByUsername(String username);
}
