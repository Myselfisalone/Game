package org.example.game.service;

import org.example.game.entity.Card;
import org.example.game.entity.Player;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class AIService {
    
    // 移除未使用的cardRespository，因为现在直接从availableCards中选择
    
    private Random random = new Random();
    
    /**
     * AI决策：选择要使用的卡牌（每回合只能选择一张）
     * @param aiPlayer AI玩家
     * @param humanPlayer 人类玩家
     * @param availableCards 可用卡牌列表
     * @return 选择的卡牌列表（只包含一张卡牌）
     */
    public List<Card> makeAIDecision(Player aiPlayer, Player humanPlayer, List<Card> availableCards) {
        List<Card> selectedCards = new ArrayList<>();
        
        if (availableCards.isEmpty()) {
            return selectedCards;
        }
        
        // AI策略：生存优先 -> 风险规避 -> 主动进攻
        List<Card> strategyCards = new ArrayList<>();
        
        // 1. 生存优先：当自身HP低于10时，优先使用治疗卡牌
        if (aiPlayer.getHp() <= 10) {
            for (Card card : availableCards) {
                if (card.getHealing() > 0) {
                    strategyCards.add(card);
                }
            }
            if (!strategyCards.isEmpty()) {
                selectedCards.add(strategyCards.get(random.nextInt(strategyCards.size())));
                return selectedCards;
            }
        }
        
        // 2. 风险规避：如果当前"反噬值"高于10，只使用低反噬值的卡牌
        if (aiPlayer.getBacklash() > 10) {
            for (Card card : availableCards) {
                if (card.getBacklashCost() <= 2) {
                    strategyCards.add(card);
                }
            }
        } else {
            // 3. 主动进攻：在安全的情况下，优先使用高伤害卡牌
            for (Card card : availableCards) {
                if (card.getDamage() >= 4) {
                    strategyCards.add(card);
                }
            }
        }
        
        // 如果没有找到策略卡牌，从所有可用卡牌中选择
        if (strategyCards.isEmpty()) {
            strategyCards = new ArrayList<>(availableCards);
        }
        
        // 只选择一张卡牌
        if (!strategyCards.isEmpty()) {
            int randomIndex = random.nextInt(strategyCards.size());
            selectedCards.add(strategyCards.get(randomIndex));
        }
        
        return selectedCards;
    }
    
    /**
     * AI选择英雄（随机选择）
     * @param availableHeroes 可用英雄列表
     * @return 选择的英雄名称
     */
    public String selectAIHero(List<String> availableHeroes) {
        if (availableHeroes.isEmpty()) {
            return "伊格尼斯"; // 默认英雄
        }
        
        int randomIndex = random.nextInt(availableHeroes.size());
        return availableHeroes.get(randomIndex);
    }
    
    /**
     * 检查AI是否应该结束回合
     * @param aiPlayer AI玩家
     * @param humanPlayer 人类玩家
     * @param cardsPlayed 已使用的卡牌数量
     * @return 是否结束回合
     */
    public boolean shouldEndTurn(Player aiPlayer, Player humanPlayer, int cardsPlayed) {
        // AI策略：最多使用3张卡牌，或者反噬值过高时结束回合
        if (cardsPlayed >= 3 || aiPlayer.getBacklash() > 12) {
            return true;
        }
        
        // 如果对手血量很低，继续攻击
        if (humanPlayer.getHp() <= 5) {
            return false;
        }
        
        // 随机决定是否结束回合（增加游戏的不确定性）
        return random.nextBoolean();
    }
    
    /**
     * 获取AI决策描述
     * @param selectedCards 选择的卡牌
     * @param aiPlayer AI玩家
     * @return 决策描述
     */
    public String getAIDecisionDescription(List<Card> selectedCards, Player aiPlayer) {
        if (selectedCards.isEmpty()) {
            return "AI选择结束回合";
        }
        
        StringBuilder description = new StringBuilder("AI使用了：");
        for (Card card : selectedCards) {
            description.append(card.getCardName()).append(" ");
        }
        
        // 添加AI当前状态
        description.append("(HP:").append(aiPlayer.getHp())
                  .append(", 反噬:").append(aiPlayer.getBacklash()).append(")");
        
        return description.toString();
    }
    
    /**
     * AI弃牌决策：选择要弃掉的卡牌（每回合最多2张）
     * @param aiPlayer AI玩家
     * @param humanPlayer 人类玩家
     * @param availableCards 可用卡牌列表
     * @param alreadyDiscarded 本回合已弃牌数量
     * @return 要弃掉的卡牌列表
     */
    public List<Card> makeAIDiscardDecision(Player aiPlayer, Player humanPlayer, List<Card> availableCards, int alreadyDiscarded) {
        List<Card> cardsToDiscard = new ArrayList<>();
        
        if (availableCards.isEmpty() || alreadyDiscarded >= 2) {
            return cardsToDiscard;
        }
        
        // AI弃牌策略：弃掉低价值或高风险卡牌
        List<Card> lowValueCards = new ArrayList<>();
        List<Card> highRiskCards = new ArrayList<>();
        
        for (Card card : availableCards) {
            // 低价值卡牌：伤害低且反噬值高的卡牌
            if (card.getDamage() <= 2 && card.getBacklashCost() >= 3) {
                lowValueCards.add(card);
            }
            
            // 高风险卡牌：反噬值很高的卡牌（当AI反噬值已经较高时）
            if (card.getBacklashCost() >= 6 && aiPlayer.getBacklash() > 6) {
                highRiskCards.add(card);
            }
        }
        
        // 优先弃掉高风险卡牌
        List<Card> priorityCards = new ArrayList<>(highRiskCards);
        if (priorityCards.isEmpty()) {
            priorityCards = new ArrayList<>(lowValueCards);
        }
        
        // 如果还是没有合适的卡牌，随机选择一些卡牌
        if (priorityCards.isEmpty()) {
            priorityCards = new ArrayList<>(availableCards);
        }
        
        // 随机选择1-2张卡牌弃掉
        int maxDiscard = Math.min(2 - alreadyDiscarded, priorityCards.size());
        int discardCount = random.nextInt(maxDiscard) + 1;
        
        // 随机选择要弃掉的卡牌
        List<Card> shuffledCards = new ArrayList<>(priorityCards);
        for (int i = 0; i < discardCount && !shuffledCards.isEmpty(); i++) {
            int randomIndex = random.nextInt(shuffledCards.size());
            cardsToDiscard.add(shuffledCards.remove(randomIndex));
        }
        
        return cardsToDiscard;
    }
    
    /**
     * 检查AI是否应该弃牌
     * @param aiPlayer AI玩家
     * @param humanPlayer 人类玩家
     * @param handSize 手牌数量
     * @param alreadyDiscarded 本回合已弃牌数量
     * @return 是否应该弃牌
     */
    public boolean shouldAIDiscard(Player aiPlayer, Player humanPlayer, int handSize, int alreadyDiscarded) {
        // 如果已经弃牌2张，不能再弃牌
        if (alreadyDiscarded >= 2) {
            return false;
        }
        
        // 如果手牌很少（少于3张），不弃牌
        if (handSize <= 3) {
            return false;
        }
        
        // 如果AI血量很低（<10），不弃牌，保留所有卡牌
        if (aiPlayer.getHp() <= 10) {
            return false;
        }
        
        // 如果AI反噬值很高（>12），有50%概率弃牌
        if (aiPlayer.getBacklash() > 12) {
            return random.nextBoolean();
        }
        
        // 如果手牌很多（>=5张），有30%概率弃牌
        if (handSize >= 5) {
            return random.nextInt(10) < 3;
        }
        
        // 其他情况，有10%概率弃牌
        return random.nextInt(10) < 1;
    }
}
