package travel.tests.invitations;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import travel.data.*;
import travel.domain.Invitation;
import travel.service.InvitationException;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("发布邀请功能测试")
class PublishTests {

    private DataJdbcInvitationRepository invitationRepository;
    private DataJdbcInvitationListRepository invitationListRepository;
    private DataJdbcInvitationDetailRepository invitationDetailRepository;
    private DataJdbcParticipantRepository participantRepository;
    private AttachmentRepository attachmentRepository;

    private InvitationService invitationService;

    @BeforeEach
    void setup() {
        invitationRepository = mock(DataJdbcInvitationRepository.class);
        invitationListRepository = mock(DataJdbcInvitationListRepository.class);
        invitationDetailRepository = mock(DataJdbcInvitationDetailRepository.class);
        participantRepository = mock(DataJdbcParticipantRepository.class);
        attachmentRepository = mock(AttachmentRepository.class);

        invitationService = new InvitationService(
                invitationRepository,
                participantRepository,
                invitationListRepository,
                invitationDetailRepository,
                attachmentRepository
        );
    }

    @Test
    @DisplayName("成功发布邀请时抛出200异常")
    void testAddSuccess() {
        Invitation invitation = Invitation.builder()
                .title("爬山活动")
                .description("一起去爬山")
                .startDate(LocalDate.now().plusDays(2))
                .endDate(LocalDate.now().plusDays(4))
                .deadline(LocalDate.now().plusDays(1))
                .number(10)
                .build();

        String username = "zhangsan";

        // 模拟insert操作不报错
        doNothing().when(invitationRepository).insertInvitation(anyString(), anyString(), anyString(), any(), any(), anyInt(), anyString(), any(), any(), anyInt());
        doNothing().when(invitationListRepository).insertInvitationList(anyString(), anyString(), any(), anyString(), any());
        doNothing().when(invitationDetailRepository).insertInvitationDetail(anyString(), anyString(), anyString(), any(), any(), anyInt(), anyInt(), any());

        InvitationException ex = assertThrows(InvitationException.class, () -> invitationService.add(invitation, username));
        assertEquals(200, ex.getCode());
        assertEquals("发布成功", ex.getMessage());

        // 验证id被设置且insert调用了
        assertNotNull(invitation.getId());
        verify(invitationRepository, times(1)).insertInvitation(eq(invitation.getId()), eq(invitation.getTitle()), eq(invitation.getDescription()), eq(invitation.getStartDate()), eq(invitation.getEndDate()), eq(invitation.getNumber()), eq(username), eq(invitation.getDeadline()), isNull(), eq(0));
        verify(invitationListRepository, times(1)).insertInvitationList(eq(invitation.getId()), eq(invitation.getTitle()), any(), eq(username), isNull());
        verify(invitationDetailRepository, times(1)).insertInvitationDetail(eq(invitation.getId()), eq(invitation.getTitle()), eq(invitation.getDescription()), eq(invitation.getStartDate()), eq(invitation.getEndDate()), eq(invitation.getNumber()), eq(0), eq(invitation.getDeadline()));
    }

    @ParameterizedTest(name = "发布失败测试 - {0}")
    @MethodSource("provideInvalidInvitations")
    void testAddFailures(String testName, Invitation invitation, String username, int expectedCode, String expectedMsg) {
        InvitationException ex = assertThrows(InvitationException.class, () -> invitationService.add(invitation, username));
        assertEquals(expectedCode, ex.getCode());
        assertEquals(expectedMsg, ex.getMessage());
    }

    static Stream<Arguments> provideInvalidInvitations() {
        LocalDate now = LocalDate.now();

        return Stream.of(
                Arguments.of("邀请为空", null, "zhangsan", 400, "邀请不能为空"),
                Arguments.of("用户名为空", Invitation.builder().build(), null, 400, "用户名不能为空"),
                Arguments.of("标题为空", Invitation.builder().title("   ").build(), "zhangsan", 400, "标题不能为空或仅为空格"),
                Arguments.of("标题超长", Invitation.builder().title("a".repeat(101)).build(), "zhangsan", 400, "标题不能超过100字符"),
                Arguments.of("报名人数<=0", Invitation.builder().title("标题").number(0).build(), "zhangsan", 400, "报名人数必须大于0"),
                Arguments.of("开始日期为空", Invitation.builder().title("标题").number(1).startDate(null).build(), "zhangsan", 400, "开始日期不能为空"),
                Arguments.of("结束日期为空", Invitation.builder().title("标题").number(1).startDate(now.plusDays(1)).endDate(null).build(), "zhangsan", 400, "结束日期不能为空"),
                Arguments.of("截止日期为空", Invitation.builder().title("标题").number(1).startDate(now.plusDays(1)).endDate(now.plusDays(2)).deadline(null).build(), "zhangsan", 400, "报名截至日期不能为空"),
                Arguments.of("开始日期早于今天", Invitation.builder().title("标题").number(1).startDate(now.minusDays(1)).endDate(now.plusDays(2)).deadline(now).build(), "zhangsan", 400, "发布失败，开始日期不能早于当前日期"),
                Arguments.of("开始日期晚于结束日期", Invitation.builder().title("标题").number(1).startDate(now.plusDays(3)).endDate(now.plusDays(2)).deadline(now).build(), "zhangsan", 400, "发布失败，开始日期不能晚于结束日期"),
                Arguments.of("截止日期晚于开始日期", Invitation.builder().title("标题").number(1).startDate(now.plusDays(2)).endDate(now.plusDays(3)).deadline(now.plusDays(3).plusDays(1)).build(), "zhangsan", 400, "发布失败，报名截止日期不能晚于开始日期"),
                Arguments.of("截止日期超过10天", Invitation.builder().title("标题").number(1).startDate(now.plusDays(2)).endDate(now.plusDays(3)).deadline(now.plusDays(11)).build(), "zhangsan", 400, "截止日期不能超过当前日期10天")
        );
    }
}
