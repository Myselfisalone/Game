package org.example.game.controller;

import org.example.game.entity.User;
import org.example.game.service.GameService;
import org.example.game.service.UserService;
import org.example.game.service.GameService.GameState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/game")
public class GameController {
    
    @Autowired
    private GameService gameService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 显示战斗页面
     */
    @GetMapping("/battle")
    public String showBattlePage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        String gameId = (String) session.getAttribute("gameId");
        
        if (user == null) {
            return "redirect:/user/login";
        }
        
        if (gameId == null) {
            return "redirect:/hero/select";
        }
        
        GameState gameState = gameService.getGameState(gameId);
        if (gameState == null) {
            return "redirect:/hero/select";
        }
        
        model.addAttribute("gameState", gameState);
        model.addAttribute("user", user);
        
        return "battle";
    }
    
    /**
     * 开始人类回合
     */
    @PostMapping("/start-turn")
    @ResponseBody
    public GameState startTurn(HttpSession session) {
        String gameId = (String) session.getAttribute("gameId");
        if (gameId == null) {
            return null;
        }
        
        return gameService.startHumanTurn(gameId);
    }
    
    /**
     * 人类玩家出牌
     */
    @PostMapping("/play-cards")
    @ResponseBody
    public GameState playCards(@RequestParam String cardNames,
                              HttpSession session) {
        String gameId = (String) session.getAttribute("gameId");
        if (gameId == null) {
            return null;
        }

        // 每回合只能出一张牌
        List<String> cards = Arrays.asList(cardNames.split(","));
        if (cards.size() > 1) {
            return null; // 拒绝多张牌
        }
        return gameService.playHumanCards(gameId, cards);
    }
    
    /**
     * 结束人类回合
     */
    @PostMapping("/end-turn")
    @ResponseBody
    public GameState endTurn(HttpSession session) {
        String gameId = (String) session.getAttribute("gameId");
        if (gameId == null) {
            return null;
        }
        
        return gameService.endHumanTurn(gameId);
    }
    
    /**
     * 获取当前游戏状态
     */
    @GetMapping("/state")
    @ResponseBody
    public GameState getGameState(HttpSession session) {
        String gameId = (String) session.getAttribute("gameId");
        if (gameId == null) {
            return null;
        }
        
        return gameService.getGameState(gameId);
    }
    
    /**
     * 游戏结束处理
     */
    @GetMapping("/result")
    public String showGameResult(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        String gameId = (String) session.getAttribute("gameId");
        
        if (user == null) {
            return "redirect:/user/login";
        }
        
        if (gameId == null) {
            return "redirect:/hero/select";
        }
        
        GameState gameState = gameService.getGameState(gameId);
        if (gameState == null || !gameState.isGameEnded()) {
            return "redirect:/game/battle";
        }
        
        // 保存游戏记录
        String result = "HUMAN".equals(gameState.getWinner()) ? "WIN" : "LOSS";
        userService.saveGameRecord(user.getId(), 
                                 gameState.getHumanPlayer().getHeroName(), 
                                 result);
        
        model.addAttribute("gameState", gameState);
        model.addAttribute("user", user);
        model.addAttribute("isWin", "HUMAN".equals(gameState.getWinner()));
        
        // 清理游戏状态
        gameService.clearGameState(gameId);
        session.removeAttribute("gameId");
        
        return "result";
    }
    
    /**
     * 重新开始游戏
     */
    @GetMapping("/restart")
    public String restartGame(HttpSession session) {
        String gameId = (String) session.getAttribute("gameId");
        if (gameId != null) {
            gameService.clearGameState(gameId);
            session.removeAttribute("gameId");
        }
        return "redirect:/hero/select";
    }
    
    /**
     * 手动重新洗牌
     */
    @PostMapping("/reshuffle")
    @ResponseBody
    public GameState reshuffleDeck(HttpSession session) {
        String gameId = (String) session.getAttribute("gameId");
        if (gameId == null) {
            return null;
        }
        
        return gameService.reshuffleDeck(gameId);
    }
    
    /**
     * 获取牌堆剩余卡牌数量
     */
    @GetMapping("/deck-size")
    @ResponseBody
    public int getDeckSize(HttpSession session) {
        String gameId = (String) session.getAttribute("gameId");
        if (gameId == null) {
            return 0;
        }
        
        return gameService.getDeckSize(gameId);
    }
    
    /**
     * 人类玩家弃牌
     */
    @PostMapping("/discard-cards")
    @ResponseBody
    public GameState discardCards(@RequestParam String cardNames,
                                  HttpSession session) {
        String gameId = (String) session.getAttribute("gameId");
        if (gameId == null) {
            return null;
        }

        // 每回合只能弃一张牌
        List<String> cards = Arrays.asList(cardNames.split(","));
        if (cards.size() > 1) {
            return null; // 拒绝多张牌
        }
        return gameService.discardHumanCards(gameId, cards);
    }
    
    /**
     * 返回主菜单
     */
    @GetMapping("/menu")
    public String returnToMenu(HttpSession session) {
        String gameId = (String) session.getAttribute("gameId");
        if (gameId != null) {
            gameService.clearGameState(gameId);
            session.removeAttribute("gameId");
        }
        return "redirect:/hero/select";
    }
}
