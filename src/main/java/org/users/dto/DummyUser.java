package org.users.dto;

import lombok.Data;

@Data
public class DummyUser {
    private String firstName;
    private String lastName;
    private String email;
    private String ssn;
    private int age;
    private String role;
}