package org.example.game.service;

import org.example.game.dao.UserRespository;
import org.example.game.dao.GameRecordRespository;
import org.example.game.entity.User;
import org.example.game.entity.GameRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRespository userRespository;
    
    @Autowired
    private GameRecordRespository gameRecordRespository;
    
    /**
     * 用户注册
     * @param username 用户名
     * @param password 密码
     * @return 注册结果
     */
    public String registerUser(String username, String password) {
        // 检查用户名是否已存在
        if (userRespository.existsByUsername(username)) {
            return "用户名已存在";
        }
        
        // 创建新用户
        User newUser = new User(username, password);
        userRespository.save(newUser);
        return "注册成功";
    }
    
    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 用户对象，登录失败返回null
     */
    public User loginUser(String username, String password) {
        Optional<User> user = userRespository.findByUsernameAndPassword(username, password);
        return user.orElse(null);
    }
    
    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户对象
     */
    public User findByUsername(String username) {
        Optional<User> user = userRespository.findByUsername(username);
        return user.orElse(null);
    }
    
    /**
     * 保存用户
     * @param user 用户对象
     * @return 保存后的用户
     */
    public User saveUser(User user) {
        return userRespository.save(user);
    }
    
    /**
     * 获取用户游戏记录
     * @param userId 用户ID
     * @return 游戏记录列表
     */
    public List<GameRecord> getUserGameRecords(Long userId) {
        return gameRecordRespository.findByUserId(userId);
    }
    
    /**
     * 获取用户胜利次数
     * @param userId 用户ID
     * @return 胜利次数
     */
    public long getUserWinCount(Long userId) {
        return gameRecordRespository.countWinsByUserId(userId);
    }
    
    /**
     * 获取用户失败次数
     * @param userId 用户ID
     * @return 失败次数
     */
    public long getUserLossCount(Long userId) {
        return gameRecordRespository.countLossesByUserId(userId);
    }
    
    /**
     * 获取用户胜率
     * @param userId 用户ID
     * @return 胜率（0.0-1.0）
     */
    public double getUserWinRate(Long userId) {
        long wins = getUserWinCount(userId);
        long losses = getUserLossCount(userId);
        long total = wins + losses;
        
        if (total == 0) {
            return 0.0;
        }
        
        return (double) wins / total;
    }
    
    /**
     * 保存游戏记录
     * @param userId 用户ID
     * @param heroUsed 使用的英雄
     * @param result 游戏结果 (WIN/LOSS)
     * @return 保存的游戏记录
     */
    public GameRecord saveGameRecord(Long userId, String heroUsed, String result) {
        User user = userRespository.findById(userId).orElse(null);
        if (user == null) {
            return null;
        }
        
        GameRecord gameRecord = new GameRecord(user, heroUsed, result);
        return gameRecordRespository.save(gameRecord);
    }
}
