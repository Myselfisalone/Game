package org.example.game.controller;

import org.example.game.entity.User;
import org.example.game.entity.GameRecord;
import org.example.game.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/statistics")
public class StatisticsController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 显示统计页面
     */
    @GetMapping
    public String showStatistics(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            return "redirect:/user/login";
        }
        
        // 获取用户统计数据
        List<GameRecord> gameRecords = userService.getUserGameRecords(user.getId());
        long winCount = userService.getUserWinCount(user.getId());
        long lossCount = userService.getUserLossCount(user.getId());
        double winRate = userService.getUserWinRate(user.getId());
        
        
        // 最近10场游戏记录
        List<GameRecord> recentGames = gameRecords.stream()
            .sorted((r1, r2) -> r2.getMatchTime().compareTo(r1.getMatchTime()))
            .limit(10)
            .collect(Collectors.toList());
        
        model.addAttribute("user", user);
        model.addAttribute("totalGames", gameRecords.size());
        model.addAttribute("winCount", winCount);
        model.addAttribute("lossCount", lossCount);
        model.addAttribute("winRate", winRate);
        model.addAttribute("recentGames", recentGames);
        
        return "statistics";
    }
}
