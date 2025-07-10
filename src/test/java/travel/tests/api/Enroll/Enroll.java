package travel.tests.api.Enroll;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import travel.domain.Invitation;
import travel.domain.Participant;
import travel.data.DataJdbcInvitationRepository;
import travel.data.DataJdbcParticipantRepository;
import travel.service.InvitationException;
import travel.service.InvitationService;
import java.util.UUID;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

@SpringBootTest

@ActiveProfiles("physical")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
public class Enroll {

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private  DataJdbcInvitationRepository invitationRepository;

    @Autowired
    private DataJdbcParticipantRepository participantRepository;

    private final String invitationId = "inv100";
    private final String creator = "creatorUser";
    private final String participantName = "userA";

    @BeforeEach
    void setup() {
        Invitation invitation1 = Invitation.builder()
                .id("inv100")
                .title("Test Invitation A")
                .description("Description A")
                .startDate(LocalDate.now().plusDays(3))
                .endDate(LocalDate.now().plusDays(10))
                .deadline(LocalDate.now().plusDays(1))
                .number(5)
                .registered(2)
                .user("creatorUser")
                .build();

        Invitation invitation2 = Invitation.builder()
                .id("inv101")
                .title("Test Invitation B")
                .description("Description B")
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(12))
                .deadline(LocalDate.now().plusDays(2))
                .number(10)
                .registered(10)
                .user("creatorB")
                .build();

        invitationRepository.insertInvitation(
                invitation1.getId(), invitation1.getTitle(), invitation1.getDescription(),
                invitation1.getStartDate(), invitation1.getEndDate(), invitation1.getNumber(),
                invitation1.getUser(), invitation1.getDeadline(), null, invitation1.getRegistered()
        );

        invitationRepository.insertInvitation(
                invitation2.getId(), invitation2.getTitle(), invitation2.getDescription(),
                invitation2.getStartDate(), invitation2.getEndDate(), invitation2.getNumber(),
                invitation2.getUser(), invitation2.getDeadline(), null, invitation2.getRegistered()
        );
    }
    @Test
    @DisplayName("报名成功")
    void enrollInvitation_Success() {
        // 确保 invitationId 对应的邀请函有剩余名额
        String validInvitationId = "inv100"; // 这个邀请函在 setup 中初始化，且有剩余名额
        String newParticipantName = "newUser_" + UUID.randomUUID(); // 生成一个新的用户名
        // 尝试报名
        invitationService.enroll(validInvitationId, newParticipantName);
        // 验证报名是否成功
        List<Participant> participants = participantRepository.findParticipantByInvitationId(validInvitationId);
        assertThat(participants).extracting(Participant::getName).contains(newParticipantName);
    }
    @Test
    @DisplayName("报名应失败（报名人数已满）")
    void enrollInvitation_ShouldFailDueToFull() {
        // 使用初始化中已满的 invitation
        String invitationId = "inv101";
        String participantName = "user_" + UUID.randomUUID();

        // 尝试报名已满的 invitation，应抛出异常
        InvitationException ex = catchThrowableOfType(() ->
                invitationService.enroll(invitationId, participantName), InvitationException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getMessage()).contains("报名失败，报名人数已满");
    }




    @Test
    @DisplayName("报名失败：用户名为空")
    void enrollInvitation_EmptyUsername_ShouldThrow() {
        InvitationException ex = catchThrowableOfType(() ->
                invitationService.enroll(invitationId, " "), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("用户名不能为空");
    }

    @Test
    @DisplayName("报名失败：邀请ID为空")
    void enrollInvitation_EmptyId_ShouldThrow() {
        InvitationException ex = catchThrowableOfType(() ->
                invitationService.enroll(" ", participantName), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("邀请ID不能为空");
    }

    @Test
    @DisplayName("报名失败：邀请函不存在")
    void enrollInvitation_NotFound_ShouldThrow() {
        InvitationException ex = catchThrowableOfType(() ->
                invitationService.enroll("nonexistent-id", participantName), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(404);
        assertThat(ex.getMessage()).isEqualTo("报名失败，邀请函不存在");
    }

    @Test
    @DisplayName("报名失败：重复报名")
    void enrollInvitation_Duplicate_ShouldThrow() {
        // 先报名一次
        invitationService.enroll(invitationId, participantName);
        // 再次报名触发重复
        InvitationException ex = catchThrowableOfType(() ->
                invitationService.enroll(invitationId, participantName), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).contains("报名失败，" + participantName + "已存在");
    }

    @Test
    @DisplayName("报名失败：报名人数已满")
    void enrollInvitation_Full_ShouldThrow() {
        // 设置 registered = number
        invitationRepository.updateInvitationById(invitationId, "100%", 5);

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.enroll(invitationId, "newUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("报名失败，报名人数已满");
    }

    @Test
    @DisplayName("报名失败：报名已截止")
    void enrollInvitation_DeadlinePassed_ShouldThrow() {
        // 将 deadline 设置为昨天
        invitationRepository.insertInvitation(
                "invLate",
                "Late Invitation",
                "desc",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(5),
                10,
                "userX",
                LocalDate.now().minusDays(1),
                null,
                0
        );

        InvitationException ex = catchThrowableOfType(() ->
                invitationService.enroll("invLate", "lateUser"), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("报名失败，报名已截止");
    }

    @Test
    @DisplayName("报名失败：用户报名自己的邀请函")
    void enrollInvitation_SelfEnroll_ShouldThrow() {
        InvitationException ex = catchThrowableOfType(() ->
                invitationService.enroll(invitationId, creator), InvitationException.class);

        assertThat(ex.getCode()).isEqualTo(400);
        assertThat(ex.getMessage()).isEqualTo("报名失败，不能报名自己创建的邀请");
    }

    @Test
    @DisplayName("报名成功：截止日当天仍可报名")
    void enrollInvitation_OnDeadline_ShouldSucceed() {
        // 构造截止日期为今天的邀请函
        String todayInvitationId = "invToday";
        String todayParticipant = "normalUser";
        Invitation todayInvitation = Invitation.builder()
                .id(todayInvitationId)
                .title("Today Deadline Invitation")
                .description("Test for deadline today")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(5))
                .deadline(LocalDate.now()) // 截止日期设为今天
                .number(5)
                .registered(1)
                .user("creatorX")
                .build();

        invitationRepository.insertInvitation(
                todayInvitation.getId(), todayInvitation.getTitle(), todayInvitation.getDescription(),
                todayInvitation.getStartDate(), todayInvitation.getEndDate(), todayInvitation.getNumber(),
                todayInvitation.getUser(), todayInvitation.getDeadline(), null, todayInvitation.getRegistered()
        );

        // 执行报名操作
        invitationService.enroll(todayInvitationId, todayParticipant);

        // 验证报名成功
        List<Participant> participants = participantRepository.findParticipantByInvitationId(todayInvitationId);
        assertThat(participants).extracting(Participant::getName).contains(todayParticipant);
    }

}
