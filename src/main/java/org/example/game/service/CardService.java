package org.example.game.service;

import org.example.game.dao.CardRespository;
import org.example.game.entity.Card;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.ArrayList;

@Service
public class CardService {
    
    @Autowired
    private CardRespository cardRespository;
    
    /**
     * 获取所有卡牌
     * @return 所有卡牌列表
     */
    public List<Card> getAllCards() {
        return cardRespository.findAll();
    }
    
    /**
     * 根据卡牌名称获取卡牌
     * @param cardName 卡牌名称
     * @return 卡牌对象
     */
    public Card getCardByName(String cardName) {
        Optional<Card> card = cardRespository.findByCardName(cardName);
        return card.orElse(null);
    }
    
    /**
     * 获取伤害类卡牌
     * @return 伤害类卡牌列表
     */
    public List<Card> getDamageCards() {
        return cardRespository.findDamageCards();
    }
    
    /**
     * 获取治疗类卡牌
     * @return 治疗类卡牌列表
     */
    public List<Card> getHealingCards() {
        return cardRespository.findHealingCards();
    }
    
    /**
     * 获取抽牌类卡牌
     * @return 抽牌类卡牌列表
     */
    public List<Card> getDrawCards() {
        return cardRespository.findDrawCards();
    }
    
    /**
     * 获取反噬降低类卡牌
     * @return 反噬降低类卡牌列表
     */
    public List<Card> getBacklashReduceCards() {
        return cardRespository.findBacklashReduceCards();
    }
    
    /**
     * 获取增加对手反噬的卡牌
     * @return 增加对手反噬的卡牌列表
     */
    public List<Card> getOpponentBacklashIncreaseCards() {
        return cardRespository.findOpponentBacklashIncreaseCards();
    }
    
    /**
     * 获取低反噬值卡牌
     * @param maxBacklash 最大反噬值
     * @return 低反噬值卡牌列表
     */
    public List<Card> getLowBacklashCards(int maxBacklash) {
        return cardRespository.findLowBacklashCards(maxBacklash);
    }
    
    /**
     * 获取高伤害卡牌
     * @param minDamage 最小伤害值
     * @return 高伤害卡牌列表
     */
    public List<Card> getHighDamageCards(int minDamage) {
        return cardRespository.findHighDamageCards(minDamage);
    }
    
    /**
     * 根据反噬值范围获取卡牌
     * @param minBacklash 最小反噬值
     * @param maxBacklash 最大反噬值
     * @return 卡牌列表
     */
    public List<Card> getCardsByBacklashRange(int minBacklash, int maxBacklash) {
        return cardRespository.findByBacklashCostBetween(minBacklash, maxBacklash);
    }
    
    /**
     * 根据伤害值范围获取卡牌
     * @param minDamage 最小伤害值
     * @param maxDamage 最大伤害值
     * @return 卡牌列表
     */
    public List<Card> getCardsByDamageRange(int minDamage, int maxDamage) {
        return cardRespository.findByDamageBetween(minDamage, maxDamage);
    }
    
    /**
     * 应用卡牌效果到玩家
     * @param card 卡牌
     * @param player 玩家
     * @param opponent 对手
     * @return 效果描述
     */
    public String applyCardEffect(Card card, org.example.game.entity.Player player, org.example.game.entity.Player opponent) {
        StringBuilder effectDescription = new StringBuilder();
        
        // 计算基础伤害
        int damage = card.getDamage();
        
        // 应用伊格尼斯天赋：当反噬值超过8时，造成的伤害+3
        if ("伊格尼斯".equals(player.getHeroName()) && player.getBacklash() > 8) {
            damage += 3;
            effectDescription.append("狂热之心激活！");
        }
        
        // 应用伤害
        if (damage > 0) {
            opponent.setHp(opponent.getHp() - damage);
            if (damage > card.getDamage()) {
                // 有天赋加成
                effectDescription.append("对对手造成").append(damage).append("点伤害！(基础").append(card.getDamage()).append("+天赋").append(damage - card.getDamage()).append(")");
            } else {
                effectDescription.append("对对手造成").append(damage).append("点伤害！");
            }
        }
        
        // 应用治疗
        if (card.getHealing() > 0) {
            player.setHp(Math.min(player.getHp() + card.getHealing(), 30)); // 最大HP为30
            effectDescription.append("恢复").append(card.getHealing()).append("点生命值！");
        }
        
        // 应用反噬值
        if (card.getBacklashCost() > 0) {
            player.setBacklash(player.getBacklash() + card.getBacklashCost());
            effectDescription.append("增加").append(card.getBacklashCost()).append("点反噬值！");
        }

        // 注意：根据Adjustment.md规则，所有卡牌都不再有抽牌效果
        // 抽牌效果已从所有卡牌中移除

        // 应用自身反噬降低
        if (card.getSelfBacklashReduce() > 0) {
            player.setBacklash(Math.max(player.getBacklash() - card.getSelfBacklashReduce(), 0));
            effectDescription.append("降低自身").append(card.getSelfBacklashReduce()).append("点反噬值！");
        }
        
        // 应用对手反噬增加
        if (card.getOpponentBacklashIncrease() > 0) {
            opponent.setBacklash(opponent.getBacklash() + card.getOpponentBacklashIncrease());
            effectDescription.append("增加对手").append(card.getOpponentBacklashIncrease()).append("点反噬值！");
        }
        
        return effectDescription.toString();
    }
    
    /**
     * 根据权重从卡牌列表中抽取一张卡牌
     * @param availableCards 可用的卡牌列表
     * @return 抽取的卡牌
     */
    public Card drawCardByWeight(List<Card> availableCards) {
        if (availableCards == null || availableCards.isEmpty()) {
            return null;
        }
        
        // 计算总权重
        int totalWeight = 0;
        for (Card card : availableCards) {
            totalWeight += card.getDrawWeight();
        }
        
        if (totalWeight <= 0) {
            // 如果所有权重都为0，随机选择一张
            return availableCards.get(new Random().nextInt(availableCards.size()));
        }
        
        // 生成随机数
        Random random = new Random();
        int randomValue = random.nextInt(totalWeight) + 1;
        
        // 根据权重选择卡牌
        int currentWeight = 0;
        for (Card card : availableCards) {
            currentWeight += card.getDrawWeight();
            if (randomValue <= currentWeight) {
                return card;
            }
        }
        
        // 理论上不会到达这里，但为了安全起见返回最后一张卡牌
        return availableCards.get(availableCards.size() - 1);
    }
    
    /**
     * 根据权重从卡牌列表中抽取指定数量的卡牌
     * @param availableCards 可用的卡牌列表
     * @param count 抽取数量
     * @return 抽取的卡牌列表
     */
    public List<Card> drawCardsByWeight(List<Card> availableCards, int count) {
        List<Card> drawnCards = new ArrayList<>();
        List<Card> remainingCards = new ArrayList<>(availableCards);
        
        for (int i = 0; i < count && !remainingCards.isEmpty(); i++) {
            Card drawnCard = drawCardByWeight(remainingCards);
            if (drawnCard != null) {
                drawnCards.add(drawnCard);
                remainingCards.remove(drawnCard);
            }
        }
        
        return drawnCards;
    }
}
