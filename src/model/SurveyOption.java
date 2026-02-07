package model;

// вариант ответа в опросе
public class SurveyOption {
    private final String id;
    private String text;
    private int voteCount; // счётчик голосов для быстрого доступа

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

    // прибавить голос
    public void incrementVotes() {
        this.voteCount++;
    }

    // убрать голос (если разрешена отмена)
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
