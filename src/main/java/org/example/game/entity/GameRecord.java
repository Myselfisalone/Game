package org.example.game.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_records")
public class GameRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "hero_used", nullable = false, length = 50)
    private String heroUsed;
    
    @Column(nullable = false, length = 10)
    private String result; // WIN, LOSS
    
    @Column(name = "match_time")
    private LocalDateTime matchTime;
    
    // 构造函数
    public GameRecord() {
        this.matchTime = LocalDateTime.now();
    }
    
    public GameRecord(User user, String heroUsed, String result) {
        this();
        this.user = user;
        this.heroUsed = heroUsed;
        this.result = result;
    }
    
    // Getter 和 Setter 方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public String getHeroUsed() {
        return heroUsed;
    }
    
    public void setHeroUsed(String heroUsed) {
        this.heroUsed = heroUsed;
    }
    
    public String getResult() {
        return result;
    }
    
    public void setResult(String result) {
        this.result = result;
    }
    
    public LocalDateTime getMatchTime() {
        return matchTime;
    }
    
    public void setMatchTime(LocalDateTime matchTime) {
        this.matchTime = matchTime;
    }
    
    // 判断是否胜利
    public boolean isWin() {
        return "WIN".equals(result);
    }
    
    // 判断是否失败
    public boolean isLoss() {
        return "LOSS".equals(result);
    }
}