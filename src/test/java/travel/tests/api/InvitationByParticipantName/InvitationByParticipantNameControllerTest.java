package travel.tests.api.InvitationByParticipantName;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import travel.data.DataJdbcInvitationRepository;
import travel.data.DataJdbcParticipantRepository;
import travel.domain.Participant;
import java.util.UUID;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("physical")
public class InvitationByParticipantNameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataJdbcInvitationRepository invitationRepository;

    @Autowired
    private DataJdbcParticipantRepository participantRepository;

    //  声明为类字段，供 setup() 和测试方法共享使用
    private String invitationId;
    private String participantName;

    @BeforeEach
    void setup() {
        long timestamp = System.currentTimeMillis();
        this.invitationId = "invitation-" + timestamp;
        this.participantName = "userA-" + timestamp;

        // 插入邀请函
        invitationRepository.insertInvitation(
                invitationId,
                "测试邀请-" + timestamp,
                "描述-" + timestamp,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(5),
                10,
                "creatorUser-" + timestamp,
                LocalDate.now(),
                null,
                0
        );

        // 插入参与者
        participantRepository.save(
                Participant.builder()
                        .invitationId(invitationId)
                        .name(participantName)
                        .enrollDate(LocalDate.now().toString())
                        .build()
        );
    }

    @Test
    @DisplayName("GET /travel_together/invitation/participantName/{name} 返回用户报名邀请列表")
    void apiSearchInvitationByParticipantName_ShouldReturnInvitations() throws Exception {
        mockMvc.perform(get("/travel_together/invitation/participantName/" + participantName)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(invitationId));
    }
}


