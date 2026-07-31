package com.lmb.backend.service;

import com.lmb.backend.dto.UserRegisterRequest;
import com.lmb.backend.entity.Role;
import com.lmb.backend.entity.User;
import com.lmb.backend.repository.RoleRepository;
import com.lmb.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User registerUser(UserRegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username sudah digunakan!");
        }

        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role tidak valid!"));

        User user = new User();
        user.setNamaLengkap(request.getNamaLengkap());
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setKontak(request.getKontak());
        user.setRole(role);

        return userRepository.save(user);
    }

    public User updateRole(Long userId, Long newRoleId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan!"));

        Role newRole = roleRepository.findById(newRoleId)
                .orElseThrow(() -> new RuntimeException("Role baru tidak valid!"));

        user.setRole(newRole);
        return userRepository.save(user);
    }
}