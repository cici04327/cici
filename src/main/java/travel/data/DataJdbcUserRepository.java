package travel.data;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import travel.entity.User;

import java.util.List;
@Repository("djUserRepository")
public interface DataJdbcUserRepository extends CrudRepository<User, String> {
    @Override
    List<User> findAll();
    @Override
    User save(User user);

}
