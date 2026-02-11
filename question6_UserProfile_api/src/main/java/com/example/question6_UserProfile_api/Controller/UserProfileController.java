package com.example.question6_UserProfile_api.controller;

import com.example.question6_UserProfile_api.model.ApiResponse;
import com.example.question6_UserProfile_api.model.UserProfile;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserProfileController {

    private List<UserProfile> users = new ArrayList<>();

    public UserProfileController() {
        users.add(new UserProfile(1L, "john_doe", "john@example.com", "John Doe", 25, "USA", "Software developer", true));
        users.add(new UserProfile(2L, "alice", "alice@mail.com", "Alice Smith", 30, "UK", "Designer", true));
        users.add(new UserProfile(3L, "mike", "mike@mail.com", "Mike Brown", 20, "USA", "Student", false));
    }

    // CREATE
    @PostMapping
    public ApiResponse<UserProfile> create(@RequestBody UserProfile user) {
        users.add(user);
        return new ApiResponse<>(true, "User profile created successfully", user);
    }

    // READ ALL
    @GetMapping
    public ApiResponse<List<UserProfile>> getAll() {
        return new ApiResponse<>(true, "All user profiles", users);
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ApiResponse<UserProfile> getById(@PathVariable Long id) {
        return users.stream()
                .filter(u -> u.getUserId().equals(id))
                .findFirst()
                .map(u -> new ApiResponse<>(true, "User found", u))
                .orElse(new ApiResponse<>(false, "User not found", null));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ApiResponse<UserProfile> update(@PathVariable Long id, @RequestBody UserProfile updated) {
        for (UserProfile u : users) {
            if (u.getUserId().equals(id)) {
                u.setUsername(updated.getUsername());
                u.setEmail(updated.getEmail());
                u.setFullName(updated.getFullName());
                u.setAge(updated.getAge());
                u.setCountry(updated.getCountry());
                u.setBio(updated.getBio());
                return new ApiResponse<>(true, "User updated successfully", u);
            }
        }
        return new ApiResponse<>(false, "User not found", null);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        boolean removed = users.removeIf(u -> u.getUserId().equals(id));
        return removed
                ? new ApiResponse<>(true, "User deleted", null)
                : new ApiResponse<>(false, "User not found", null);
    }

    // SEARCH BY USERNAME
    @GetMapping("/search")
    public ApiResponse<List<UserProfile>> search(@RequestParam String username) {
        List<UserProfile> result = users.stream()
                .filter(u -> u.getUsername().toLowerCase().contains(username.toLowerCase()))
                .collect(Collectors.toList());
        return new ApiResponse<>(true, "Search result", result);
    }

    // FILTER BY COUNTRY
    @GetMapping("/country/{country}")
    public ApiResponse<List<UserProfile>> byCountry(@PathVariable String country) {
        List<UserProfile> result = users.stream()
                .filter(u -> u.getCountry().equalsIgnoreCase(country))
                .collect(Collectors.toList());
        return new ApiResponse<>(true, "Users from " + country, result);
    }

    // FILTER BY AGE RANGE
    @GetMapping("/age")
    public ApiResponse<List<UserProfile>> byAge(@RequestParam int min, @RequestParam int max) {
        List<UserProfile> result = users.stream()
                .filter(u -> u.getAge() >= min && u.getAge() <= max)
                .collect(Collectors.toList());
        return new ApiResponse<>(true, "Users in age range", result);
    }

    // ACTIVATE / DEACTIVATE
    @PatchMapping("/{id}/active")
    public ApiResponse<UserProfile> toggle(@PathVariable Long id, @RequestParam boolean active) {
        for (UserProfile u : users) {
            if (u.getUserId().equals(id)) {
                u.setActive(active);
                return new ApiResponse<>(true, "User status updated", u);
            }
        }
        return new ApiResponse<>(false, "User not found", null);
    }
}