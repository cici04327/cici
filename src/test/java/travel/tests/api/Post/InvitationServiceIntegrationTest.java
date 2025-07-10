package travel.tests.api.Post;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import travel.domain.Invitation;
import travel.service.InvitationException;
import travel.service.InvitationService;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;



@SpringBootTest
@ActiveProfiles("physical")  //
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional  // 测试结束后回滚，保持数据库干净
public class InvitationServiceIntegrationTest {

    @Autowired
    private InvitationService invitationService;

    /**
     * 测试正常发布邀请函
     */
    @Test
    void addInvitation_ShouldSucceed() {
        Invitation invitation = Invitation.builder()
                .title("Sample Invitation")
                .description("Test invitation")
                .startDate(LocalDate.now().plusDays(5))
                .deadline(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(10))
                .number(100)
                .build();

        //  不应该抛出异常，直接调用
        try {
            invitationService.add(invitation, "testUser");
        } catch (InvitationException ex) {
            if (!"发布成功".equals(ex.getMessage())) {
                throw ex;  // 只有当异常消息不是“发布成功”时，才抛出异常
            }
        }
    }


    /**
     * 测试发布时标题为空抛异常
     */
    @Test
    void addInvitation_WithEmptyTitle_ShouldThrow() {
        Invitation invitation = Invitation.builder()
                .id("inv123")
                .title(" ") // 空格标题，模拟空标题
                .description("Test invitation")
                .startDate(LocalDate.now().plusDays(10))  // startDate 比 deadline 晚，避免日期校验错误
                .endDate(LocalDate.now().plusDays(15))
                .number(100)
                .user("user001")
                .deadline(LocalDate.now().plusDays(5))  // deadline 早于 startDate，避免触发日期错误
                .percent("80%")
                .registered(50)
                .attachment("file.pdf")
                .creator("creator001")
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("标题不能为空或仅为空格");
    }

    @Test
    void addInvitation_WithNullInvitation_ShouldThrow() {
        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(null, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("邀请不能为空");
    }
    @Test
    void addInvitation_WithEmptyUsername_ShouldThrow() {
        Invitation invitation = Invitation.builder()
                .id("inv123")
                .title("Sample")
                .description("desc")
                .startDate(LocalDate.now().plusDays(2))
                .endDate(LocalDate.now().plusDays(5))
                .deadline(LocalDate.now().plusDays(1))
                .number(10)
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, " "), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("用户名不能为空");
    }
    @Test
    void addInvitation_TitleTooLong_ShouldThrow() {
        String longTitle = "A".repeat(101);
        Invitation invitation = Invitation.builder()
                .id("inv123")
                .title(longTitle)
                .description("desc")
                .startDate(LocalDate.now().plusDays(2))
                .endDate(LocalDate.now().plusDays(5))
                .deadline(LocalDate.now().plusDays(1))
                .number(10)
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("标题不能超过100字符");
    }
    @Test
    void addInvitation_DeadlineAfterStartDate_ShouldThrow() {
        Invitation invitation = Invitation.builder()
                .id("inv123")
                .title("Valid Title")
                .description("desc")
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(10))
                .deadline(LocalDate.now().plusDays(6))  // 报名截止晚于开始日期
                .number(10)
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("发布失败，报名截止日期不能晚于开始日期");
    }

    /**
     * 测试发布时报名人数为0抛异常
     */
    @Test
    void addInvitation_WithZeroNumber_ShouldThrow() {
        Invitation invitation = Invitation.builder()
                .id("inv123")
                .title("Sample Invitation")
                .description("Test invitation")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(10))
                .number(0) // 改为0，触发异常
                .user("user001")
                .deadline(LocalDate.now().plusDays(5))
                .percent("80%")
                .registered(50)
                .attachment("file.pdf")
                .creator("creator001")
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("报名人数必须大于0");
    }

    @Test
    void addInvitation_WithNullStartDate_ShouldThrow() {
        Invitation invitation = Invitation.builder()
                .id("inv123")
                .title("Valid Title")
                .description("desc")
                .startDate(null)  // 开始日期为 null
                .endDate(LocalDate.now().plusDays(10))
                .deadline(LocalDate.now().plusDays(5))
                .number(10)
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("开始日期不能为空");
    }
    @Test
    void addInvitation_WithNullEndDate_ShouldThrow() {
        Invitation invitation = Invitation.builder()
                .id("inv123")
                .title("Valid Title")
                .description("desc")
                .startDate(LocalDate.now().plusDays(5))
                .endDate(null)  // 结束日期为 null
                .deadline(LocalDate.now().plusDays(3))
                .number(10)
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("结束日期不能为空");
    }
    @Test
    void addInvitation_WithNullDeadline_ShouldThrow() {
        Invitation invitation = Invitation.builder()
                .id("inv123")
                .title("Valid Title")
                .description("desc")
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(10))
                .deadline(null)  // 截止日期为 null
                .number(10)
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("报名截至日期不能为空");
    }
    @Test
    void addInvitation_StartDateBeforeToday_ShouldThrow() {
        Invitation invitation = Invitation.builder()
                .id("inv123")
                .title("Valid Title")
                .description("desc")
                .startDate(LocalDate.now().minusDays(1))  // 早于当前日期
                .endDate(LocalDate.now().plusDays(5))
                .deadline(LocalDate.now().minusDays(2))
                .number(10)
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("发布失败，开始日期不能早于当前日期");
    }
    @Test
    void addInvitation_StartDateAfterEndDate_ShouldThrow() {
        Invitation invitation = Invitation.builder()
                .id("inv123")
                .title("Valid Title")
                .description("desc")
                .startDate(LocalDate.now().plusDays(10))  // 晚于 endDate
                .endDate(LocalDate.now().plusDays(5))
                .deadline(LocalDate.now().plusDays(2))
                .number(10)
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("发布失败，开始日期不能晚于结束日期");
    }
    @Test
    void addInvitation_WithValidExpense_ShouldSucceed() {
        Invitation invitation = Invitation.builder()
                .title("费用合法测试")
                .description("测试")
                .startDate(LocalDate.now().plusDays(3))
                .endDate(LocalDate.now().plusDays(6))
                .deadline(LocalDate.now().plusDays(1))
                .number(10)
                .expense(3000)
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "validUser"), InvitationException.class);

        // ✅ 认为“发布成功”也是正确结果
        assertThat(ex).isNotNull();
        assertThat(ex.getMessage()).isEqualTo("发布成功");
    }

    @Test
    void addInvitation_WithExpenseTooLow_ShouldThrow() {
        Invitation invitation = Invitation.builder()
                .title("费用过低")
                .description("desc")
                .startDate(LocalDate.now().plusDays(3))
                .endDate(LocalDate.now().plusDays(6))
                .deadline(LocalDate.now().plusDays(1))
                .number(10)
                .expense(999) // ❌ 费用过低
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("费用必须在1000到5000元之间");
    }
    @Test
    void addInvitation_WithExpenseTooHigh_ShouldThrow() {
        Invitation invitation = Invitation.builder()
                .title("费用过高")
                .description("desc")
                .startDate(LocalDate.now().plusDays(3))
                .endDate(LocalDate.now().plusDays(6))
                .deadline(LocalDate.now().plusDays(1))
                .number(10)
                .expense(6000) // ❌ 超出范围
                .build();

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.add(invitation, "testUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("费用必须在1000到5000元之间");
    }

}
