package com.example.question3_Menu_api.controller;

import com.example.question3_Menu_api.model.MenuItem;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private List<MenuItem> menu = new ArrayList<>();

    public MenuController() {
        menu.add(new MenuItem(1L, "Spring Rolls", "Crispy vegetable rolls", 4.5, "Appetizer", true));
        menu.add(new MenuItem(2L, "Garlic Bread", "Toasted bread with garlic", 3.0, "Appetizer", true));
        menu.add(new MenuItem(3L, "Grilled Chicken", "Served with fries", 10.5, "Main Course", true));
        menu.add(new MenuItem(4L, "Beef Burger", "Cheese and beef burger", 9.0, "Main Course", false));
        menu.add(new MenuItem(5L, "Chocolate Cake", "Rich chocolate dessert", 5.5, "Dessert", true));
        menu.add(new MenuItem(6L, "Ice Cream", "Vanilla ice cream", 4.0, "Dessert", true));
        menu.add(new MenuItem(7L, "Coffee", "Hot brewed coffee", 2.5, "Beverage", true));
        menu.add(new MenuItem(8L, "Orange Juice", "Fresh juice", 3.0, "Beverage", false));
    }

    // GET all menu items
    @GetMapping
    public List<MenuItem> getAllMenu() {
        return menu;
    }

    // GET menu item by ID
    @GetMapping("/{id}")
    public ResponseEntity<MenuItem> getById(@PathVariable Long id) {
        return menu.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET by category
    @GetMapping("/category/{category}")
    public List<MenuItem> getByCategory(@PathVariable String category) {
        return menu.stream()
                .filter(item -> item.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    // GET available items
    @GetMapping("/available")
    public List<MenuItem> getAvailable(@RequestParam boolean available) {
        return menu.stream()
                .filter(item -> item.isAvailable() == available)
                .collect(Collectors.toList());
    }

    // Search by name
    @GetMapping("/search")
    public List<MenuItem> search(@RequestParam String name) {
        return menu.stream()
                .filter(item -> item.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    // POST new menu item
    @PostMapping
    public MenuItem addItem(@RequestBody MenuItem item) {
        menu.add(item);
        return item;
    }

    // Toggle availability
    @PutMapping("/{id}/availability")
    public ResponseEntity<MenuItem> toggleAvailability(@PathVariable Long id) {
        for (MenuItem item : menu) {
            if (item.getId().equals(id)) {
                item.setAvailable(!item.isAvailable());
                return ResponseEntity.ok(item);
            }
        }
        return ResponseEntity.notFound().build();
    }

    // DELETE menu item
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        menu.removeIf(item -> item.getId().equals(id));
        return ResponseEntity.ok().build();
    }
}