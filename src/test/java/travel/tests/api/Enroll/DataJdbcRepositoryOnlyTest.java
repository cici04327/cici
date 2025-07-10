package travel.tests.api.Enroll;
import org.apache.logging.log4j.core.script.Script;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import travel.data.DataJdbcInvitationRepository;
import travel.data.DataJdbcParticipantRepository;
import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest
@Sql(scripts = "classpath:travel_together.sql")
@Transactional
public class DataJdbcRepositoryOnlyTest {
    @Autowired
    private DataJdbcInvitationRepository invitationRepository;
    @Autowired
    private DataJdbcParticipantRepository participantRepository;
    private LocalDate now;
    @BeforeEach
    void setup() {
        now = LocalDate.now();
    }
    @Test
    @DisplayName("成功报名")
    @Sql(statements = {
            "INSERT INTO invitation (id, title, description, start_date, end_date, number, user, deadline, registered) VALUES ('inv_success', '允许报名邀请', '用于测试成功报名', DATE_ADD(CURRENT_DATE, INTERVAL 2 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 4 DAY), 5, 'alice', DATE_ADD(CURRENT_DATE, INTERVAL 1 DAY), 0)",
            "INSERT INTO partricipant (invitation_id, user) VALUES ('inv_success', 'lisi')"
    })
    void testSuccessfulEnroll() {
        // 插入一个新的参与者，确保不会产生唯一索引冲突
        participantRepository.insertParticipant("inv_success", "lisi");
        // 验证参与者是否成功插入
        boolean exists = participantRepository.existsParticipant("inv_success", "lisi");
        assertThat(exists).isTrue();
    }
}