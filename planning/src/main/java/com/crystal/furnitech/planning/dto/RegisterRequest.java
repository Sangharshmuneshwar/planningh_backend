package com.crystal.furnitech.planning.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    private String name;
    private String surname;
    private String mobile;
    private String email;
    private String password;
}
