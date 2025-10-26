package org.example.game.controller;

import org.example.game.entity.User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {
    
    /**
     * 根路径重定向
     */
    @GetMapping("/")
    public String home(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            return "redirect:/hero/select";
        } else {
            return "redirect:/user/login";
        }
    }
}
