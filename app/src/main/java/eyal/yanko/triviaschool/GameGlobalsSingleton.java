package eyal.yanko.triviaschool;

import java.util.ArrayList;
import java.util.List;

public class GameGlobalsSingleton {
    private List<Question> gameQuestionList,allLevelsQuestions;
    private final int questionsInGame;
    private int currentLevel;
    private User currentUser;

    private GameGlobalsSingleton(){
        gameQuestionList = new ArrayList<>();
        allLevelsQuestions = new ArrayList<>();
        questionsInGame = 5;
    }

    private static class SingletonHelper{
        private static final GameGlobalsSingleton INSTANCE = new GameGlobalsSingleton();
    }

    public User getCurrentUser(){
        return currentUser;
    }
    public void setCurrentUser(User user){
        currentUser = user;
    }

    public static GameGlobalsSingleton getInstance(){
        return SingletonHelper.INSTANCE;
    }

    public List<Question> getGameQuestionList(){
        return gameQuestionList;
    }

    public void setGameQuestionList(List<Question> list){
        gameQuestionList = list;
    }

    public int getQuestionsInGame(){
        return questionsInGame;
    }

    public void clearQuestionList(){
        gameQuestionList.clear();
    }

    public void clearLevelQuestionList(){
        allLevelsQuestions.clear();
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(int currentLevel) {
        this.currentLevel = currentLevel;
    }

    public List<Question> getAllLevelsQuestions() {
        return allLevelsQuestions;
    }

    public void setAllLevelsQuestions(List<Question> allLevelsQuestions) {
        this.allLevelsQuestions = allLevelsQuestions;
    }
}
