package travel.tests.invitations;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import travel.data.DataJdbcInvitationDetailRepository;
import travel.data.DataJdbcInvitationListRepository;
import travel.data.DataJdbcInvitationRepository;
import travel.data.DataJdbcParticipantRepository;
import travel.domain.Invitation;
import travel.domain.Participant;
import travel.service.InvitationException;
import travel.service.InvitationService;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class InvitationEnrollTests {

    private DataJdbcInvitationRepository invitationRepository;
    private DataJdbcParticipantRepository participantRepository;
    private DataJdbcInvitationListRepository invitationListRepository;
    private DataJdbcInvitationDetailRepository invitationDetailRepository;

    private InvitationService invitationService;

    @BeforeEach
    void setup() {
        invitationRepository = mock(DataJdbcInvitationRepository.class);
        participantRepository = mock(DataJdbcParticipantRepository.class);
        invitationListRepository = mock(DataJdbcInvitationListRepository.class);
        invitationDetailRepository = mock(DataJdbcInvitationDetailRepository.class);

        invitationService = new InvitationService(
                invitationRepository,
                participantRepository,
                invitationListRepository,
                invitationDetailRepository,
                null  // 你这里如果有AttachmentRepository也mock即可
        );
    }

    @Nested
    @DisplayName("报名功能测试")
    class EnrollTests {

        @ParameterizedTest(name = "{0}")
        @MethodSource("travel.tests.invitations.InvitationEnrollTests#provideEnrollTestCases")
        @DisplayName("报名参数化测试")
        void testEnroll(
                String testName,
                String username,
                String invitationId,
                Invitation invitation,
                List<Participant> existingParticipants,
                String expectedMessage
        ) {
            // 模拟仓库返回值
            when(invitationRepository.findInvitationById(invitationId)).thenReturn(invitation);
            when(participantRepository.findParticipantByInvitationId(invitationId))
                    .thenReturn(existingParticipants);

            // 其他更新操作，直接 doNothing 或可不设置，因为不返回
            doNothing().when(invitationRepository).updateInvitationById(anyString(), anyString(), anyInt());
            doNothing().when(invitationListRepository).updateInvitationListById(anyString(), anyString());
            doNothing().when(invitationDetailRepository).updateInvitationDetailById(anyString(), anyInt());
            when(participantRepository.save(any())).thenReturn(new Participant());

            if (expectedMessage == null || expectedMessage.isEmpty()) {
                // 正常不抛异常场景
                assertDoesNotThrow(() -> invitationService.enroll(invitationId, username));
            } else {
                InvitationException ex = assertThrows(InvitationException.class,
                        () -> invitationService.enroll(invitationId, username));
                assertEquals(expectedMessage, ex.getMessage());
            }
        }
    }

    static Stream<Arguments> provideEnrollTestCases() {
        LocalDate now = LocalDate.now();

        return Stream.of(
                Arguments.of(//邀请ID为空
                        "邀请ID为空",
                        "user1",
                        null,
                        null,
                        Collections.emptyList(),
                        "邀请ID不能为空"
                ),
                Arguments.of(//用户名为空
                        "用户名为空",
                        null,
                        "inv1",
                        null,
                        Collections.emptyList(),
                        "用户名不能为空"
                ),
                Arguments.of(
                        "邀请函不存在",
                        "user1",
                        "inv1",
                        null,
                        Collections.emptyList(),
                        "报名失败，邀请函不存在"
                ),
                Arguments.of(//自己报名自己
                        "报名自己创建的邀请失败",
                        "user1",
                        "inv1",
                        createInvitation("inv1", "user1", 10, 0, now.plusDays(1), now.plusDays(3), now.plusDays(5)),
                        Collections.emptyList(),
                        "报名失败，不能报名自己创建的邀请"
                ),
                Arguments.of(//报名人数=最大值
                        "报名人数已满",
                        "user2",
                        "inv2",
                        createInvitation("inv2", "owner", 5, 5, now.plusDays(1), now.plusDays(3), now.plusDays(5)),
                        Collections.emptyList(),
                        "报名失败，报名人数已满"
                ),
                Arguments.of(//报名已截止
                        "报名已截止",
                        "user3",
                        "inv3",
                        createInvitation("inv3", "owner", 5, 3, now.minusDays(10), now.minusDays(5), now.minusDays(1)),
                        Collections.emptyList(),
                        "报名失败，报名已截止"
                ),
                Arguments.of(//重复报名
                        "报名用户已存在",
                        "user4",
                        "inv4",
                        createInvitation("inv4", "owner", 10, 5, now.plusDays(1), now.plusDays(10), now.plusDays(5)),
                        List.of(createParticipant("user4", "inv4")),
                        "报名失败，user4已存在"
                ),
                Arguments.of(
                        "正常报名成功",
                        "user5",
                        "inv5",
                        createInvitation("inv5", "owner", 10, 5, now.plusDays(1), now.plusDays(10), now.plusDays(5)),
                        Collections.emptyList(),
                        "" // 空串表示无异常
                )
        );
    }

    private static Invitation createInvitation(
            String id, String creator, int number, int registered,
            LocalDate startDate, LocalDate endDate, LocalDate deadline) {
        return Invitation.builder()
                .id(id)
                .creator(creator)
                .user(creator) // 你的方法里判断 currentInvitation.getUser() 是否等于 username
                .number(number)
                .registered(registered)
                .startDate(startDate)
                .endDate(endDate)
                .deadline(deadline)
                .percent("0%")
                .attachment("")
                .build();
    }

    private static Participant createParticipant(String username, String invitationId) {
        Participant p = new Participant();
        p.setName(username);
        p.setInvitationId(invitationId);
        return p;
    }
}
