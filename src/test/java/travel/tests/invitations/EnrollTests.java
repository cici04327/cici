package travel.tests.invitations;

import travel.data.*;
import travel.domain.Invitation;
import travel.domain.Participant;
import travel.service.InvitationException;
import travel.service.InvitationService;
import travel.tests.registrations.TestUtils;
import lombok.ToString;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("测试报名邀请功能")
class EnrollTests {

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
    @DisplayName("报名成功")
    void testEnrollSuccess() {
        String invitationId = "inv123";
        String username = "zhangsan";

        var invitation = TestUtils.of("title", 1, 10, 5, "lisi", 1, 1);
        invitation.setId(invitationId);
        invitation.setRegistered(0);
        invitation.setDeadline(LocalDate.now().plusDays(1));

        when(invitationRepository.findInvitationById(invitationId)).thenReturn(invitation);
        when(participantRepository.findParticipantByInvitationId(invitationId)).thenReturn(List.of());
        when(invitationRepository.findInvitationByParticipantName(username)).thenReturn(List.of());

        doNothing().when(invitationRepository).updateInvitationById(anyString(), anyString(), anyInt());
        doNothing().when(invitationListRepository).updateInvitationListById(anyString(), anyString());
        doNothing().when(invitationDetailRepository).updateInvitationDetailById(anyString(), anyInt());

        Participant mockedParticipant = new Participant();
        mockedParticipant.setId(123L);
        when(participantRepository.save(any())).thenReturn(mockedParticipant);

        // 真正调用，无需捕获异常，直接断言无异常抛出
        assertDoesNotThrow(() -> {
            invitationService.enroll(invitationId, username);
        });
    }


    @ParameterizedTest
    @MethodSource("invalidEnrollInputs")
    @DisplayName("报名无效输入异常")
    void testEnrollInvalidInputs(String invitationId, String username, int expectedCode, String expectedMsg) {
        InvitationException ex = assertThrows(InvitationException.class, () -> {
            invitationService.enroll(invitationId, username);
        });
        assertEquals(expectedCode, ex.getCode());
        // 也可以断言消息中包含某关键字
        assert(ex.getMessage().contains(expectedMsg));
    }

    static Stream<Object[]> invalidEnrollInputs() {
        return Stream.of(
                new Object[] { null, "zhangsan", 400, "邀请ID不能为空" },
                new Object[] { " ", "zhangsan", 400, "邀请ID不能为空" },
                new Object[] { "inv1", null, 400, "用户名不能为空" },
                new Object[] { "inv1", " ", 400, "用户名不能为空" }
        );
    }

    @Test
    @DisplayName("报名邀请不存在")
    void testEnrollInvitationNotFound() {
        when(invitationRepository.findInvitationById("inv1")).thenReturn(null);

        InvitationException ex = assertThrows(InvitationException.class, () -> {
            invitationService.enroll("inv1", "zhangsan");
        });
        assertEquals(404, ex.getCode());
        assertEquals("报名失败，邀请函不存在", ex.getMessage());
    }

    @Test
    @DisplayName("报名自己创建的邀请失败")
    void testEnrollOwnInvitationFail() {
        var invitation = TestUtils.of("title", 1, 10, 5, "zhangsan", 1, 1);
        invitation.setId("inv1");
        invitation.setRegistered(0);
        invitation.setDeadline(LocalDate.now().plusDays(1));
        invitation.setCreator("zhangsan");
        when(invitationRepository.findInvitationById("inv1")).thenReturn(invitation);

        InvitationException ex = assertThrows(InvitationException.class, () -> {
            invitationService.enroll("inv1", "zhangsan");
        });
        assertEquals(400, ex.getCode());
        assertEquals("报名失败，不能报名自己创建的邀请", ex.getMessage());
    }

    @Test
    @DisplayName("报名人数已满")
    void testEnrollFullFail() {
        var invitation = TestUtils.of("title", 1, 10, 5, "lisi", 1, 1);
        invitation.setId("inv1");
        invitation.setRegistered(10); // 已满
        invitation.setDeadline(LocalDate.now().plusDays(1));

        when(invitationRepository.findInvitationById("inv1")).thenReturn(invitation);

        InvitationException ex = assertThrows(InvitationException.class, () -> {
            invitationService.enroll("inv1", "zhangsan");
        });
        assertEquals(400, ex.getCode());
        assertEquals("报名失败，报名人数已满", ex.getMessage());
    }

    @Test
    @DisplayName("报名已截止")
    void testEnrollDeadlinePassed() {
        var invitation = TestUtils.of("title", 1, 10, 4, "lisi", 1, 1);
        invitation.setId("inv1");
        invitation.setRegistered(4);  // 小于最大人数，避免人数已满异常
        invitation.setNumber(5);
        invitation.setDeadline(LocalDate.now().minusDays(1)); // 已截止

        when(invitationRepository.findInvitationById("inv1")).thenReturn(invitation);

        InvitationException ex = assertThrows(InvitationException.class, () -> {
            invitationService.enroll("inv1", "zhangsan");
        });
        assertEquals(400, ex.getCode());
        assertEquals("报名失败，报名已截止", ex.getMessage());
    }
    @Test
    @DisplayName("报名人数已满")
    void testEnrollFull() {
        var invitation = TestUtils.of("title", 1, 10, 5, "lisi", 1, 1);
        invitation.setId("inv2");
        invitation.setRegistered(5);  // 已满人数
        invitation.setNumber(5);
        invitation.setDeadline(LocalDate.now().plusDays(1)); // 报名还未截止

        when(invitationRepository.findInvitationById("inv2")).thenReturn(invitation);

        InvitationException ex = assertThrows(InvitationException.class, () -> {
            invitationService.enroll("inv2", "zhangsan");
        });
        assertEquals(400, ex.getCode());
        assertEquals("报名失败，报名人数已满", ex.getMessage());
    }


    @Test
    @DisplayName("报名用户已存在")
    void testEnrollUserAlreadyExists() {
        var invitation = TestUtils.of("title", 1, 10, 5, "lisi", 1, 1);
        invitation.setId("inv1");
        invitation.setRegistered(5);
        invitation.setDeadline(LocalDate.now().plusDays(1));

        when(invitationRepository.findInvitationById("inv1")).thenReturn(invitation);

        Participant participant = new Participant();
        participant.setName("zhangsan");
        participant.setInvitationId("inv1");
        participant.setEnrollDate(null);

        when(participantRepository.findParticipantByInvitationId("inv1"))
                .thenReturn(List.of(participant));

        InvitationException ex = assertThrows(InvitationException.class, () -> {
            invitationService.enroll("inv1", "zhangsan");
        });
        assertEquals(400, ex.getCode());
        assertEquals("报名失败，zhangsan已存在", ex.getMessage());
    }



    @ToString
    static class Overlap {
        Invitation one;
        Invitation other;
        String username;

        Overlap(Invitation one, Invitation other, String username) {
            this.one = one;
            this.other = other;
            this.username = username;
        }

        String username() {
            return username;
        }
    }


    static Stream<Overlap> overlappedInvitations() {
        Invitation inv1 = TestUtils.of("inv1", 1, 10, 5, "lisi", 1, 1);
        inv1.setId("inv1");
        inv1.setStartDate(LocalDate.of(2025, 6, 1));
        inv1.setEndDate(LocalDate.of(2025, 6, 10));
        inv1.setDeadline(LocalDate.now().plusDays(5));
        inv1.setRegistered(0);

        Invitation inv2 = TestUtils.of("inv2", 5, 15, 5, "zhangsan", 1, 1);
        inv2.setId("inv2");
        inv2.setStartDate(LocalDate.of(2025, 6, 8));
        inv2.setEndDate(LocalDate.of(2025, 6, 15));
        inv2.setDeadline(LocalDate.now().plusDays(5));
        inv2.setRegistered(0);

        return Stream.of(new Overlap(inv1, inv2, "zhangsan"));
    }
}
