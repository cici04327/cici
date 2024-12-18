package travel.entity;

import lombok.Getter;

@Getter
public class Tourist {
    private String name;
    private String created;


    public void setCreated(String created) {
        this.created = created;
    }

    public void setName(String name) {
        this.name = name;
    }



}
