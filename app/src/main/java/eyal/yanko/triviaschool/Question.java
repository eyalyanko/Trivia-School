package eyal.yanko.triviaschool;

import java.io.Serializable;

public class Question implements Serializable {
    private String questionText;
    private String ansWrong1;
    private String ansWrong2;
    private String ansWrong3;
    private String ansCorrect;
    private String id;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getAnsCorrect() { return ansCorrect; }
    public void setAnsCorrect(String ansCorrect) { this.ansCorrect = ansCorrect; }

    public String getAnsWrong1() { return ansWrong1; }
    public void setAnsWrong1(String ansWrong1) { this.ansWrong1 = ansWrong1; }

    public String getAnsWrong2() { return ansWrong2; }
    public void setAnsWrong2(String ansWrong2) { this.ansWrong2 = ansWrong2; }

    public String getAnsWrong3() { return ansWrong3; }
    public void setAnsWrong3(String ansWrong3) { this.ansWrong3 = ansWrong3; }

    @Override
    public String toString() {
        return "Question{" +
                "id=" + id + '\'' +
                ", queText='" + questionText +
                '}';
    }
}
