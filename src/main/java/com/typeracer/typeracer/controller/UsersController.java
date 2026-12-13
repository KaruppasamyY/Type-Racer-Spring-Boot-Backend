package com.typeracer.typeracer.controller;

import com.typeracer.typeracer.dto.LoginRequest;
import com.typeracer.typeracer.dto.LoginResponse;
import com.typeracer.typeracer.model.Users;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.typeracer.typeracer.repository.UsersRepository;

@CrossOrigin(origins = "*")
@RestController 
@RequestMapping ("/api/users")
public class UsersController {

    private final UsersRepository usersRepository;

    public UsersController(UsersRepository usersRepository) {
        this.usersRepository = usersRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody Users user) {
        String username = user.getUser_name();

        if (username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body("Username is required");
        }

        user.setUser_name(username.trim());

        if (usersRepository.existsUsernameIgnoreCase(user.getUser_name())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Username is already taken");
        }

        try {
            usersRepository.save(user);
            return ResponseEntity.ok("Registered");
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            // The database index also catches simultaneous registration attempts.
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Username is already taken");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request){
        Optional<Users> foundUser = usersRepository.findForLogin(request.user_name());

        if(foundUser.isEmpty() || !Objects.equals(foundUser.get().getPwd(), request.pwd())){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Users user = foundUser.get();
        return ResponseEntity.ok(new LoginResponse(user.getUser_id(), user.getUser_name()));
    }

    @GetMapping
    public List<Users> getAllUsers(){
        return usersRepository.findAll();
    }
}
