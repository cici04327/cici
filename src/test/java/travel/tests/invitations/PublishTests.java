package travel.tests.invitations;

import travel.data.*;
import travel.tests.registrations.TestUtils;
import travel.domain.Invitation;
import travel.service.InvitationService;
import travel.service.InvitationException;
import lombok.ToString;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("测试发布邀请功能")
class PublishTests {

    private DataJdbcInvitationRepository invitationRepository;
    private DataJdbcParticipantRepository participantRepository;
    private DataJdbcInvitationListRepository invitationListRepository;
    private DataJdbcInvitationDetailRepository invitationDetailRepository;
    private AttachmentRepository attachmentRepository;
    private InvitationService invitationService;
    static final int NULL_OFFSET = -100;

    @BeforeEach
    void init() {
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
    @DisplayName("发布有效邀请（仅基本字段）")
    void testPublishValidInvitation() {
        Invitation invitation = Invitation.builder()
                .id("inv123")
                .title("登山活动")
                .description("一起去爬山")
                .startDate(LocalDate.of(2025, 7, 10))
                .endDate(LocalDate.of(2025, 7, 12))
                .number(10)
                .deadline(LocalDate.of(2025, 7, 5))
                .build();

        String username = "zhangsan";

        when(invitationRepository.findInvitationByParticipantName(username)).thenReturn(List.of());

        InvitationException exception = assertThrows(InvitationException.class, () ->
                invitationService.add(invitation, username)
        );

        assertEquals(200, exception.getCode());
        assertEquals("发布成功", exception.getMessage());
    }


    @ParameterizedTest
    @MethodSource("invalidInvitations")
    @DisplayName("发布无效邀请")
    void testPublishInvalidInvitations(Invitation invitation) {
        // 传入第二个参数用户名，例如固定用户名 "zhangsan"
        assertThrows(InvitationException.class, () -> invitationService.add(invitation, "zhangsan"));
    }

    static Stream<Invitation> invalidInvitations() {
        var user = "zhangsan";

            return Stream.of(
                    TestUtils.of(null, 2, 3, 1, user, 1, 1),
                    TestUtils.of(" ", 2, 3, 1, user, 1, 1),
                    TestUtils.of("a".repeat(101), 2, 3, 1, user, 1, 1),

                    TestUtils.of("abcd", NULL_OFFSET, 3, 1, user, 1, 2),
                    TestUtils.of("abcd", 2, NULL_OFFSET, 1, user, 1, 2),
                    TestUtils.of("abcd", 2, 3, NULL_OFFSET, user, 1, 2),

                    TestUtils.of("abcd", 3, 2, 1, user, 1, 2),
                    TestUtils.of("abcd", 2, 3, 3, user, 1, 2),
                    TestUtils.of("abcd", 2, 3, 1, null, 1, 2),

                    TestUtils.of("abcd", 2, 3, 1, user, 0, 2),
                    TestUtils.of("abcd", 2, 3, 1, user, -1, 2)
            );
    }

    @ParameterizedTest
    @MethodSource("overlappedByConvener")
    @DisplayName("发布与召集者发布的其他邀请时间冲突的邀请")
    void testPublishOverlappedByConvener(Overlap overlap) {
        when(invitationRepository.findByUser(overlap.convener())).thenReturn(List.of(overlap.other));
        assertThrows(InvitationException.class, () -> invitationService.add(overlap.one, overlap.convener()));
    }

    @ParameterizedTest
    @MethodSource("overlappedByRegistrant")
    @DisplayName("发布与召集者报名的其他邀请时间冲突的邀请")
    void testPublishOverlappedByRegistrant(Overlap overlap) {
        when(invitationRepository.findInvitationByParticipantName(overlap.convener())).thenReturn(List.of(overlap.other));
        assertThrows(InvitationException.class, () -> invitationService.add(overlap.one, overlap.convener()));
    }

    @ToString
    static class Overlap {
        Invitation one;
        Invitation other;
        boolean sameConvener;

        Overlap(boolean sameConvener) {
            this.sameConvener = sameConvener;
        }

        String convener() {
            return sameConvener ? "zhangsan" : "lisi";
        }
    }

    static Stream<Overlap> overlappedByConvener() {
        return Stream.of(overlappedInvitations(true));
    }

    static Stream<Overlap> overlappedByRegistrant() {
        return Stream.of(overlappedInvitations(false));
    }

    static Overlap overlappedInvitations(boolean sameConvener) {
        var overlap = new Overlap(sameConvener);
        overlap.one = TestUtils.of("a", 1, 10, 0, overlap.convener(), 1, 1);
        overlap.other = TestUtils.of("b", 5, 15, 0, overlap.convener(), 1, 1);
        return overlap;
    }
}