package travel.entity;

import lombok.Getter;

@Getter
public class Invitation {
    private int id;
    private String title;
    private String description;
    private String startDate;
    private String endDate;
    private int number;
    private String user;
    private String deadline;
    private String percent;
    private int registered;

    public void setRegistered(int registered) {
        this.registered = registered;
    }

    public void setPercent(String percent) {
        this.percent = percent;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNumber(int member) {
        this.number = member;
    }

    public void setStartDate(String stardata) {
        this.startDate = stardata;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setUser(String user) {
        this.user = user;
    }
}
