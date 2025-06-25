package travel.data;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import travel.domain.User;

import java.util.List;
@Repository("djUserRepository")


public interface DataJdbcUserRepository extends CrudRepository<User, String> {

    @Override
    List<User> findAll();

    @Override
    User save(User user);

    @Query("SELECT * FROM user WHERE username = :username")
    User findByUsername(@Param("username") String username);

    // Only use the insert query if you really need to do manual insertion
    @Modifying
    @Query("INSERT INTO user(id, username, password, phoneNumber, email) VALUES(:id, :username, :password, :phoneNumber, :email)")
    void addUser(@Param("id") String id,
                 @Param("username") String username,
                 @Param("password") String password,
                 @Param("phoneNumber") String phoneNumber,
                 @Param("email") String email);
}



