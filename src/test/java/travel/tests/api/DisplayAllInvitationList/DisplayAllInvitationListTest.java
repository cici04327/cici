package travel.tests.api.DisplayAllInvitationList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import travel.data.DataJdbcInvitationListRepository;
import travel.domain.InvitationList;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("physical")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
public class DisplayAllInvitationListTest {

    @Autowired
    private InvitationService invitationService;

    @Autowired
    private DataJdbcInvitationListRepository invitationListRepository;

    @BeforeEach
    void setup() {
        InvitationList inv1 = InvitationList.builder()
                .title("邀请函一")
                .createDate(LocalDate.now())
                .user("userA")
                .percent("50%")
                .build();

        InvitationList inv2 = InvitationList.builder()
                .title("邀请函二")
                .createDate(LocalDate.now())
                .user("userB")
                .percent("30%")
                .build();

        invitationListRepository.save(inv1);
        invitationListRepository.save(inv2);
    }

    @Test
    @DisplayName("查询所有邀请函成功")
    void displayAllInvitationList_ShouldReturnAll() {
        List<InvitationList> result = invitationService.displayAllInvitationList();

        assertThat(result).isNotNull();
        assertThat(result).extracting(InvitationList::getTitle)
                .contains("邀请函一", "邀请函二");

        assertThat(result).extracting(InvitationList::getUser)
                .contains("userA", "userB");
    }
}
