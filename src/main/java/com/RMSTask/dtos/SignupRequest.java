package com.RMSTask.dtos;

import lombok.Data;

@Data
public class SignupRequest {
    private String name;
    private String email;
    private String password;
    private String userType;
    private String profileHeadline;
    private String address;
}
