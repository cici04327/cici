package travel.api;

import org.springframework.web.bind.annotation.*;
import travel.entity.*;
import travel.service.InvitationException;
import travel.service.InvitationService;

import java.io.IOException;
import java.util.List;

@RestController
public class InvitationController {
    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    PostMsg postMsg = new PostMsg();

    @PostMapping("/travel_together/invitation")
    public PostMsg invitation(@RequestBody Invitation invitation,
                              @SessionAttribute String username) throws InvitationException {

        try {
            invitationService.add(invitation, username);
        } catch (InvitationException e) {
            postMsg.setCode(e.getCode());
            postMsg.setMsg(e.getMessage());
        }

        return postMsg;
    }

    @PostMapping("/travel_together/invitation/{id}")
    public PostMsg enroll(@SessionAttribute String username,
                          @PathVariable String id) throws InvitationException {
        try {
            invitationService.enroll(id, username);
        } catch (InvitationException e) {
            postMsg.setCode(e.getCode());
            postMsg.setMsg(e.getMessage());
        }
        return postMsg;
    }

    @GetMapping("/travel_together/invitation")
    public List<InvitationList> searchInvitationList() {
        //查看所有邀请函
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




}
