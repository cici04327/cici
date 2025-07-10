package travel.service;

import org.springframework.stereotype.Service;
import travel.data.DataJdbcUserRepository;
import travel.domain.User;

@Service
public class LoginService {
    private final DataJdbcUserRepository ur;
    public LoginService(DataJdbcUserRepository ur) {
        this.ur = ur;
    }
    public void register(User user){
        String username = user.getUsername();
        String password = user.getPassword();
        if(username != null && password != null) {
            if(username.isEmpty() || password.isEmpty()){
                throw new InvitationException(400,"注册失败，用户名或密码不能为空");
            }
            for(User u: ur.findAll()){
                if(u.getUsername().equals(user.getUsername())){
                    throw new InvitationException(400,"用户名重复");
                }
            }
            ur.save(user);
            throw new InvitationException(200,"注册成功");
        }

    }

    public void login(User user){
        String username = user.getUsername();
        String password = user.getPassword();
        if(username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            throw new InvitationException(400,"登录失败，用户名或密码不能为空");
        }
        if (user.getAge() == null) {
            throw new InvitationException(400, "年龄不能为空");
        }
        if (user.getAge() < 20 || user.getAge() > 50) {
            throw new InvitationException(400, "年龄必须在20到50之间");
        }

        if(username.toLowerCase().startsWith("admin")) {
            throw new InvitationException(400, "不能以admin开头");
        }
        for(User u: ur.findAll()){
            if(u.getUsername().equals(username)&&u.getPassword().equals(password)){
                throw new InvitationException(200,"登录成功");
            }

            if(ur.findAll().size()-1==ur.findAll().indexOf(u)){
                if(!u.getUsername().equals(username)||!u.getPassword().equals(password)){
                    throw new InvitationException(400,"登录失败，用户名或密码错误");
                }
            }
        }

    }

}
