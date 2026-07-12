package com.fitness.gateway.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
@NotBlank(message =  "Email is required")
@Email( message =" invalid email fromat")
    private String email;
    private String keycloackId;
@NotBlank(message = "Password id required")
@Size(min = 6 , message = "password must be of 6 character")
    private String password ;
    private String firstname;

    private String lastname;

}
