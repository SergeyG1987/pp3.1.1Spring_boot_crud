package org.example.controller;

import org.example.model.User;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("user", new User());
        return "users";
    }

    @GetMapping("/new")
    public String newUser(Model model) {
        model.addAttribute("user", new User());
        return "users/new";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("user") User user, BindingResult bindingResult, Model model) {
        try {
            if (bindingResult.hasErrors()) {
                return "users/new";
            }
            userService.save(user);
            return "redirect:/users";
        } catch (Exception e) {
            System.err.println("Error in create: " + e.getMessage());
            model.addAttribute("errorMessage", "Ошибка при сохранении пользователя: " + e.getMessage());
            return "users/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String edit(Model model, @PathVariable("id") Long id) {
        try {
            User user = userService.findById(id);
            if (user == null) {
                return "redirect:/users";
            }
            model.addAttribute("user", user);
            return "users/edit";
        } catch (Exception e) {
            System.err.println("Error in edit: " + e.getMessage());
            return "redirect:/users?error";
        }
    }

    @PostMapping("/{id}")
    public String update(@Valid @ModelAttribute("user") User user, BindingResult bindingResult,
                         @PathVariable("id") Long id, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", user);
            return "users/edit";
        }
        userService.update(id, user);
        return "redirect:/users";
    }

    @GetMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        userService.delete(id);
        return "redirect:/users";
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception ex) {
        System.err.println("Unexpected error: " + ex.getMessage());
        return "redirect:/users?error";
    }
}


