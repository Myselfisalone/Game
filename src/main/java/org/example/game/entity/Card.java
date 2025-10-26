package org.example.game.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "cards")
public class Card {
    @Id
    @Column(name = "card_name", unique = true, nullable = false, length = 100)
    private String cardName;
    
    @Column
    private Integer damage = 0;
    
    @Column
    private Integer healing = 0;
    
    @Column(name = "backlash_cost")
    private Integer backlashCost = 0;
    
    @Column(name = "draw_cards")
    private Integer drawCards = 0;
    
    @Column(name = "self_backlash_reduce")
    private Integer selfBacklashReduce = 0;
    
    @Column(name = "opponent_backlash_increase")
    private Integer opponentBacklashIncrease = 0;
    
    @Column(name = "draw_weight")
    private Integer drawWeight = 1;
    
    // 构造函数
    public Card() {}

    public Card(String cardName, Integer damage, Integer healing, Integer backlashCost, 
               Integer drawCards, Integer selfBacklashReduce, Integer opponentBacklashIncrease, Integer drawWeight) {
        this.cardName = cardName;
        this.damage = damage;
        this.healing = healing;
        this.backlashCost = backlashCost;
        this.drawCards = drawCards;
        this.selfBacklashReduce = selfBacklashReduce;
        this.opponentBacklashIncrease = opponentBacklashIncrease;
        this.drawWeight = drawWeight;
    }
    
    // Getter 和 Setter 方法
    public String getCardName() {
        return cardName;
    }
    
    public void setCardName(String cardName) {
        this.cardName = cardName;
    }
    
    public Integer getDamage() {
        return damage;
    }
    
    public void setDamage(Integer damage) {
        this.damage = damage;
    }
    
    public Integer getHealing() {
        return healing;
    }
    
    public void setHealing(Integer healing) {
        this.healing = healing;
    }
    
    public Integer getBacklashCost() {
        return backlashCost;
    }
    
    public void setBacklashCost(Integer backlashCost) {
        this.backlashCost = backlashCost;
    }
    
    public Integer getDrawCards() {
        return drawCards;
    }
    
    public void setDrawCards(Integer drawCards) {
        this.drawCards = drawCards;
    }
    
    public Integer getSelfBacklashReduce() {
        return selfBacklashReduce;
    }
    
    public void setSelfBacklashReduce(Integer selfBacklashReduce) {
        this.selfBacklashReduce = selfBacklashReduce;
    }
    
    public Integer getOpponentBacklashIncrease() {
        return opponentBacklashIncrease;
    }
    
    public void setOpponentBacklashIncrease(Integer opponentBacklashIncrease) {
        this.opponentBacklashIncrease = opponentBacklashIncrease;
    }
    
    public Integer getDrawWeight() {
        return drawWeight;
    }
    
    public void setDrawWeight(Integer drawWeight) {
        this.drawWeight = drawWeight;
    }
}
