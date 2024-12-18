package travel.data;

import org.springframework.stereotype.Component;
import travel.entity.User;

import java.util.ArrayList;
import java.util.List;
@Component
public class UserRepository {
    private List<User> users = new ArrayList<User>();
    public List<User> getUsers() {
        return users;
    }
    public void saveUser(User user) {
        users.add(user);
    }

}
