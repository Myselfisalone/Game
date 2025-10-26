package org.example.game.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.example.game.entity.Card;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRespository extends JpaRepository<Card, String> {
    
    /**
     * 根据卡牌名称查找卡牌
     * @param cardName 卡牌名称
     * @return 卡牌对象
     */
    Optional<Card> findByCardName(String cardName);
    
    /**
     * 检查卡牌是否存在
     * @param cardName 卡牌名称
     * @return 是否存在
     */
    boolean existsByCardName(String cardName);
    
    /**
     * 获取所有卡牌列表
     * @return 所有卡牌
     */
    List<Card> findAll();
    
    /**
     * 根据伤害值范围查找卡牌
     * @param minDamage 最小伤害值
     * @param maxDamage 最大伤害值
     * @return 卡牌列表
     */
    List<Card> findByDamageBetween(Integer minDamage, Integer maxDamage);
    
    /**
     * 根据反噬值范围查找卡牌
     * @param minBacklash 最小反噬值
     * @param maxBacklash 最大反噬值
     * @return 卡牌列表
     */
    List<Card> findByBacklashCostBetween(Integer minBacklash, Integer maxBacklash);
    
    /**
     * 查找有伤害的卡牌
     * @return 有伤害的卡牌列表
     */
    @Query("SELECT c FROM Card c WHERE c.damage > 0")
    List<Card> findDamageCards();
    
    /**
     * 查找有治疗的卡牌
     * @return 有治疗的卡牌列表
     */
    @Query("SELECT c FROM Card c WHERE c.healing > 0")
    List<Card> findHealingCards();
    
    /**
     * 查找有抽牌效果的卡牌
     * @return 有抽牌效果的卡牌列表
     */
    @Query("SELECT c FROM Card c WHERE c.drawCards > 0")
    List<Card> findDrawCards();
    
    /**
     * 查找有反噬降低效果的卡牌
     * @return 有反噬降低效果的卡牌列表
     */
    @Query("SELECT c FROM Card c WHERE c.selfBacklashReduce > 0")
    List<Card> findBacklashReduceCards();
    
    /**
     * 查找有增加对手反噬效果的卡牌
     * @return 有增加对手反噬效果的卡牌列表
     */
    @Query("SELECT c FROM Card c WHERE c.opponentBacklashIncrease > 0")
    List<Card> findOpponentBacklashIncreaseCards();
    
    /**
     * 根据反噬值排序查找卡牌（从低到高）
     * @return 按反噬值排序的卡牌列表
     */
    @Query("SELECT c FROM Card c ORDER BY c.backlashCost ASC")
    List<Card> findAllOrderByBacklashCostAsc();
    
    /**
     * 根据伤害值排序查找卡牌（从高到低）
     * @return 按伤害值排序的卡牌列表
     */
    @Query("SELECT c FROM Card c ORDER BY c.damage DESC")
    List<Card> findAllOrderByDamageDesc();
    
    /**
     * 查找低反噬值的卡牌（反噬值小于等于指定值）
     * @param maxBacklash 最大反噬值
     * @return 低反噬值卡牌列表
     */
    @Query("SELECT c FROM Card c WHERE c.backlashCost <= :maxBacklash ORDER BY c.backlashCost ASC")
    List<Card> findLowBacklashCards(@Param("maxBacklash") Integer maxBacklash);
    
    /**
     * 查找高伤害的卡牌（伤害值大于等于指定值）
     * @param minDamage 最小伤害值
     * @return 高伤害卡牌列表
     */
    @Query("SELECT c FROM Card c WHERE c.damage >= :minDamage ORDER BY c.damage DESC")
    List<Card> findHighDamageCards(@Param("minDamage") Integer minDamage);
}
