package travel.tests.invitations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import travel.data.*;
import travel.domain.Invitation;
import travel.domain.InvitationList;
import travel.service.InvitationException;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.StatusResultMatchersExtensionsKt.isEqualTo;

public class InvitationServiceTest {

    private DataJdbcInvitationRepository invitationRepository;
    private DataJdbcParticipantRepository participantRepository;
    private DataJdbcInvitationListRepository invitationListRepository;
    private DataJdbcInvitationDetailRepository invitationDetailRepository;
    private AttachmentRepository attachmentRepository;

    private InvitationService invitationService;

    @BeforeEach
    void setup() {
        invitationRepository = mock(DataJdbcInvitationRepository.class);
        participantRepository = mock(DataJdbcParticipantRepository.class);
        invitationListRepository = mock(DataJdbcInvitationListRepository.class);
        invitationDetailRepository = mock(DataJdbcInvitationDetailRepository.class);
        attachmentRepository = mock(AttachmentRepository.class);

        invitationService = new InvitationService(
                invitationRepository,
                participantRepository,
                invitationListRepository,
                invitationDetailRepository,
                attachmentRepository
        );
    }



    @ParameterizedTest
    @DisplayName("查看所有邀请函列表 - 参数化测试")
    @MethodSource("provideAllInvitationLists")
    void testDisplayAllInvitationList(List<InvitationList> invitationLists) {
        // 模拟 repository 返回所有邀请函列表
        when(invitationListRepository.findAll()).thenReturn(invitationLists);

        // 调用 service 层方法
        List<InvitationList> result = invitationService.displayAllInvitationList();

        // 断言返回列表大小和内容一致
        assertThat(result).hasSize(invitationLists.size());
        assertThat(result).extracting("id").containsExactlyElementsOf(invitationLists.stream().map(InvitationList::getId).toList());
        assertThat(result).extracting("title").containsExactlyElementsOf(invitationLists.stream().map(InvitationList::getTitle).toList());
        assertThat(result).extracting("createDate").containsExactlyElementsOf(invitationLists.stream().map(InvitationList::getCreateDate).toList());
        assertThat(result).extracting("percent").containsExactlyElementsOf(invitationLists.stream().map(InvitationList::getPercent).toList());

        // 验证 repository 的 findAll 方法调用了一次
        verify(invitationListRepository, times(1)).findAll();
    }
    static Stream<List<InvitationList>> provideAllInvitationLists() {
        InvitationList inv1 = InvitationList.builder()
                .id("inv1")
                .title("活动A")
                .createDate(LocalDate.of(2025, 6, 20))
                .percent("30.00%")
                .build();

        InvitationList inv2 = InvitationList.builder()
                .id("inv2")
                .title("活动B")
                .createDate(LocalDate.of(2025, 6, 25))
                .percent("55.00%")
                .build();

        InvitationList inv3 = InvitationList.builder()
                .id("inv3")
                .title("活动C")
                .createDate(LocalDate.of(2025, 7, 1))
                .percent("80.00%")
                .build();

        return Stream.of(
                List.of(inv1),
                List.of(inv1, inv2),
                List.of(inv1, inv2, inv3)
        );
    }

    @ParameterizedTest
    @DisplayName("未登录用户可查看未过期或未报满的邀请函列表 - 参数化测试")
    @MethodSource("provideInvitations")
    void testDisplayNoExpiredInvitationList(InvitationList inv1, InvitationList inv2) {
        // 模拟 repository 返回值
        when(invitationListRepository.findNoExpiredInvitationList()).thenReturn(List.of(inv1, inv2));

        // 调用 service 方法
        List<InvitationList> result = invitationService.displayNoExpiredInvitationList();

        // 断言
        assertThat(result).hasSize(2);
        assertThat(result).extracting("id").containsExactly(inv1.getId(), inv2.getId());
        assertThat(result).extracting("title").containsExactly(inv1.getTitle(), inv2.getTitle());
        assertThat(result).extracting("createDate").containsExactly(inv1.getCreateDate(), inv2.getCreateDate());
        assertThat(result).extracting("percent").containsExactly(inv1.getPercent(), inv2.getPercent());

        // 验证 repository 被调用一次
        verify(invitationListRepository, times(1)).findNoExpiredInvitationList();
    }

    // 提供参数化数据的方法
    static Stream<Arguments> provideInvitations() {
        InvitationList inv1 = InvitationList.builder()
                .id("inv1")
                .title("未过期活动1")
                .createDate(LocalDate.of(2025, 6, 28))
                .percent("50.00%")
                .build();

        InvitationList inv2 = InvitationList.builder()
                .id("inv2")
                .title("未报满活动2")
                .createDate(LocalDate.of(2025, 6, 29))
                .percent("90.00%")
                .build();

        InvitationList inv3 = InvitationList.builder()
                .id("inv3")
                .title("未过期活动3")
                .createDate(LocalDate.of(2025, 7, 1))
                .percent("60.00%")
                .build();

        InvitationList inv4 = InvitationList.builder()
                .id("inv4")
                .title("未报满活动4")
                .createDate(LocalDate.of(2025, 7, 2))
                .percent("80.00%")
                .build();

        return Stream.of(
                Arguments.of(inv1, inv2), // 提供第一个测试用例
                Arguments.of(inv3, inv4)  // 提供第二个测试用例
        );
    }
}