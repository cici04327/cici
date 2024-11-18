package travel.api;

import org.springframework.web.bind.annotation.*;
import travel.entity.Invitation;
import travel.entity.InvitationDetail;
import travel.entity.InvitationList;
import travel.entity.PostMsg;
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
    PostMsg postMsg=new PostMsg();

    @PostMapping("/invitation")
    public PostMsg invitation(@RequestBody Invitation invitation,
                              @SessionAttribute String username) throws InvitationException {

            try {
                invitationService.add(invitation,username);
            }catch (InvitationException e){
               postMsg.setCode(e.getCode());
               postMsg.setMsg(e.getMessage());
            }

        return postMsg;
    }

    @PostMapping("/invitation/{id}")
    public PostMsg enroll( @SessionAttribute String username,
                           @PathVariable int id) throws InvitationException {
        try{
            invitationService.enroll(id,username);
        }catch (InvitationException e){
            postMsg.setCode(e.getCode());
            postMsg.setMsg(e.getMessage());
        }
        return postMsg;
    }

    @GetMapping("/invitation")
    public List<InvitationList> searchInvitationList(){
        //查看所有邀请函
        return invitationService.displayAll();

    }

    @GetMapping("/invitation/{id}")
    public InvitationDetail searchInvitationDetail(@PathVariable int id) throws IOException {

        return invitationService.display(id);
    }

}
