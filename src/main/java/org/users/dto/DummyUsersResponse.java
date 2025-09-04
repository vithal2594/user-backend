package org.users.dto;

import lombok.Data;

import java.util.List;

@Data
public class DummyUsersResponse {
    private List<DummyUser> users;
}
