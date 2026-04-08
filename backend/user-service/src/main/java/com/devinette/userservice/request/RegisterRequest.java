package com.devinette.userservice.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    private String pseudo;
    private String email;
    private String password;
}