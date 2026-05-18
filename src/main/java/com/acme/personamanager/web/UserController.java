package com.acme.personamanager.web;

import com.acme.personamanager.repo.UserRepository;
import com.acme.personamanager.service.CurrentUser;
import com.acme.personamanager.web.dto.UserDto;
import com.acme.personamanager.web.error.NotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepo;
    private final CurrentUser currentUser;

    public UserController(UserRepository userRepo, CurrentUser currentUser) {
        this.userRepo = userRepo;
        this.currentUser = currentUser;
    }

    @GetMapping("/me")
    public UserDto me() {
        return UserDto.from(currentUser.user());
    }

    @GetMapping
    public List<UserDto> list() {
        return userRepo.findAll().stream().map(UserDto::from).toList();
    }

    @GetMapping("/{id}")
    public UserDto get(@PathVariable String id) {
        return userRepo.findById(id)
            .map(UserDto::from)
            .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }
}
