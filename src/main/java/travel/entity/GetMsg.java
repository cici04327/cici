package travel.entity;

import java.util.List;

public class GetMsg {
    private int code;
    private List<Tourist> data;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public List<Tourist> getData() {
        return data;
    }

    public void setData(List<Tourist> data) {
        this.data = data;
    }
}
