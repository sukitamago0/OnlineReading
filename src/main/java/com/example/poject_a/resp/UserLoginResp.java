package com.example.poject_a.resp;

import lombok.Data;
import lombok.ToString;

import java.time.Instant;

@Data
@ToString
public class UserLoginResp {

    private Long id;

    private String username;

    private String profilePicture;

    private String email;

    private String phone;

    private Instant banExpiration;


}