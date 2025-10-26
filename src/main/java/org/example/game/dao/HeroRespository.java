package org.example.game.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.example.game.entity.Hero;

import java.util.List;
import java.util.Optional;

@Repository
public interface HeroRespository extends JpaRepository<Hero, String> {
    
    /**
     * 根据英雄名称查找英雄
     * @param heroName 英雄名称
     * @return 英雄对象
     */
    Optional<Hero> findByHeroName(String heroName);
    
    /**
     * 根据天赋效果类型查找英雄
     * @param talentEffectType 天赋效果类型
     * @return 英雄列表
     */
    List<Hero> findByTalentEffectType(String talentEffectType);
    
    /**
     * 检查英雄是否存在
     * @param heroName 英雄名称
     * @return 是否存在
     */
    boolean existsByHeroName(String heroName);
    
    /**
     * 获取所有英雄列表
     * @return 所有英雄
     */
    List<Hero> findAll();
    
    /**
     * 根据条件值范围查找英雄
     * @param minCondition 最小条件值
     * @param maxCondition 最大条件值
     * @return 英雄列表
     */
    List<Hero> findByConditionValueBetween(Integer minCondition, Integer maxCondition);
    
    /**
     * 根据效果值范围查找英雄
     * @param minEffect 最小效果值
     * @param maxEffect 最大效果值
     * @return 英雄列表
     */
    List<Hero> findByEffectValueBetween(Integer minEffect, Integer maxEffect);
}
