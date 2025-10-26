package org.example.game.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.example.game.entity.GameRecord;
import org.example.game.entity.User;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface GameRecordRespository extends JpaRepository<GameRecord, Long> {
    
    /**
     * 根据用户查找所有游戏记录
     * @param user 用户对象
     * @return 游戏记录列表
     */
    List<GameRecord> findByUser(User user);
    
    /**
     * 根据用户ID查找所有游戏记录
     * @param userId 用户ID
     * @return 游戏记录列表
     */
    List<GameRecord> findByUserId(Long userId);
    
    /**
     * 根据用户和结果查找游戏记录
     * @param user 用户对象
     * @param result 游戏结果 (WIN/LOSS)
     * @return 游戏记录列表
     */
    List<GameRecord> findByUserAndResult(User user, String result);
    
    /**
     * 根据用户ID和结果查找游戏记录
     * @param userId 用户ID
     * @param result 游戏结果 (WIN/LOSS)
     * @return 游戏记录列表
     */
    List<GameRecord> findByUserIdAndResult(Long userId, String result);
    
    /**
     * 根据用户和使用的英雄查找游戏记录
     * @param user 用户对象
     * @param heroUsed 使用的英雄名称
     * @return 游戏记录列表
     */
    List<GameRecord> findByUserAndHeroUsed(User user, String heroUsed);
    
    /**
     * 根据时间范围查找用户的游戏记录
     * @param user 用户对象
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 游戏记录列表
     */
    List<GameRecord> findByUserAndMatchTimeBetween(User user, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 统计用户的胜利次数
     * @param userId 用户ID
     * @return 胜利次数
     */
    @Query("SELECT COUNT(g) FROM GameRecord g WHERE g.user.id = :userId AND g.result = 'WIN'")
    long countWinsByUserId(@Param("userId") Long userId);
    
    /**
     * 统计用户的失败次数
     * @param userId 用户ID
     * @return 失败次数
     */
    @Query("SELECT COUNT(g) FROM GameRecord g WHERE g.user.id = :userId AND g.result = 'LOSS'")
    long countLossesByUserId(@Param("userId") Long userId);
    
    /**
     * 统计用户使用特定英雄的胜利次数
     * @param userId 用户ID
     * @param heroUsed 英雄名称
     * @return 胜利次数
     */
    @Query("SELECT COUNT(g) FROM GameRecord g WHERE g.user.id = :userId AND g.heroUsed = :heroUsed AND g.result = 'WIN'")
    long countWinsByUserIdAndHero(@Param("userId") Long userId, @Param("heroUsed") String heroUsed);
    
    /**
     * 获取用户最近的游戏记录
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 游戏记录列表
     */
    @Query("SELECT g FROM GameRecord g WHERE g.user.id = :userId ORDER BY g.matchTime DESC")
    List<GameRecord> findRecentGamesByUserId(@Param("userId") Long userId, org.springframework.data.domain.Pageable pageable);
}
