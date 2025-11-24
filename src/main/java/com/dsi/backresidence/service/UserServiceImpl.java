package com.dsi.backresidence.service;

import com.dsi.backresidence.dto.LoginDTO;
import com.dsi.backresidence.dto.UserDTO;
import com.dsi.backresidence.entities.User;
import com.dsi.backresidence.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public User register(UserDTO userDTO) {
        // Vérifier si le username existe déjà
        if (userRepository.existsByUsername(userDTO.getUsername())) {
            throw new IllegalArgumentException("Ce nom d'utilisateur existe déjà");
        }

        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }

        // Créer un nouvel utilisateur
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(userDTO.getPassword()); // En production, utilisez BCrypt !
        user.setEmail(userDTO.getEmail());
        user.setRole("USER");

        return userRepository.save(user);
    }

    @Override
    public User login(LoginDTO loginDTO) {
        // Rechercher l'utilisateur par username
        User user = userRepository.findByUsername(loginDTO.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Nom d'utilisateur ou mot de passe incorrect"));

        // Vérifier le mot de passe
        if (!user.getPassword().equals(loginDTO.getPassword())) {
            throw new IllegalArgumentException("Nom d'utilisateur ou mot de passe incorrect");
        }

        return user;
    }
}