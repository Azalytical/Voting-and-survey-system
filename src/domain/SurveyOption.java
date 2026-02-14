package domain;

/**
 * Вариант ответа в опросе.
 * Демонстрирует композицию — Survey содержит список SurveyOption.
 */
public class SurveyOption {
    private final String id;
    private String text;
    private int voteCount;

    public SurveyOption(String id, String text) {
        this.id = id;
        this.text = text;
        this.voteCount = 0;
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getVoteCount() {
        return voteCount;
    }

    public void incrementVotes() {
        this.voteCount++;
    }

    public void decrementVotes() {
        if (this.voteCount > 0) {
            this.voteCount--;
        }
    }

    @Override
    public String toString() {
        return text + " [" + voteCount + " гол.]";
    }
}
