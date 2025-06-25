package travel.tests.api;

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
public class DisplayNoExpiredInvitationListTest {

    @Autowired
    private InvitationService invitationService;

    @Test
    void displayNoExpiredInvitationList_ShouldReturnOnlyNotExpired() {
        LocalDate today = LocalDate.now();

        List<InvitationList> results = invitationService.displayNoExpiredInvitationList();

        assertThat(results).isNotNull();


        assertThat(results)
                .allMatch(invitation -> invitation.getCreateDate() != null &&
                                !invitation.getCreateDate().isBefore(today),
                        "所有邀请都未过期，即 createDate >= today");

        // 如果想额外打印返回结果供调试，可以加：
        results.forEach(i -> System.out.println(i.getTitle() + " - " + i.getCreateDate()));
    }

}



