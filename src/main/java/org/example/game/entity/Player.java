package org.example.game.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * 游戏中的玩家实体，用于游戏逻辑处理
 * 这个类不直接映射到数据库，而是用于游戏过程中的状态管理
 * 根据GamePlan.md设计：HP=30，反噬值=0，手牌上限=6
 */
public class Player {
    private Long userId;
    private String heroName; // 英雄名称
    private Integer hp = 30; // 初始生命值
    private Integer backlash = 0; // 初始反噬值
    private List<Card> hand = new ArrayList<>(); // 手牌
    private List<Card> deck = new ArrayList<>(); // 牌库
    private List<Card> discardPile = new ArrayList<>(); // 弃牌堆
    private boolean isPlayer; // true为玩家，false为AI
    
    // 构造函数
    public Player() {}
    
    public Player(Long userId, String heroName, boolean isPlayer) {
        this.userId = userId;
        this.heroName = heroName;
        this.isPlayer = isPlayer;
    }
    
    // Getter 和 Setter 方法
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getHeroName() {
        return heroName;
    }
    
    public void setHeroName(String heroName) {
        this.heroName = heroName;
    }
    
    public Integer getHp() {
        return hp;
    }
    
    public void setHp(Integer hp) {
        this.hp = hp;
    }
    
    public Integer getBacklash() {
        return backlash;
    }
    
    public void setBacklash(Integer backlash) {
        this.backlash = backlash;
    }
    
    public List<Card> getHand() {
        return hand;
    }
    
    public void setHand(List<Card> hand) {
        this.hand = hand;
    }
    
    public List<Card> getDeck() {
        return deck;
    }
    
    public void setDeck(List<Card> deck) {
        this.deck = deck;
    }
    
    public List<Card> getDiscardPile() {
        return discardPile;
    }
    
    public void setDiscardPile(List<Card> discardPile) {
        this.discardPile = discardPile;
    }
    
    public boolean isPlayer() {
        return isPlayer;
    }
    
    public void setPlayer(boolean player) {
        isPlayer = player;
    }
    
    // 游戏逻辑方法
    
    /**
     * 受到伤害
     */
    public void takeDamage(Integer damage) {
        hp = Math.max(0, hp - damage);
    }
    
    /**
     * 恢复生命值
     */
    public void heal(Integer healing) {
        hp = Math.min(30, hp + healing);
    }
    
    /**
     * 增加反噬值
     */
    public void addBacklash(Integer backlashValue) {
        backlash += backlashValue;
    }
    
    /**
     * 减少反噬值
     */
    public void reduceBacklash(Integer backlashValue) {
        backlash = Math.max(0, backlash - backlashValue);
    }
    
    /**
     * 判断是否处于反噬状态
     */
    public boolean isInBacklash() {
        return backlash > 10;
    }
    
    /**
     * 判断是否死亡
     */
    public boolean isDead() {
        return hp <= 0;
    }
    
    /**
     * 抽牌
     */
    public Card drawCard() {
        if (deck.isEmpty()) {
            return null;
        }
        Card card = deck.remove(0);
        hand.add(card);
        return card;
    }
    
    /**
     * 打出手牌
     */
    public boolean playCard(Card card) {
        if (hand.contains(card)) {
            hand.remove(card);
            discardPile.add(card);
            addBacklash(card.getBacklashCost());
            return true;
        }
        return false;
    }
    
    /**
     * 获取手牌数量
     */
    public int getHandSize() {
        return hand.size();
    }
    
    /**
     * 获取牌库数量
     */
    public int getDeckSize() {
        return deck.size();
    }
    
    /**
     * 检查手牌是否已满（上限6张）
     */
    public boolean isHandFull() {
        return hand.size() >= 6;
    }
}
