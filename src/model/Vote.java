package model;

import java.time.LocalDateTime;

// голос - факт того что юзер выбрал вариант
public class Vote {
    private final String id;
    private final String userId;
    private final String surveyId;
    private final String optionId;
    private final LocalDateTime timestamp;

    public Vote(String id, String userId, String surveyId, String optionId) {
        this.id = id;
        this.userId = userId;
        this.surveyId = surveyId;
        this.optionId = optionId;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getSurveyId() {
        return surveyId;
    }

    public String getOptionId() {
        return optionId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Голос: user=" + userId + ", option=" + optionId + ", time=" + timestamp;
    }
}
