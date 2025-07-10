package travel.tests.invitations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import travel.data.DataJdbcInvitationDetailRepository;
import travel.domain.InvitationDetail;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class InvitationServiceParameterizedTest {

    private DataJdbcInvitationDetailRepository invitationDetailRepository;
    private InvitationService invitationService;

    @BeforeEach
    void setUp() {
        invitationDetailRepository = mock(DataJdbcInvitationDetailRepository.class);
        invitationService = new InvitationService(null, null, null, invitationDetailRepository, null);
    }

    @ParameterizedTest
    @MethodSource("invitationDetailsProvider")
    @DisplayName("根据ID获取邀请函详情 - 参数化测试")
    void testDisplayInvitationDetailById(InvitationDetail detail) {
        when(invitationDetailRepository.findInvitationDetailById(detail.getId()))
                .thenReturn(List.of(detail));

        List<InvitationDetail> result = invitationService.display(detail.getId());

        assertThat(result).isNotEmpty();
        InvitationDetail resDetail = result.get(0);
        assertThat(resDetail.getId()).isEqualTo(detail.getId());
        assertThat(resDetail.getTitle()).isEqualTo(detail.getTitle());
        assertThat(resDetail.getDescription()).isEqualTo(detail.getDescription());
        assertThat(resDetail.getStartDate()).isEqualTo(detail.getStartDate());
        assertThat(resDetail.getEndDate()).isEqualTo(detail.getEndDate());
        assertThat(resDetail.getNumber()).isEqualTo(detail.getNumber());
        assertThat(resDetail.getRegistered()).isEqualTo(detail.getRegistered());
        assertThat(resDetail.getDeadline()).isEqualTo(detail.getDeadline());

        verify(invitationDetailRepository, times(1)).findInvitationDetailById(detail.getId());
        reset(invitationDetailRepository); // 重置mock，防止影响下一个参数化测试
    }

    static Stream<InvitationDetail> invitationDetailsProvider() {
        return Stream.of(
                InvitationDetail.builder()
                        .id("inv123")
                        .title("测试活动1")
                        .description("描述1")
                        .startDate(LocalDate.of(2025, 7, 10))
                        .endDate(LocalDate.of(2025, 7, 12))
                        .number(20)
                        .registered(5)
                        .deadline(LocalDate.of(2025, 7, 8))
                        .build(),
                InvitationDetail.builder()
                        .id("inv124")
                        .title("测试活动2")
                        .description("描述2")
                        .startDate(LocalDate.of(2025, 8, 1))
                        .endDate(LocalDate.of(2025, 8, 3))
                        .number(15)
                        .registered(10)
                        .deadline(LocalDate.of(2025, 7, 30))
                        .build()
        );
    }
}
