package travel.entity;

import lombok.Getter;

@Getter
public class InvitationList {
    private int id;
    private String title;
    private String createDate;
    private String user;
    private double percent;

    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setPercent(double percent) {
        this.percent = percent;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setUser(String user) {
        this.user = user;
    }
}
