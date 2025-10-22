package org.example.game.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "heroes")
public class Hero {
    @Id
    @Column(name = "hero_name", length = 50)
    private String heroName;
    
    @Column(name = "talent_name", nullable = false, length = 100)
    private String talentName;
    
    @Column(name = "talent_effect_type", nullable = false, length = 50)
    private String talentEffectType;
    
    @Column(name = "effect_value", nullable = false)
    private Integer effectValue;
    
    @Column(name = "condition_value", nullable = false)
    private Integer conditionValue;
    
    // 构造函数
    public Hero() {}
    
    public Hero(String heroName, String talentName, String talentEffectType, Integer effectValue, Integer conditionValue) {
        this.heroName = heroName;
        this.talentName = talentName;
        this.talentEffectType = talentEffectType;
        this.effectValue = effectValue;
        this.conditionValue = conditionValue;
    }
    
    // Getter 和 Setter 方法
    public String getHeroName() {
        return heroName;
    }
    
    public void setHeroName(String heroName) {
        this.heroName = heroName;
    }
    
    public String getTalentName() {
        return talentName;
    }
    
    public void setTalentName(String talentName) {
        this.talentName = talentName;
    }
    
    public String getTalentEffectType() {
        return talentEffectType;
    }
    
    public void setTalentEffectType(String talentEffectType) {
        this.talentEffectType = talentEffectType;
    }
    
    public Integer getEffectValue() {
        return effectValue;
    }
    
    public void setEffectValue(Integer effectValue) {
        this.effectValue = effectValue;
    }
    
    public Integer getConditionValue() {
        return conditionValue;
    }
    
    public void setConditionValue(Integer conditionValue) {
        this.conditionValue = conditionValue;
    }
}
