package travel.tests.service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import travel.data.*;
import travel.domain.*;
import travel.service.InvitationException;
import travel.service.InvitationService;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class InvitationServiceTest {

    private final DataJdbcInvitationRepository invitationRepository = mock(DataJdbcInvitationRepository.class);
    private final DataJdbcParticipantRepository participantRepository = mock(DataJdbcParticipantRepository.class);
    private final DataJdbcInvitationListRepository invitationListRepository = mock(DataJdbcInvitationListRepository.class);
    private final DataJdbcInvitationDetailRepository invitationDetailRepository = mock(DataJdbcInvitationDetailRepository.class);
    private final AttachmentRepository attachmentRepository = mock(AttachmentRepository.class);

    private final InvitationService invitationService = new InvitationService(
            invitationRepository,
            participantRepository,
            invitationListRepository,
            invitationDetailRepository,
            attachmentRepository
    );

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 测试数据源
     */
    public static Stream<Invitation> dataProvider() {
        return Stream.of(
                Invitation.builder()
                        .id(UUID.randomUUID().toString())
                        .title("Test Trip")
                        .description("This is a test trip.")
                        .number(5)
                        .registered(0)
                        .creator(null)
                        .startDate(LocalDate.now().plusDays(1))
                        .endDate(LocalDate.now().plusDays(3))
                        .deadline(LocalDate.now())
                        .build()
        );
    }

    /**
     * 测试发布邀请函
     */
    @ParameterizedTest
    @MethodSource("dataProvider")
    public void testAddInvitation(Invitation invitation) {
        InvitationException ex = assertThrows(InvitationException.class, () ->
                invitationService.add(invitation, "admin"));

        assertEquals(200, ex.getCode());
        assertEquals("发布成功", ex.getMessage());

        verify(invitationRepository, times(1)).insertInvitation(
                anyString(),
                eq(invitation.getTitle()),
                eq(invitation.getDescription()),
                eq(invitation.getStartDate()),
                eq(invitation.getEndDate()),
                eq(invitation.getNumber()),
                eq("admin"),
                eq(invitation.getDeadline()),
                isNull(),
                eq(0)
        );
    }

    /**
     * 测试报名功能：成功报名
     */
    @ParameterizedTest
    @MethodSource("dataProvider")
    public void testEnrollSuccess(Invitation invitation) {
        String user = "alice";
        String id = invitation.getId();
        invitation.setUser("admin");
        invitation.setRegistered(0);

        when(invitationRepository.findInvitationById(id)).thenReturn(invitation);
        when(participantRepository.findParticipantByInvitationId(id)).thenReturn(new ArrayList<>());
        when(invitationRepository.findInvitationByParticipantName(user)).thenReturn(new ArrayList<>());

        InvitationException ex = assertThrows(InvitationException.class,
                () -> invitationService.enroll(id, user));

        assertEquals(200, ex.getCode());
        assertEquals("报名成功", ex.getMessage());

        verify(participantRepository).save(argThat(p ->
                p.getName().equals(user) && p.getInvitationId().equals(id)));
    }

    /**
     * 测试取消报名功能
     */
    @ParameterizedTest
    @MethodSource("dataProvider")
    public void testCancelEnrollment(Invitation invitation) {
        invitation.setRegistered(1);
        String id = invitation.getId();
        String user = "alice";

        when(invitationRepository.findInvitationById(id)).thenReturn(invitation);
        when(participantRepository.findParticipantByInvitationId(id))
                .thenReturn(List.of(new Participant("p1", id, user, LocalDate.now().format(dtf))
                ));

        invitationService.cancelEnrollment(id, user);

        verify(participantRepository).deleteParticipantByInvitationIdAndName(id, user);
        verify(invitationRepository).updateInvitationById(eq(id), any(), eq(0));
    }

    /**
     * 测试上传附件功能
     */
    @ParameterizedTest
    @MethodSource("dataProvider")
    public void testUploadAttachment(Invitation invitation) {
        String id = invitation.getId();
        InputStream input = new ByteArrayInputStream("dummy".getBytes());

        when(invitationRepository.findInvitationById(id)).thenReturn(invitation);
        when(attachmentRepository.upload(input)).thenReturn("file123.pdf");

        String result = invitationService.uploadAttachment(id, input);
        assertEquals("file123.pdf", result);
        verify(invitationRepository).updateInvitationAttachmentById(id, "file123.pdf");
    }

    /**
     * 测试下载附件功能
     */
    @ParameterizedTest
    @MethodSource("dataProvider")
    public void testDownloadAttachment(Invitation invitation) {
        String id = invitation.getId();
        invitation.setAttachment("abc.pdf");

        InputStream mockStream = new ByteArrayInputStream("file".getBytes());
        when(invitationRepository.findInvitationById(id)).thenReturn(invitation);
        when(attachmentRepository.download("abc.pdf")).thenReturn(mockStream);

        InputStream result = invitationService.downloadAttachment(id);
        assertNotNull(result);
    }
}
