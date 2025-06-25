package travel.tests.m;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import travel.data.DataJdbcInvitationRepository;
import travel.domain.Invitation;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@Sql(scripts = "classpath:db/migration/V1__init.sql")  // 初始化 schema
public class DataJdbcInvitationRepositoryQueryTest {

    @Container
    private static final MySQLContainer<?> mysql =
            new MySQLContainer<>("mysql:8.0")
                    .withDatabaseName("travel")
                    .withUsername("testUser")
                    .withPassword("testPass");

    @Autowired
    private DataJdbcInvitationRepository repository;

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Test
    void testInsertInvitationWithQueryAnnotation() {
        // Arrange
        String id = UUID.randomUUID().toString();
        LocalDate now = LocalDate.now();

        // Act
        repository.insertInvitation(
                id,
                "桂林山水之旅",
                "漓江、象鼻山风景体验",
                now.plusDays(3),
                now.plusDays(7),
                20,
                "user007",
                now.plusDays(2),
                "10%",
                0
        );

        // Assert
        Invitation saved = repository.findInvitationById(id);

        assertThat(saved).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("桂林山水之旅");
        assertThat(saved.getUser()).isEqualTo("user007");
        assertThat(saved.getNumber()).isEqualTo(20);
        assertThat(saved.getDeadline()).isEqualTo(now.plusDays(2));
    }

}
