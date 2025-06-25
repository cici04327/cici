package travel.tests.api.InvitationByParticipantName;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import travel.data.DataJdbcInvitationRepository;
import travel.data.DataJdbcParticipantRepository;
import travel.domain.Invitation;
import travel.domain.Participant;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class DisplayInvitationByParticipantNameTest {

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private DataJdbcInvitationRepository invitationRepository;

    @Autowired
    private DataJdbcParticipantRepository participantRepository;

    @Test
    void displayInvitationByParticipantName_ShouldReturnInvitationsForUser() {
        // Arrange
        String username = "userA-" + UUID.randomUUID();

        String invitationId1 = "inv1-" + UUID.randomUUID();
        String invitationId2 = "inv2-" + UUID.randomUUID();

        LocalDate today = LocalDate.now();

        insertInvitation(invitationId1, "测试邀请1", "描述1", today.plusDays(1), today.plusDays(5), 10, "creatorUser1", today);
        insertInvitation(invitationId2, "测试邀请2", "描述2", today.plusDays(2), today.plusDays(6), 15, "creatorUser2", today);

        insertParticipant(invitationId1, username, today);
        insertParticipant(invitationId2, username, today);

        // Act
        List<Invitation> invitations = invitationService.displayInvitationByParticipantName(username);

        // Assert
        assertThat(invitations)
                .hasSize(2)
                .extracting(Invitation::getId)
                .containsExactlyInAnyOrder(invitationId1, invitationId2);
    }

    private void insertInvitation(String id, String title, String description,
                                  LocalDate start, LocalDate end, int number,
                                  String user, LocalDate deadline) {
        invitationRepository.insertInvitation(
                id,
                title,
                description,
                start,
                end,
                number,
                user,
                deadline,
                null,
                0
        );
    }

    private void insertParticipant(String invitationId, String username, LocalDate enrollDate) {
        participantRepository.save(
                Participant.builder()
                        // 不设置 ID，如果表已改为 AUTO_INCREMENT
                        .invitationId(invitationId)
                        .name(username)
                        .enrollDate(enrollDate.toString())
                        .build()
        );
    }
    @Test
    void displayInvitationByParticipantName_ShouldReturnEmpty_WhenNoParticipation() {
        String username = "nonParticipant-" + UUID.randomUUID();
        List<Invitation> result = invitationService.displayInvitationByParticipantName(username);
        assertThat(result).isEmpty();
    }
    @Test
    void displayInvitationByParticipantName_ShouldHandleNullUsername() {
        List<Invitation> result = invitationService.displayInvitationByParticipantName(null);
        assertThat(result).isEmpty(); // 或抛异常，依实现决定
    }
    @Test
    void displayInvitationByParticipantName_ShouldReturnSingleInvitation() {
        String username = "userB-" + UUID.randomUUID();
        String invitationId = "inv-single-" + UUID.randomUUID();

        insertInvitation(invitationId, "单邀请", "desc", LocalDate.now(), LocalDate.now().plusDays(2), 5, "creator", LocalDate.now());
        insertParticipant(invitationId, username, LocalDate.now());

        List<Invitation> result = invitationService.displayInvitationByParticipantName(username);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(invitationId);
    }

}
