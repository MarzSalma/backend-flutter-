package com.dsi.backresidence.service;

import com.dsi.backresidence.dto.LoginDTO;
import com.dsi.backresidence.dto.UserDTO;
import com.dsi.backresidence.entities.User;

public interface UserService {
    User register(UserDTO userDTO);
    User login(LoginDTO loginDTO);
}