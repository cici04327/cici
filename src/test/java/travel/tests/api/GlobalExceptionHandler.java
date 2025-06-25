package travel.tests.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.*;
import travel.domain.PostMsg;
import travel.service.InvitationException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvitationException.class)
    @ResponseStatus(HttpStatus.OK)  // 返回 200，业务错误通过 code 字段传递
    public PostMsg handleInvitationException(InvitationException e) {
        PostMsg msg = new PostMsg();
        msg.setCode(e.getCode());
        msg.setMsg(e.getMessage());
        return msg;
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public PostMsg handleOtherExceptions(Exception e) {
        PostMsg msg = new PostMsg();
        msg.setCode(500);
        msg.setMsg("服务器异常：" + e.getMessage());
        return msg;
    }
    @ExceptionHandler(ServletRequestBindingException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleServletRequestBindingException(ServletRequestBindingException ex) {
        return Map.of(
                "code", 400,
                "msg", "请求参数错误：" + ex.getMessage()
        );
    }

}
