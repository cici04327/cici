package travel.tests.api.InvitationServiceTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import travel.domain.InvitationDetail;
import travel.data.DataJdbcInvitationDetailRepository;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional  // 测试完自动回滚，保持数据库整洁
public class InvitationServiceIntegrationTest {

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private DataJdbcInvitationDetailRepository invitationDetailRepository;

    private InvitationDetail testDetail;

    @BeforeEach
    void setup() {
        // 先插入一条测试数据
        String id = "inv123";
        invitationDetailRepository.insertInvitationDetail(
                id,
                "集成测试活动",
                "集成测试活动描述",
                LocalDate.of(2025, 7, 10),
                LocalDate.of(2025, 7, 12),
                20,
                5,
                LocalDate.of(2025, 7, 8)

        );
        // 读取插入的数据方便断言
        List<InvitationDetail> details = invitationDetailRepository.findInvitationDetailById(id);
        testDetail = details.isEmpty() ? null : details.get(0);
    }

    @Test
    @DisplayName("集成测试：根据ID查询邀请函详情")
    void testDisplayById() {
        assertThat(testDetail).isNotNull();

        List<InvitationDetail> result = invitationService.display(testDetail.getId());

        assertThat(result).isNotEmpty();
        InvitationDetail detail = result.get(0);

        assertThat(detail.getId()).isEqualTo(testDetail.getId());
        assertThat(detail.getTitle()).isEqualTo("集成测试活动");
        assertThat(detail.getDescription()).isEqualTo("集成测试活动描述");
        assertThat(detail.getStartDate()).isEqualTo(LocalDate.of(2025, 7, 10));
        assertThat(detail.getEndDate()).isEqualTo(LocalDate.of(2025, 7, 12));
        assertThat(detail.getNumber()).isEqualTo(20);
        assertThat(detail.getRegistered()).isEqualTo(5);
        assertThat(detail.getDeadline()).isEqualTo(LocalDate.of(2025, 7, 8));
    }


}
