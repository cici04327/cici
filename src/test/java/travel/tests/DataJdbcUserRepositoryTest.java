package travel.tests;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import travel.data.DataJdbcUserRepository;
import travel.entity.User;
import travel.tests.config.TestDatasourceConfig;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.UUID;

@DataJdbcTest
@Sql("classpath:s.sql")
@Import(TestDatasourceConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class DataJdbcUserRepositoryTest {
    @Autowired
    private DataJdbcUserRepository userRepository;

    @Test
    public void testFindByUsername() {
        String id = UUID.randomUUID().toString();
        String username = "testUser";
        String password = "testPassword";
        String phoneNumber = "1234567890";
        String email = "test@example.com";

        userRepository.addUser(id, username, password, phoneNumber, email);

        User user = userRepository.findByUsername(username);

        assertThat(user).isNotNull();
        assertThat(user.getUsername()).isEqualTo(username);
        assertThat(user.getPassword()).isEqualTo(password);
    }
}
