package travel.entity;

import lombok.Getter;

@Getter
public class InvitationDetail {
    private int id;
    private String title;
    private String description;
    private String startDate;
    private String endDate;
    private int number;
    private int registered;
    private String deadline;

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

    public void setNumber(int number) {
        this.number = number;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public void setRegistered(int registered) {
        this.registered = registered;
    }
}
