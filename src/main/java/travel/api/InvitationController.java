package travel.api;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import travel.domain.*;
import travel.service.InvitationException;
import travel.service.InvitationService;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController

public class InvitationController {
    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {

        this.invitationService = invitationService;
    }

    PostMsg postMsg = new PostMsg();

    @PostMapping("/travel_together/invitation")
    public PostMsg invitation(@RequestBody Invitation invitation,
                              @SessionAttribute(name = "username", required = false) String username) {
        PostMsg postMsg = new PostMsg();

        if (username == null || username.isBlank()) {
            postMsg.setCode(400);
            postMsg.setMsg("用户名不能为空");
            return postMsg;
        }

        try {
            invitationService.add(invitation, username);
            postMsg.setCode(200);
            postMsg.setMsg("发布成功");

        } catch (InvitationException e) {
            postMsg.setCode(e.getCode());
            postMsg.setMsg(e.getMessage());
        }
        return postMsg;
    }



    @PostMapping("/travel_together/invitation/{id}")
    public PostMsg enroll(@SessionAttribute(name = "username", required = false) String username,
                          @PathVariable String id) throws InvitationException {
        PostMsg postMsg = new PostMsg();
        if (username == null || username.trim().isEmpty()) {
            postMsg.setCode(401);
            postMsg.setMsg("操作失败：请先登录");
            return postMsg;
        }
        try {
            invitationService.enroll(id, username);
            postMsg.setCode(200);
            postMsg.setMsg("Enrolled successfully.");
        } catch (InvitationException e) {
            postMsg.setCode(e.getCode());
            postMsg.setMsg(e.getMessage());
        }
        return postMsg;
    }

    @GetMapping("/travel_together/invitation")
    public Object searchInvitationList(@SessionAttribute(name = "username", required = false) String username) {
        if (username == null || username.isBlank()) {
            return Map.of("code", 401, "msg", "操作失败，请先登录");
        }

        return invitationService.displayAllInvitationList();
    }



    @GetMapping("/travel_together/invitation/{id}")
    public List<InvitationDetail> searchInvitationDetail(@PathVariable String id) throws IOException {

        return invitationService.display(id);
    }

    @GetMapping("/travel_together/noExpiredInvitation")
    public List<InvitationList> searchNoExpiredInvitationList() {
        //查看所有未过期的邀请函
        return invitationService.displayNoExpiredInvitationList();
    }

    @GetMapping("/travel_together/invitation/myInvitation/{name}")
    public List<Invitation> searchMyInvitation(@PathVariable String name) throws IOException {

        return invitationService.displayMyInvitation(name);
    }

    /**
     * 查看当前已报名的用户信息，结果按报名时间倒序排列
     */
    @GetMapping("/travel_together/invitation/participant/{invitationId}")
    public List<Participant> searchParticipant(@PathVariable String invitationId) throws IOException {

        return invitationService.displayParticipant(invitationId);
    }


    @GetMapping("/travel_together/invitation/participantName/{name}")
    public List<Invitation> searchInvitationByParticipantName(@PathVariable String name) throws IOException {
        return invitationService.displayInvitationByParticipantName(name);
    }
    @DeleteMapping("/travel_together/invitation/{id}")
    public PostMsg deleteInvitation(@PathVariable String id) {
        PostMsg postMsg = new PostMsg();
        try {
            invitationService.deleteInvitation(id);
            postMsg.setCode(200);
            postMsg.setMsg("Invitation deleted successfully.");
        } catch (InvitationException e) {
            postMsg.setCode(e.getCode());
            postMsg.setMsg(e.getMessage());
        }
        return postMsg;
    }
    @GetMapping("/travel_together/invitation/ByKeyword")
    public List<InvitationList> searchInvitationIdByKeyword(@RequestParam String keyword) throws IOException {
        return invitationService.displayInvitationListByKeyword(keyword);
    }
    @GetMapping("/travel_together/invitation/ByDate")
    public List<InvitationList> searchInvitationListByDate(@RequestParam LocalDate startDate,
                                                           @RequestParam LocalDate endDate) throws IOException {
        return invitationService.displayInvitationListByDate(startDate, endDate);
    }


    /**
     * 上传邀请函附件到华为云obs
     */
    @PostMapping("/travel_together/invitations/{id}/attachment")
    public ResponseEntity<?> upload(@PathVariable String id, @RequestPart("file") MultipartFile file) {
        try {
            var filename = invitationService.uploadAttachment(id, file.getInputStream());
            return ResponseEntity.created(new URI(filename)).build();
        } catch (IOException | InvitationException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }


    }

    /**
     * 从华为云obs下载邀请函附件
     */
    @GetMapping("/travel_together/invitations/{id}/attachment")
    public ResponseEntity<?> download(@PathVariable String id) throws IOException {
        try {
            var stream = invitationService.downloadAttachment(id);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(new InputStreamResource(stream));
        } catch (InvitationException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }
    @GetMapping("/travel_together/invitation/orderedByCreateDate")
    public List<InvitationList> getInvitationListOrderedByCreateDate() {
        return invitationService.displayAllInvitationListOrderedByCreateDate();
    }
    /**
     * 查看当前已报名的用户信息，结果按报名时间倒序排列
     */
    @GetMapping("/travel_together/invitation/participant/{invitationId}/ordered")
    public List<Participant> searchParticipantsOrderedByEnrollDate(@PathVariable String invitationId) throws IOException {
        return invitationService.displayParticipantsOrderedByEnrollDate(invitationId);
    }
    @DeleteMapping("/travel_together/invitation/{id}/participant/{username}")
    public PostMsg cancelEnrollment(@PathVariable String id, @PathVariable String username) {
        PostMsg postMsg = new PostMsg();
        try {
            invitationService.cancelEnrollment(id, username);
            postMsg.setCode(200);
            postMsg.setMsg("取消报名成功");
        } catch (InvitationException e) {
            postMsg.setCode(e.getCode());
            postMsg.setMsg(e.getMessage());
        }
        return postMsg;
    }

    @DeleteMapping("/travel_together/invitations/byKeyword")
    public PostMsg deleteInvitationsByKeyword(@RequestParam String keyword) {
        PostMsg postMsg = new PostMsg();
        try {
            invitationService.deleteInvitationsByKeyword(keyword);
            postMsg.setCode(200);
            postMsg.setMsg("匹配关键字的邀请函已成功删除");
        } catch (InvitationException e) {
            postMsg.setCode(e.getCode());
            postMsg.setMsg(e.getMessage());
        }
        return postMsg;
    }


}
























