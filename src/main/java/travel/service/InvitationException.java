package travel.service;

public class InvitationException extends RuntimeException{
    private int code;
    public InvitationException(int code, String Message) {
        super(Message);
        this.code = Integer.parseInt(String.valueOf(code));
    }
    public int getCode() {
        return code;
    }
    public InvitationException(String message, Object... arguments) {
        super(String.format(message, arguments));
    }
}
