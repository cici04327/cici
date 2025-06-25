
package travel.tests.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import travel.data.DataJdbcInvitationRepository;
import travel.domain.Invitation;
import travel.data.DataJdbcInvitationListRepository;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class DisplayMyInvitation {

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private DataJdbcInvitationListRepository invitationListRepository;
    @Autowired
    private DataJdbcInvitationRepository invitationRepository;

    @Test
    void displayMyInvitation_ShouldReturnUserInvitations() {
        String username = "user1";

        // 先插入两条属于user1的邀请
        invitationRepository.insertInvitation(
                "id1", "标题1", "描述1",
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(5),
                10, username,
                LocalDate.now().plusDays(1), null, 0
        );
        invitationRepository.insertInvitation(
                "id2", "标题2", "描述2",
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(6),
                15, username,
                LocalDate.now().plusDays(2), null, 0
        );

        // 也插入一条其他用户的邀请，确保不会被查到
        invitationRepository.insertInvitation(
                "id3", "标题3", "描述3",
                LocalDate.now().plusDays(3),
                LocalDate.now().plusDays(7),
                20, "otherUser",
                LocalDate.now().plusDays(3), null, 0
        );

        List<Invitation> invitations = invitationService.displayMyInvitation(username);

        // 断言只返回属于user1的两条邀请
        assertThat(invitations).hasSize(2);
        assertThat(invitations).allMatch(inv -> inv.getUser().equals(username));
    }
    @Test
    void displayMyInvitation_ShouldReturnEmpty_WhenNoInvitations() {
        List<Invitation> result = invitationService.displayMyInvitation("userX");
        assertThat(result).isEmpty();
    }
    @Test
    void displayMyInvitation_ShouldHandleNullUsername() {
        List<Invitation> result = invitationService.displayMyInvitation(null);
        assertThat(result).isEmpty(); // 或 assertThrows
    }
    @Test
    void displayMyInvitation_ShouldHandleEmptyUsername() {
        List<Invitation> result = invitationService.displayMyInvitation("");
        assertThat(result).isEmpty(); // 或 assertThrows
    }

}