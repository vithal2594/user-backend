package org.users.service;


//import com.users.backend.dto.UserDTO;
//import com.users.backend.entity.User;

import org.users.entity.User;

import java.util.List;

public interface UserService {
    void loadUsersFromExternalApi();
    List<User> searchUsers(String keyword);
    User getUserById(Long id);
    User getUserByEmail(String email);
}
