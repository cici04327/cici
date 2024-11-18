package travel.service;

import org.springframework.stereotype.Service;
import travel.data.UserRepository;
import travel.entity.User;

@Service
public class LoginService {
    private final UserRepository ur;
    public LoginService(UserRepository ur) {
        this.ur = ur;
    }
    public void register(User user){
        String username = user.getUsername();
        String password = user.getPassword();
        if(username != null && password != null) {
            if(username.isEmpty() || password.isEmpty()){
                throw new InvitationException(400,"注册失败，用户名或密码不能为空");
            }
            for(User u: ur.getUsers()){
                if(u.getUsername().equals(user.getUsername())){
                    throw new InvitationException(400,"用户名重复");
                }
            }
            ur.saveUser(user);
            throw new InvitationException(200,"注册成功");
        }

    }
    public void login(User user){
        String username = user.getUsername();
        String password = user.getPassword();
        if(username != null && password != null) {
            for(User u: ur.getUsers()){
                if(u.getUsername().equals(username)&&u.getPassword().equals(password)){
                    throw new InvitationException(200,"登录成功");
                }
                if(ur.getUsers().size()-1==ur.getUsers().indexOf(u)){
                    if(!u.getUsername().equals(username)||!u.getPassword().equals(password)){
                        throw new InvitationException(400,"登录失败，用户名或密码错误");
                    }
                }
            }
        }
        if(username == null || password == null){
            throw new InvitationException(400,"登录失败，用户名或密码不能为空");
        }
    }
}
