package com.example.poject_a.service;

import com.example.poject_a.entity.User;
import com.example.poject_a.req.RegisterReq;
import com.example.poject_a.resp.UserLoginResp;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

public interface UserService{

    User getUserById(Long id);

    User getUserByEmail(String email);

    User getUserByUsername(String username);

    Optional<User> findById(Long userId);

    User registerUser(RegisterReq registerReq);

    UserLoginResp updateUserInfo(Long userId, String username, MultipartFile avatar)throws IOException;
}
