package travel.tests.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import travel.api.InvitationController;
import travel.domain.InvitationList;
import travel.service.InvitationService;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InvitationController.class)
public class InvitationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InvitationService invitationService;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    public void testEnroll() throws Exception {
        doNothing().when(invitationService).enroll("inv1", "user1");

        mockMvc.perform(post("/travel_together/invitation/inv1")
                        .sessionAttr("username", "user1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("Enrolled successfully."))
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    public void testSearchAllInvitationList() throws Exception {
        InvitationList list = new InvitationList();
        list.setTitle("Trip");

        when(invitationService.displayAllInvitationList()).thenReturn(List.of(list));

        mockMvc.perform(get("/travel_together/invitation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Trip"));
    }

    @Test
    public void testDownloadAttachment() throws Exception {
        when(invitationService.downloadAttachment("inv1"))
                .thenReturn(new ByteArrayInputStream("test content".getBytes()));

        mockMvc.perform(get("/travel_together/invitations/inv1/attachment"))
                .andExpect(status().isOk());
    }



    @Test
    public void testCancelEnrollment() throws Exception {
        doNothing().when(invitationService).cancelEnrollment("inv1", "user1");

        mockMvc.perform(delete("/travel_together/invitation/inv1/participant/user1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("取消报名成功"));
    }

}