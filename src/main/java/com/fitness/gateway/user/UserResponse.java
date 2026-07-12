package com.fitness.gateway.user;

import lombok.Data;

@Data
public class UserResponse {
    private String id;
    private String email;
    private String firstname;
    private String lastname;
    private String keycloackId;
}