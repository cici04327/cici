package travel.tests.api.DisplayAllInvitationList;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import travel.domain.InvitationList;
import travel.data.DataJdbcInvitationListRepository;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class DisplayAllInvitationListTest {

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private DataJdbcInvitationListRepository invitationListRepository;

    @Test
    @DisplayName("应返回所有邀请列表（带初始化数据）")
    void displayAllInvitationList_ShouldReturnInsertedData() {
        // Arrange: 插入两条邀请列表数据
        invitationListRepository.insertInvitationList("id-1", "测试邀请1", LocalDate.now(), "user1", null);
        invitationListRepository.insertInvitationList("id-2", "测试邀请2", LocalDate.now(), "user2", null);

        // Act: 调用服务方法
        List<InvitationList> results = invitationService.displayAllInvitationList();

        // Assert: 校验返回内容
        assertThat(results).isNotNull();
        assertThat(results).hasSizeGreaterThanOrEqualTo(2);

        assertThat(results).anySatisfy(item -> {
            assertThat(item.getId()).isEqualTo("id-1");
            assertThat(item.getTitle()).isEqualTo("测试邀请1");
        });

        assertThat(results).anySatisfy(item -> {
            assertThat(item.getId()).isEqualTo("id-2");
            assertThat(item.getTitle()).isEqualTo("测试邀请2");
        });
    }
}
