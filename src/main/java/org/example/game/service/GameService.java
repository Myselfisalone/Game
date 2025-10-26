package org.example.game.service;

import org.example.game.dao.HeroRespository;
import org.example.game.dao.CardRespository;
import org.example.game.entity.Hero;
import org.example.game.entity.Card;
import org.example.game.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GameService {
    
    @Autowired
    private HeroRespository heroRespository;
    
    @Autowired
    private CardRespository cardRespository;
    
    @Autowired
    private CardService cardService;
    
    @Autowired
    private AIService aiService;
    
    // 游戏状态存储（实际项目中应该使用Redis或Session）
    private Map<String, GameState> gameStates = new HashMap<>();
    
    /**
     * 游戏状态类
     */
    public static class GameState {
        private Player humanPlayer;
        private Player aiPlayer;
        private List<Card> humanHand;
        private List<Card> aiHand;
        private List<Card> deck;
        private String currentTurn; // "HUMAN" 或 "AI"
        private boolean gameEnded;
        private String winner;
        private List<String> gameLog;
        private boolean humanHasPlayedThisTurn; // 人类玩家本回合是否已出牌
        private boolean aiHasPlayedThisTurn; // AI本回合是否已出牌
        private Card aiPlayedCard; // AI本回合出的牌
        private Card humanPlayedCard; // 人类玩家本回合出的牌
        private int humanDiscardedThisTurn; // 人类玩家本回合已弃牌数量
        private int aiDiscardedThisTurn; // AI本回合已弃牌数量
        
        public GameState() {
            this.gameLog = new ArrayList<>();
        }
        
        // Getters and Setters
        public Player getHumanPlayer() { return humanPlayer; }
        public void setHumanPlayer(Player humanPlayer) { this.humanPlayer = humanPlayer; }
        
        public Player getAiPlayer() { return aiPlayer; }
        public void setAiPlayer(Player aiPlayer) { this.aiPlayer = aiPlayer; }
        
        public List<Card> getHumanHand() { return humanHand; }
        public void setHumanHand(List<Card> humanHand) { this.humanHand = humanHand; }
        
        public List<Card> getAiHand() { return aiHand; }
        public void setAiHand(List<Card> aiHand) { this.aiHand = aiHand; }
        
        public List<Card> getDeck() { return deck; }
        public void setDeck(List<Card> deck) { this.deck = deck; }
        
        public String getCurrentTurn() { return currentTurn; }
        public void setCurrentTurn(String currentTurn) { this.currentTurn = currentTurn; }
        
        public boolean isGameEnded() { return gameEnded; }
        public void setGameEnded(boolean gameEnded) { this.gameEnded = gameEnded; }
        
        public String getWinner() { return winner; }
        public void setWinner(String winner) { this.winner = winner; }
        
        public List<String> getGameLog() { return gameLog; }
        public void setGameLog(List<String> gameLog) { this.gameLog = gameLog; }
        
        public boolean isHumanHasPlayedThisTurn() { return humanHasPlayedThisTurn; }
        public void setHumanHasPlayedThisTurn(boolean humanHasPlayedThisTurn) { this.humanHasPlayedThisTurn = humanHasPlayedThisTurn; }
        
        public boolean isAiHasPlayedThisTurn() { return aiHasPlayedThisTurn; }
        public void setAiHasPlayedThisTurn(boolean aiHasPlayedThisTurn) { this.aiHasPlayedThisTurn = aiHasPlayedThisTurn; }
        
        public Card getAiPlayedCard() { return aiPlayedCard; }
        public void setAiPlayedCard(Card aiPlayedCard) { this.aiPlayedCard = aiPlayedCard; }
        
        public Card getHumanPlayedCard() { return humanPlayedCard; }
        public void setHumanPlayedCard(Card humanPlayedCard) { this.humanPlayedCard = humanPlayedCard; }
        
        public int getHumanDiscardedThisTurn() { return humanDiscardedThisTurn; }
        public void setHumanDiscardedThisTurn(int humanDiscardedThisTurn) { this.humanDiscardedThisTurn = humanDiscardedThisTurn; }
        
        public int getAiDiscardedThisTurn() { return aiDiscardedThisTurn; }
        public void setAiDiscardedThisTurn(int aiDiscardedThisTurn) { this.aiDiscardedThisTurn = aiDiscardedThisTurn; }
    }
    
    /**
     * 初始化游戏
     * @param humanHeroName 人类玩家选择的英雄
     * @param aiHeroName AI选择的英雄
     * @return 游戏ID
     */
    public String initializeGame(String humanHeroName, String aiHeroName) {
        String gameId = UUID.randomUUID().toString();
        GameState gameState = new GameState();
        
        // 创建玩家
        Player humanPlayer = new Player();
        humanPlayer.setHeroName(humanHeroName);
        humanPlayer.setPlayer(true);
        humanPlayer.setHp(30); // 初始生命值
        humanPlayer.setBacklash(0); // 初始反噬值
        
        Player aiPlayer = new Player();
        aiPlayer.setHeroName(aiHeroName);
        aiPlayer.setPlayer(false);
        aiPlayer.setHp(30); // 初始生命值
        aiPlayer.setBacklash(0); // 初始反噬值
        
        gameState.setHumanPlayer(humanPlayer);
        gameState.setAiPlayer(aiPlayer);
        
        // 创建完整的牌堆（包含多张卡牌，可以重复）
        List<Card> deck = createFullDeck();
        
        Collections.shuffle(deck);
        gameState.setDeck(deck);
        
        // 游戏开始：双方先执行调息阶段，然后抽取初始手牌
        gameState.getGameLog().add("游戏开始！人类玩家选择" + humanHeroName + "，AI选择" + aiHeroName);

        // 人类玩家初始调息（降低1点，如果是塞拉斯则降低2点）
        int humanInitialBacklashReduction = 1;
        if ("塞拉斯".equals(humanHeroName)) {
            humanInitialBacklashReduction += 1;
        }
        humanPlayer.setBacklash(Math.max(humanPlayer.getBacklash() - humanInitialBacklashReduction, 0));
        gameState.getGameLog().add("人类玩家初始调息：反噬值降低" + humanInitialBacklashReduction + "点");

        // AI初始调息（降低1点，如果是塞拉斯则降低2点）
        int aiInitialBacklashReduction = 1;
        if ("塞拉斯".equals(aiHeroName)) {
            aiInitialBacklashReduction += 1;
        }
        aiPlayer.setBacklash(Math.max(aiPlayer.getBacklash() - aiInitialBacklashReduction, 0));
        gameState.getGameLog().add("AI初始调息：反噬值降低" + aiInitialBacklashReduction + "点");

        // 初始化手牌
        List<Card> humanHand = new ArrayList<>();
        List<Card> aiHand = new ArrayList<>();

        // 每人抽取2张初始手牌
        for (int i = 0; i < 2; i++) {
            if (!deck.isEmpty()) {
                humanHand.add(deck.remove(0));
            }
            if (!deck.isEmpty()) {
                aiHand.add(deck.remove(0));
            }
        }

        gameState.setHumanHand(humanHand);
        gameState.setAiHand(aiHand);
        gameState.setCurrentTurn("HUMAN");
        gameState.setGameEnded(false);
        gameState.setHumanHasPlayedThisTurn(false);
        gameState.setAiHasPlayedThisTurn(false);
        gameState.setHumanDiscardedThisTurn(0);
        gameState.setAiDiscardedThisTurn(0);

        gameStates.put(gameId, gameState);

        gameState.getGameLog().add("牌堆包含" + deck.size() + "张卡牌，每人抽取2张手牌");
        
        return gameId;
    }
    
    /**
     * 创建完整的牌堆
     * 包含7种基础卡牌，每种卡牌在牌堆中有多张副本
     * @return 完整的牌堆
     */
    private List<Card> createFullDeck() {
        List<Card> deck = new ArrayList<>();
        
        // 从数据库获取基础卡牌模板
        List<Card> baseCards = cardRespository.findAll();
        
        if (baseCards.isEmpty()) {
            // 如果数据库为空，创建默认卡牌
            baseCards = createDefaultCards();
        }
        
        // 每种卡牌在牌堆中有4张副本，总共28张卡牌
        for (Card baseCard : baseCards) {
            for (int i = 0; i < 4; i++) {
                Card cardCopy = new Card();
                cardCopy.setCardName(baseCard.getCardName());
                cardCopy.setDamage(baseCard.getDamage());
                cardCopy.setHealing(baseCard.getHealing());
                cardCopy.setBacklashCost(baseCard.getBacklashCost());
                cardCopy.setDrawCards(baseCard.getDrawCards());
                cardCopy.setSelfBacklashReduce(baseCard.getSelfBacklashReduce());
                cardCopy.setOpponentBacklashIncrease(baseCard.getOpponentBacklashIncrease());
                cardCopy.setDrawWeight(baseCard.getDrawWeight());
                deck.add(cardCopy);
            }
        }
        
        return deck;
    }
    
    /**
     * 创建默认卡牌（当数据库为空时使用）
     * @return 默认卡牌列表
     */
    private List<Card> createDefaultCards() {
        List<Card> defaultCards = new ArrayList<>();

        defaultCards.add(new Card("魔力飞弹", 3, 0, 2, 0, 0, 0, 25));
        defaultCards.add(new Card("炎爆术", 12, 0, 8, 0, 0, 0, 10));
        defaultCards.add(new Card("生命回流", 0, 5, 3, 0, 0, 0, 20));
        defaultCards.add(new Card("精神冥想", 0, 0, 1, 4, 0, 0, 20));
        defaultCards.add(new Card("能量符文", 0, 0, 4, 8, 0, 0, 12));
        defaultCards.add(new Card("腐蚀诅咒", 2, 0, 3, 0, 0, 4, 15));
        defaultCards.add(new Card("连锁闪电", 7, 0, 5, 0, 0, 0, 18));

        return defaultCards;
    }
    
    /**
     * 开始人类回合（重置状态）
     * @param gameId 游戏ID
     * @return 游戏状态
     */
    public GameState startHumanTurn(String gameId) {
        GameState gameState = gameStates.get(gameId);
        if (gameState == null || gameState.isGameEnded()) {
            return null;
        }

        // 重置出牌状态和弃牌计数
        gameState.setHumanHasPlayedThisTurn(false);
        gameState.setHumanDiscardedThisTurn(0);

        return gameState;
    }
    
    /**
     * 人类玩家出牌
     * @param gameId 游戏ID
     * @param cardNames 卡牌名称列表
     * @return 游戏状态
     */
    public GameState playHumanCards(String gameId, List<String> cardNames) {
        GameState gameState = gameStates.get(gameId);
        if (gameState == null || gameState.isGameEnded() || !"HUMAN".equals(gameState.getCurrentTurn())) {
            return null;
        }
        
        // 检查是否已经出过牌
        if (gameState.isHumanHasPlayedThisTurn()) {
            gameState.getGameLog().add("本回合已经出过牌，无法再次出牌");
            return gameState;
        }
        
        Player humanPlayer = gameState.getHumanPlayer();
        Player aiPlayer = gameState.getAiPlayer();
        List<Card> humanHand = gameState.getHumanHand();
        
        // 只处理第一张卡牌（每回合只能出一张牌）
        if (!cardNames.isEmpty()) {
            String cardName = cardNames.get(0);
            // 从手牌中找到对应的卡牌
            Card cardToPlay = null;
            for (Card card : humanHand) {
                if (card.getCardName().equals(cardName)) {
                    cardToPlay = card;
                    break;
                }
            }
            
            if (cardToPlay != null) {
                String effect = cardService.applyCardEffect(cardToPlay, humanPlayer, aiPlayer);
                gameState.getGameLog().add("人类玩家使用" + cardName + "：" + effect);

                // 注意：根据Adjustment.md规则，所有卡牌都不再有抽牌效果

                // 从手牌中移除
                humanHand.remove(cardToPlay);

                // 保存人类玩家出的牌
                gameState.setHumanPlayedCard(cardToPlay);

                // 标记已出牌
                gameState.setHumanHasPlayedThisTurn(true);

                // 检查游戏是否结束
                checkGameEnd(gameState);

                // 注意：出牌后不自动结束回合，玩家需要手动点击"跳过回合"
            } else {
                gameState.getGameLog().add("无法使用卡牌：" + cardName + "（卡牌不在手牌中）");
            }
        }

        return gameState;
    }
    
    /**
     * 结束人类回合，开始AI回合
     * @param gameId 游戏ID
     * @return 游戏状态
     */
    public GameState endHumanTurn(String gameId) {
        GameState gameState = gameStates.get(gameId);
        if (gameState == null || gameState.isGameEnded()) {
            return null;
        }

        Player humanPlayer = gameState.getHumanPlayer();
        Player aiPlayer = gameState.getAiPlayer();

        // 人类玩家休止阶段：调息 + 抽牌
        // 调息阶段：反噬值降低1点基础，如果是塞拉斯则额外降低1点
        int humanBacklashReduction = 1;
        if ("塞拉斯".equals(humanPlayer.getHeroName())) {
            humanBacklashReduction += 1;
        }
        humanPlayer.setBacklash(Math.max(humanPlayer.getBacklash() - humanBacklashReduction, 0));
        gameState.getGameLog().add("人类玩家调息阶段：反噬值降低" + humanBacklashReduction + "点");

        // 反噬结算：检查是否受到反噬伤害（反噬值>10时受到5点伤害）
        if (humanPlayer.getBacklash() > 10) {
            humanPlayer.setHp(humanPlayer.getHp() - 5);
            gameState.getGameLog().add("魔力反噬！人类玩家受到5点反噬伤害");
        }

        // 感知阶段：抽2张牌
        drawCards(gameState, "HUMAN", 2);
        gameState.getGameLog().add("人类玩家抽取2张牌，当前手牌数：" + gameState.getHumanHand().size());

        // 切换到AI回合
        gameState.setCurrentTurn("AI");

        // 开始AI完整回合（调息 + 抽牌 + 出牌）
        return startAITurn(gameId);
    }
    
    /**
     * 开始AI回合
     * @param gameId 游戏ID
     * @return 游戏状态
     */
    public GameState startAITurn(String gameId) {
        GameState gameState = gameStates.get(gameId);
        if (gameState == null || gameState.isGameEnded()) {
            return null;
        }
        
        Player aiPlayer = gameState.getAiPlayer();
        Player humanPlayer = gameState.getHumanPlayer();
        
        // 调息阶段：反噬值降低1点基础
        int backlashReduction = 1;

        // 应用英雄天赋：塞拉斯额外降低1点反噬值
        if ("塞拉斯".equals(aiPlayer.getHeroName())) {
            backlashReduction += 1;
        }

        aiPlayer.setBacklash(Math.max(aiPlayer.getBacklash() - backlashReduction, 0));
        gameState.getGameLog().add("AI调息阶段：反噬值降低" + backlashReduction + "点");

        // 反噬结算：检查是否受到反噬伤害（反噬值>10时受到5点伤害）
        if (aiPlayer.getBacklash() > 10) {
            aiPlayer.setHp(aiPlayer.getHp() - 5);
            gameState.getGameLog().add("魔力反噬！AI受到5点反噬伤害");
        }
        
        // 感知阶段：抽2张牌
        drawCards(gameState, "AI", 2);
        
        // AI弃牌决策
        List<Card> aiHand = gameState.getAiHand();
        int aiAlreadyDiscarded = gameState.getAiDiscardedThisTurn();
        
        if (aiService.shouldAIDiscard(aiPlayer, humanPlayer, aiHand.size(), aiAlreadyDiscarded)) {
            List<Card> cardsToDiscard = aiService.makeAIDiscardDecision(aiPlayer, humanPlayer, aiHand, aiAlreadyDiscarded);
            
            if (!cardsToDiscard.isEmpty()) {
                StringBuilder discardLog = new StringBuilder("AI弃掉了：");
                for (Card card : cardsToDiscard) {
                    aiHand.remove(card);
                    discardLog.append(card.getCardName()).append(" ");
                }
                gameState.getGameLog().add(discardLog.toString());
                gameState.setAiDiscardedThisTurn(aiAlreadyDiscarded + cardsToDiscard.size());
            }
        }
        
        // AI决策（每回合只出一张牌）
        List<Card> selectedCards = aiService.makeAIDecision(aiPlayer, humanPlayer, aiHand);
        
        // AI只出一张牌
        if (!selectedCards.isEmpty()) {
            Card card = selectedCards.get(0);
            String effect = cardService.applyCardEffect(card, aiPlayer, humanPlayer);
            gameState.getGameLog().add("AI使用" + card.getCardName() + "：" + effect);

            // 注意：根据Adjustment.md规则，所有卡牌都不再有抽牌效果

            aiHand.remove(card);

            // 保存AI出的牌，供前端显示
            gameState.setAiPlayedCard(card);
            gameState.setAiHasPlayedThisTurn(true);
        } else {
            gameState.getGameLog().add("AI本回合没有出牌");
            gameState.setAiPlayedCard(null);
        }
        
        // 注意：AI回合中不应该处理人类玩家的调息，这应该在人类回合结束时处理
        
        // 检查游戏是否结束
        checkGameEnd(gameState);
        
        // 切换回人类回合
        if (!gameState.isGameEnded()) {
            gameState.setCurrentTurn("HUMAN");
            gameState.setHumanHasPlayedThisTurn(false);
            gameState.setHumanDiscardedThisTurn(0); // 重置人类弃牌计数
            gameState.setAiDiscardedThisTurn(0); // 重置AI弃牌计数
            gameState.getGameLog().add("轮到人类玩家回合");
        }
        
        return gameState;
    }
    
    /**
     * 抽牌（使用权重抽卡）
     * @param gameState 游戏状态
     * @param playerType 玩家类型 ("HUMAN" 或 "AI")
     * @param count 抽牌数量
     */
    private void drawCards(GameState gameState, String playerType, int count) {
        List<Card> deck = gameState.getDeck();
        List<Card> hand = "HUMAN".equals(playerType) ? gameState.getHumanHand() : gameState.getAiHand();
        
        for (int i = 0; i < count && hand.size() < 4; i++) {
            // 如果牌堆为空，重新生成牌堆
            if (deck.isEmpty()) {
                reshuffleDeck(gameState);
                deck = gameState.getDeck();
                gameState.getGameLog().add("牌堆已空，自动重新洗牌生成新牌堆！");
            }
            
            // 如果重新洗牌后仍然为空，则无法抽牌
            if (deck.isEmpty()) {
                gameState.getGameLog().add("无法抽牌：牌堆为空且无法重新生成");
                break;
            }
            
            // 使用权重抽卡
            Card drawnCard = cardService.drawCardByWeight(deck);
            if (drawnCard != null) {
                hand.add(drawnCard);
                deck.remove(drawnCard);
            }
        }
        
        // 记录抽牌结果 - 移除多余的抽牌日志
        // if (count > 0 && hand.size() < 4) {
        //     int actualDrawCount = Math.min(count, 4 - hand.size());
        //     gameState.getGameLog().add(playerType + "抽取了" + actualDrawCount + "张牌，当前手牌数：" + hand.size());
        // }
    }
    
    /**
     * 重新洗牌生成新牌堆
     * @param gameState 游戏状态
     */
    private void reshuffleDeck(GameState gameState) {
        // 创建新的完整牌堆
        List<Card> newDeck = createFullDeck();
        Collections.shuffle(newDeck);
        gameState.setDeck(newDeck);
        
        gameState.getGameLog().add("重新生成牌堆，包含" + newDeck.size() + "张卡牌");
    }
    
    /**
     * 检查游戏是否结束
     * @param gameState 游戏状态
     */
    private void checkGameEnd(GameState gameState) {
        Player humanPlayer = gameState.getHumanPlayer();
        Player aiPlayer = gameState.getAiPlayer();
        
        if (humanPlayer.getHp() <= 0) {
            gameState.setGameEnded(true);
            gameState.setWinner("AI");
            gameState.getGameLog().add("游戏结束！AI获胜！");
        } else if (aiPlayer.getHp() <= 0) {
            gameState.setGameEnded(true);
            gameState.setWinner("HUMAN");
            gameState.getGameLog().add("游戏结束！人类玩家获胜！");
        }
    }
    
    /**
     * 获取游戏状态
     * @param gameId 游戏ID
     * @return 游戏状态
     */
    public GameState getGameState(String gameId) {
        return gameStates.get(gameId);
    }
    
    /**
     * 获取所有可用英雄
     * @return 英雄名称列表
     */
    public List<String> getAvailableHeroes() {
        List<Hero> heroes = heroRespository.findAll();
        List<String> heroNames = new ArrayList<>();
        for (Hero hero : heroes) {
            heroNames.add(hero.getHeroName());
        }
        return heroNames;
    }
    
    /**
     * 手动重新洗牌（玩家可以主动触发）
     * @param gameId 游戏ID
     * @return 游戏状态
     */
    public GameState reshuffleDeck(String gameId) {
        GameState gameState = gameStates.get(gameId);
        if (gameState == null || gameState.isGameEnded()) {
            return null;
        }
        
        reshuffleDeck(gameState);
        return gameState;
    }
    
    /**
     * 获取当前牌堆剩余卡牌数量
     * @param gameId 游戏ID
     * @return 牌堆剩余卡牌数量
     */
    public int getDeckSize(String gameId) {
        GameState gameState = gameStates.get(gameId);
        if (gameState == null) {
            return 0;
        }
        return gameState.getDeck().size();
    }
    
    /**
     * 人类玩家弃牌
     * @param gameId 游戏ID
     * @param cardNames 要弃掉的卡牌名称列表
     * @return 游戏状态
     */
    public GameState discardHumanCards(String gameId, List<String> cardNames) {
        GameState gameState = gameStates.get(gameId);
        if (gameState == null || gameState.isGameEnded() || !"HUMAN".equals(gameState.getCurrentTurn())) {
            return null;
        }
        
        // 检查弃牌数量限制（每回合最多1张）
        int currentDiscarded = gameState.getHumanDiscardedThisTurn();
        System.out.println("弃牌检查 - 当前已弃牌: " + currentDiscarded + ", 本次要弃牌: " + cardNames.size() + ", 总计: " + (currentDiscarded + cardNames.size()));
        if (currentDiscarded + cardNames.size() > 1) {
            gameState.getGameLog().add("每回合最多只能弃牌1张，当前已弃牌" + currentDiscarded + "张");
            System.out.println("弃牌被拒绝 - 超过限制");
            return gameState;
        }
        
        List<Card> humanHand = gameState.getHumanHand();
        List<Card> discardedCards = new ArrayList<>();
        
        // 处理每张要弃掉的卡牌
        for (String cardName : cardNames) {
            Card cardToDiscard = null;
            for (Card card : humanHand) {
                if (card.getCardName().equals(cardName)) {
                    cardToDiscard = card;
                    break;
                }
            }
            
            if (cardToDiscard != null) {
                humanHand.remove(cardToDiscard);
                discardedCards.add(cardToDiscard);
                gameState.getGameLog().add("人类玩家弃掉" + cardName);
            } else {
                gameState.getGameLog().add("无法弃掉卡牌：" + cardName + "（卡牌不在手牌中）");
            }
        }
        
        // 更新弃牌计数
        gameState.setHumanDiscardedThisTurn(currentDiscarded + discardedCards.size());
        System.out.println("弃牌成功 - 实际弃掉: " + discardedCards.size() + "张, 累计弃牌: " + gameState.getHumanDiscardedThisTurn() + "张");

        // 注意：弃牌也算是一种行动，但不设置humanHasPlayedThisTurn为true，
        // 因为这个字段专门用于出牌状态

        // 检查游戏是否结束
        checkGameEnd(gameState);

        // 注意：弃牌后不自动结束回合，玩家需要手动点击"跳过回合"

        // 将弃掉的卡牌加入弃牌堆（这里简化处理，实际可以加入玩家的弃牌堆）
        // 注意：当前实现中弃牌堆没有在GameState中单独管理，卡牌直接丢弃

        return gameState;
    }
    
    /**
     * 清理游戏状态（用于测试或重置）
     * @param gameId 游戏ID
     */
    public void clearGameState(String gameId) {
        gameStates.remove(gameId);
    }
}
