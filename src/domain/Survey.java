package domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Абстрактный базовый класс опроса.
 * Демонстрирует: абстрактный класс, композицию (содержит SurveyOption и Category),
 * наследование (SingleChoiceSurvey, MultipleChoiceSurvey).
 *
 * LSP: наследники полностью заменяют базовый класс.
 */
public abstract class Survey {
    private final String id;
    private String title;
    private String description;
    private SurveyStatus status;
    private SurveyVisibility visibility;
    private final String creatorId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean allowChangeVote;
    private final List<SurveyOption> options;
    private Category category;

    protected Survey(String id, String title, String description, String creatorId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.creatorId = creatorId;
        this.status = SurveyStatus.PENDING;
        this.visibility = SurveyVisibility.PUBLIC;
        this.allowChangeVote = false;
        this.options = new ArrayList<>();
    }

    /**
     * Возвращает название типа опроса для отображения.
     */
    public abstract String getTypeName();

    /**
     * Возвращает true, если опрос допускает множественный выбор.
     */
    public abstract boolean isMultipleChoice();

    public void addOption(SurveyOption option) {
        options.add(option);
    }

    public boolean removeOption(String optionId) {
        if (status != SurveyStatus.PENDING) {
            return false;
        }
        return options.removeIf(o -> o.getId().equals(optionId));
    }

    public int getTotalVotes() {
        int total = 0;
        for (SurveyOption opt : options) {
            total += opt.getVoteCount();
        }
        return total;
    }

    public boolean isExpired() {
        if (endDate == null) return false;
        return LocalDateTime.now().isAfter(endDate);
    }

    public boolean isStarted() {
        if (startDate == null) return true;
        return LocalDateTime.now().isAfter(startDate);
    }

    // -- геттеры / сеттеры --

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
        return Collections.unmodifiableList(options);
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + title + " (" + status + ", " + getTypeName() + ")";
    }
}
