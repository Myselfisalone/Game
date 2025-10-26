package org.example.game.controller;

import org.example.game.entity.User;
import org.example.game.service.GameService;
import org.example.game.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/hero")
public class HeroController {
    
    @Autowired
    private GameService gameService;
    
    @Autowired
    private AIService aiService;
    
    /**
     * 显示英雄选择页面
     */
    @GetMapping("/select")
    public String showHeroSelectPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/user/login";
        }
        
        List<String> availableHeroes = gameService.getAvailableHeroes();
        model.addAttribute("heroes", availableHeroes);
        model.addAttribute("user", user);
        
        return "hero-select";
    }
    
    /**
     * 处理英雄选择并开始游戏
     */
    @PostMapping("/select")
    public String selectHero(@RequestParam String selectedHero,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/user/login";
        }
        
        // 获取可用英雄列表
        List<String> availableHeroes = gameService.getAvailableHeroes();
        
        // AI选择英雄（随机选择除了玩家选择的英雄）
        availableHeroes.remove(selectedHero);
        String aiHero = aiService.selectAIHero(availableHeroes);
        
        // 初始化游戏
        String gameId = gameService.initializeGame(selectedHero, aiHero);
        
        // 将游戏ID存储到session中
        session.setAttribute("gameId", gameId);
        
        redirectAttributes.addFlashAttribute("message", 
            "游戏开始！你选择了" + selectedHero + "，AI选择了" + aiHero);
        
        return "redirect:/game/battle";
    }
    
    /**
     * 获取英雄详细信息（AJAX接口）
     */
    @GetMapping("/info/{heroName}")
    @ResponseBody
    public String getHeroInfo(@PathVariable String heroName) {
        // 这里可以根据英雄名称返回详细信息
        // 暂时返回简单的描述
        switch (heroName) {
            case "伊格尼斯":
                return "狂热之心：当反噬值超过10时，造成的伤害+2";
            case "塞拉斯":
                return "静心冥想：每回合反噬值额外降低1点（总共降低2点）";
            default:
                return "未知英雄";
        }
    }
}
