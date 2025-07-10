package travel.tests.api.NoExpiredInvitation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;
import travel.domain.InvitationList;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@Rollback  // 防止污染数据库，可视情况去掉
class InvitationServiceIntegrationTest {

    @Autowired
    private InvitationService invitationService;

    @Test
    @DisplayName("未登录用户可查看未过期或未报满的邀请函列表（集成测试）")
    void testDisplayNoExpiredInvitationList_shouldReturnUnexpiredOrNotFullInvitations() {
        List<InvitationList> result = invitationService.displayNoExpiredInvitationList();

        assertThat(result).isNotNull();
        assertThat(result).isNotEmpty();

        for (InvitationList invitation : result) {
            String percentStr = invitation.getPercent();
            if (percentStr == null) continue;

            double percent = Double.parseDouble(percentStr.replace("%", ""));
            boolean notFull = percent < 100.0;

            boolean notExpired = invitation.getCreateDate().plusDays(7).isAfter(LocalDate.now());

            assertThat(notExpired || notFull)
                    .as("必须未过期或未报满，id=" + invitation.getId())
                    .isTrue();


        }
    }

}