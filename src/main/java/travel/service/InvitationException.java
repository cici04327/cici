package travel.service;

public class InvitationException extends RuntimeException{
    private int code;
    public InvitationException(int code,String Message) {
        super(Message);
        this.code = code;
    }
    public int getCode() {
        return code;
    }
}
