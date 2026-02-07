package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// опрос - главная сущность, содержит вопрос и варианты ответов
public class Survey {
    private final String id;
    private String question;
    private String description;
    private SurveyType type;
    private SurveyStatus status;
    private SurveyVisibility visibility;
    private final String creatorId; // кто создал опрос
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean allowChangeVote; // можно ли менять голос
    private final List<SurveyOption> options;

    public Survey(String id, String question, String description, String creatorId) {
        this.id = id;
        this.question = question;
        this.description = description;
        this.creatorId = creatorId;
        this.type = SurveyType.SINGLE_CHOICE;
        this.status = SurveyStatus.PENDING;
        this.visibility = SurveyVisibility.PUBLIC;
        this.allowChangeVote = false;
        this.options = new ArrayList<>();
    }

    // добавить вариант ответа
    public void addOption(SurveyOption option) {
        options.add(option);
    }

    // удалить вариант (пока опрос не начался)
    public boolean removeOption(String optionId) {
        if (status != SurveyStatus.PENDING) {
            return false;
        }
        return options.removeIf(o -> o.getId().equals(optionId));
    }

    // получить общее кол-во голосов
    public int getTotalVotes() {
        int total = 0;
        for (SurveyOption opt : options) {
            total += opt.getVoteCount();
        }
        return total;
    }

    // проверить не истёк ли срок
    public boolean isExpired() {
        if (endDate == null) return false;
        return LocalDateTime.now().isAfter(endDate);
    }

    // проверить начался ли уже опрос
    public boolean isStarted() {
        if (startDate == null) return true; // если дата не задана - считаем что уже начался
        return LocalDateTime.now().isAfter(startDate);
    }

    // -- геттеры/сеттеры --

    public String getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public SurveyType getType() {
        return type;
    }

    public void setType(SurveyType type) {
        this.type = type;
    }

    public SurveyStatus getStatus() {
        return status;
    }

    public void setStatus(SurveyStatus status) {
        this.status = status;
    }

    public SurveyVisibility getVisibility() {
        return visibility;
    }

    public void setVisibility(SurveyVisibility visibility) {
        this.visibility = visibility;
    }

    public String getCreatorId() {
        return creatorId;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public boolean isAllowChangeVote() {
        return allowChangeVote;
    }

    public void setAllowChangeVote(boolean allowChangeVote) {
        this.allowChangeVote = allowChangeVote;
    }

    public List<SurveyOption> getOptions() {
        return options;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + question + " (" + status + ", " + type + ")";
    }
}
