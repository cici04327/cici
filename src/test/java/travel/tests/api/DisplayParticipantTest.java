package travel.tests.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import travel.data.DataJdbcParticipantRepository;
import travel.data.DataJdbcInvitationRepository;
import travel.domain.Participant;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class DisplayParticipantTest {

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private DataJdbcInvitationRepository invitationRepository;

    @Autowired
    private DataJdbcParticipantRepository participantRepository;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Test
    void displayParticipant_ShouldReturnParticipantsForInvitation() {
        // 准备邀请函数据
        String invitationId = "test-invitation-id";
        invitationRepository.insertInvitation(
                invitationId,
                "测试邀请",
                "描述",
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                10,
                "creatorUser",
                LocalDate.now().plusDays(1),
                null,
                0
        );

        // 准备报名者数据，使用Builder方式创建Participant
        Participant p1 = Participant.builder()
                .invitationId(invitationId)
                .name("userA")
                .enrollDate(LocalDate.now().format(formatter))
                .build();

        Participant p2 = Participant.builder()
                .invitationId(invitationId)
                .name("userB")
                .enrollDate(LocalDate.now().format(formatter))
                .build();

        participantRepository.save(p1);
        participantRepository.save(p2);

        // 调用被测方法
        List<Participant> participants = invitationService.displayParticipant(invitationId);

        // 断言
        assertThat(participants).hasSize(2);
        assertThat(participants).extracting("name").containsExactlyInAnyOrder("userA", "userB");
    }
    @Test
    void displayParticipant_ShouldReturnEmpty_WhenNoParticipants() {
        // 插入一个有效邀请，但不插入参与者
        String invitationId = "inv-no-participants";
        invitationRepository.insertInvitation(
                invitationId,
                "无参与者邀请",
                "描述",
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                10,
                "creatorUser",
                LocalDate.now().plusDays(1),
                null,
                0
        );

        List<Participant> participants = invitationService.displayParticipant(invitationId);
        assertThat(participants).isEmpty();
    }

    @Test
    void displayParticipant_ShouldReturnEmpty_WhenInvitationNotExist() {
        // 使用不存在的邀请ID查询
        List<Participant> participants = invitationService.displayParticipant("non-existing-id");
        assertThat(participants).isEmpty();
    }

    @Test
    void displayParticipant_ShouldHandleNullInvitationId() {
        // null作为邀请ID时，期望空列表或根据实际实现抛异常
        List<Participant> participants = invitationService.displayParticipant(null);
        assertThat(participants).isEmpty();
        // 如果你的实现抛异常，可以改为：
        // assertThrows(InvitationException.class, () -> invitationService.displayParticipant(null));
    }

    @Test
    void displayParticipant_ShouldHandleEmptyOrBlankInvitationId() {
        // 空字符串查询
        List<Participant> participantsEmpty = invitationService.displayParticipant("");
        assertThat(participantsEmpty).isEmpty();

        // 仅空白字符串查询
        List<Participant> participantsBlank = invitationService.displayParticipant("   ");
        assertThat(participantsBlank).isEmpty();
    }

}
