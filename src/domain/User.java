package domain;

/**
 * Пользователь системы — может голосовать и создавать опросы.
 */
public class User {
    private final String id;
    private String username;
    private String password;
    private boolean canVote;

    public User(String id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.canVote = true;
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isCanVote() {
        return canVote;
    }

    public void setCanVote(boolean canVote) {
        this.canVote = canVote;
    }

    @Override
    public String toString() {
        return username + " (id=" + id + ")";
    }
}
