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
        Invitation invitation = Invitation.builder()
                .id(invitationId)
                .title("Test Invitation")
                .description("Test Description")
                .startDate(LocalDate.now().plusDays(3))
                .endDate(LocalDate.now().plusDays(10))
                .deadline(LocalDate.now().plusDays(1))
                .number(5)
                .registered(2)
                .user(creator)
                .build();
        invitationRepository.insertInvitation(
                invitation.getId(),
                invitation.getTitle(),
                invitation.getDescription(),
                invitation.getStartDate(),
                invitation.getEndDate(),
                invitation.getNumber(),
                invitation.getUser(),
                invitation.getDeadline(),
                null,
                invitation.getRegistered()
        );
    }

    @Test
    @DisplayName("报名成功")
    @Transactional
    void enrollInvitation_ShouldSucceed() {
        // 准备干净的数据
        String participantName = "user_" + UUID.randomUUID();
        Invitation invitation = invitationRepository.save(Invitation.builder()
                .title("测试活动")
                .user("hostUser")
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(6))
                .deadline(LocalDate.now().plusDays(3))
                .number(5)
                .registered(0)
                .build());
        String invitationId = invitation.getId();

        //  不再捕获异常，直接调用
        invitationService.enroll(invitationId, participantName);

        // 验证数据是否写入
        List<Participant> participants = participantRepository.findParticipantByInvitationId(invitationId);
        assertThat(participants).anyMatch(p -> p.getName().equals(participantName));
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
}
