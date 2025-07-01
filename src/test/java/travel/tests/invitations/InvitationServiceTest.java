package travel.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import travel.data.*;
import travel.domain.Invitation;
import travel.domain.InvitationList;
import travel.service.InvitationException;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.List;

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

    @Test
    @DisplayName("发布邀请函成功")
    void testAddInvitationSuccess() {
        Invitation inv = Invitation.builder()
                .title("测试活动")
                .description("活动简介")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(2))
                .number(10)
                .deadline(LocalDate.now())
                .build();

        // mock 插入方法不做实际操作
        doNothing().when(invitationRepository).insertInvitation(
                anyString(), anyString(), anyString(),
                any(LocalDate.class), any(LocalDate.class), anyInt(),
                anyString(), any(LocalDate.class), anyString(), anyInt()
        );

        InvitationException ex = catchThrowableOfType(() -> invitationService.add(inv, "zhangsan"), InvitationException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getCode()).isEqualTo(200);
        assertThat(ex.getMessage()).contains("发布成功");

        // 验证 insertInvitation 调用过
        verify(invitationRepository, times(1)).insertInvitation(
                anyString(), eq("测试活动"), eq("活动简介"),
                any(LocalDate.class), any(LocalDate.class), eq(10),
                eq("zhangsan"), any(LocalDate.class), isNull(), eq(0)
        );
    }

    @Test
    @DisplayName("查看邀请函详情")
    void testGetByIdSuccess() {
        Invitation inv = Invitation.builder()
                .id("id123")
                .title("活动标题")
                .description("描述")
                .startDate(LocalDate.of(2025, 6, 30))
                .endDate(LocalDate.of(2025, 7, 2))
                .creator("创建人")
                .number(20)
                .registered(5)
                .deadline(LocalDate.of(2025, 6, 29))
                .build();

        when(invitationRepository.findInvitationById("id123")).thenReturn(inv);

        Invitation result = invitationService.getById("id123");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("id123");
        assertThat(result.getTitle()).isEqualTo("活动标题");
        assertThat(result.getDescription()).isEqualTo("描述");
        assertThat(result.getStartDate()).isEqualTo(LocalDate.of(2025, 6, 30));
        assertThat(result.getCreator()).isEqualTo("创建人");
        assertThat(result.getNumber()).isEqualTo(20);
        assertThat(result.getDeadline()).isEqualTo(LocalDate.of(2025, 6, 29));
    }
    @Test
    @DisplayName("未登录用户可查看未过期或未报满的邀请函列表")
    void testDisplayNoExpiredInvitationList() {
        // 模拟数据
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

        List<InvitationList> mockList = List.of(inv1, inv2);

        // 模拟 repository 返回值
        when(invitationListRepository.findNoExpiredInvitationList()).thenReturn(mockList);

        // 调用 service 方法
        List<InvitationList> result = invitationService.displayNoExpiredInvitationList();

        // 断言
        assertThat(result).hasSize(2);
        assertThat(result).extracting("id").containsExactly("inv1", "inv2");
        assertThat(result).extracting("title").containsExactly("未过期活动1", "未报满活动2");
        assertThat(result).extracting("createDate").containsExactly(
                LocalDate.of(2025, 6, 28),
                LocalDate.of(2025, 6, 29)
        );
        assertThat(result).extracting("percent").containsExactly("50.00%", "90.00%");

        // 验证 repository 被调用一次
        verify(invitationListRepository, times(1)).findNoExpiredInvitationList();
    }

}