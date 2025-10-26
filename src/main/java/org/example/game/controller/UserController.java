package org.example.game.controller;

import org.example.game.entity.User;
import org.example.game.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 显示登录页面
     */
    @GetMapping("/login")
    public String showLoginPage(Model model) {
        return "login";
    }
    
    /**
     * 处理用户登录
     */
    @PostMapping("/login")
    public String login(@RequestParam String username, 
                       @RequestParam String password,
                       HttpSession session,
                       RedirectAttributes redirectAttributes) {
        
        User user = userService.loginUser(username, password);
        if (user != null) {
            session.setAttribute("user", user);
            redirectAttributes.addFlashAttribute("message", "登录成功！");
            return "redirect:/hero/select";
        } else {
            redirectAttributes.addFlashAttribute("error", "用户名或密码错误！");
            return "redirect:/user/login";
        }
    }
    
    /**
     * 处理用户注册
     */
    @PostMapping("/register")
    public String register(@RequestParam String username, 
                          @RequestParam String password,
                          RedirectAttributes redirectAttributes) {
        
        String result = userService.registerUser(username, password);
        if ("注册成功".equals(result)) {
            redirectAttributes.addFlashAttribute("message", "注册成功！请登录");
        } else {
            redirectAttributes.addFlashAttribute("error", result);
        }
        return "redirect:/user/login";
    }
    
    /**
     * 用户登出
     */
    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.removeAttribute("user");
        redirectAttributes.addFlashAttribute("message", "已安全退出");
        return "redirect:/user/login";
    }
    
    /**
     * 显示用户统计信息
     */
    @GetMapping("/stats")
    public String showUserStats(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/user/login";
        }
        
        long winCount = userService.getUserWinCount(user.getId());
        long lossCount = userService.getUserLossCount(user.getId());
        double winRate = userService.getUserWinRate(user.getId());
        
        model.addAttribute("user", user);
        model.addAttribute("winCount", winCount);
        model.addAttribute("lossCount", lossCount);
        model.addAttribute("winRate", String.format("%.1f", winRate * 100));
        
        return "user-stats";
    }
}
