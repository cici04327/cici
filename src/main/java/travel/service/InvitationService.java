package travel.service;

import org.springframework.stereotype.Component;
import travel.data.DataJdbcInvitationDetailRepository;
import travel.data.DataJdbcInvitationListRepository;
import travel.data.DataJdbcInvitationRepository;
import travel.data.DataJdbcParticipantRepository;
import travel.entity.Invitation;
import travel.entity.InvitationDetail;
import travel.entity.InvitationList;
import travel.entity.Participant;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class InvitationService {
  private final DataJdbcInvitationRepository invitationRepository;
  private final DataJdbcParticipantRepository participantRepository;
  private final DataJdbcInvitationListRepository invitationListRepository;
  private final DataJdbcInvitationDetailRepository invitationDetailRepository;

    public InvitationService(DataJdbcInvitationRepository invitationRepository, DataJdbcParticipantRepository participantRepository, DataJdbcInvitationListRepository invitationListRepository,DataJdbcInvitationDetailRepository invitationDetailRepository) {
        this.invitationRepository = invitationRepository;
        this.participantRepository = participantRepository;
        this.invitationListRepository = invitationListRepository;
        this.invitationDetailRepository = invitationDetailRepository;
    }

    //时间
    LocalDate localDate=LocalDate.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    DecimalFormat df = new DecimalFormat("0.00%");

    boolean flag = true;
//发布邀请函
    public void add(Invitation invitation,String username){
        //时间限制
        if (localDate.format(formatter).compareTo(String.valueOf(invitation.getStartDate())) > 0) {
            flag=false;
            throw new InvitationException(400,"发布失败，开始日期不能早于当前日期");
        }
        if (invitation.getStartDate().isAfter(invitation.getEndDate())) {
            flag=false;
            throw new InvitationException(400,"发布失败，开始日期不能晚于结束日期");
        }
        if (invitation.getDeadline().isAfter(invitation.getStartDate())) {
            flag=false;
            throw new InvitationException(400,"发布失败，报名截至日期不能晚于开始日期");
        }

        if(flag){
            String id=UUID.randomUUID().toString();
            invitationRepository.insertInvitation(id,invitation.getTitle(),invitation.getDescription(),invitation.getStartDate(),invitation.getEndDate(),invitation.getNumber(),username,invitation.getDeadline(),null,0);
            invitationListRepository.insertInvitationList(id,invitation.getTitle(),localDate,username,null);
            invitationDetailRepository.insertInvitationDetail(id,invitation.getTitle(),invitation.getDescription(),invitation.getStartDate(),invitation.getEndDate(),invitation.getNumber(),0,invitation.getDeadline());
            throw new InvitationException(200,"发布成功");
        }
    }

//报名邀请函
    public void enroll(String id,String username){
        Participant participant=new Participant();
        for(Invitation i:invitationRepository.findAll()){
            if(i.getId().equals(id)){
                for(Participant p: participantRepository.findParticipantByInvitationId(id)){
                    if(p.getName().equals(username)){
                        flag=false;
                        throw new InvitationException(400,"报名失败，"+username+"已存在");
                    }
                }
                    if(i.getUser().equals(username)){
                        flag=false;
                        throw new InvitationException(400,"报名失败，不能报名自己创建的邀请");
                    }

                if(i.getRegistered()>=i.getNumber()){
                    flag=false;
                    throw new InvitationException(400,"报名失败，报名人数已满");
                }
                if(localDate.format(formatter).compareTo(String.valueOf(i.getDeadline()))>0){
                    flag=false;
                    throw new InvitationException(400,"报名失败，报名已截止");
                }
                if(flag){
                    String percent=df.format((double) (i.getRegistered()+1)/i.getNumber());
//                    invitation.setId(id);
//                    invitation.setTitle(i.getTitle());
//                    invitation.setDescription(i.getDescription());
//                    invitation.setStartDate(i.getStartDate());
//                    invitation.setEndDate(i.getEndDate());
//                    invitation.setNumber(i.getNumber());
//                    invitation.setUser(i.getUser());
//                    invitation.setDeadline(i.getDeadline());
//                    invitation.setRegistered(i.getRegistered()+1);
//                    invitation.setPercent(percent);
//                    invitationRepository.save(invitation);
                    invitationRepository.updateInvitationById(id,percent,i.getRegistered()+1);
                    invitationListRepository.updateInvitationListById(id,percent);
                    invitationDetailRepository.updateInvitationDetailById(id,i.getRegistered()+1);

                    participant.setName(username);
                    participant.setInvitationId(id);
                    participant.setEnroll_date(LocalDate.now().format(formatter));
                    participantRepository.save(participant);
                    throw new InvitationException(200,"报名成功");
                }
            }
        }

    }
    public List<InvitationDetail> display(String id) {
        return invitationDetailRepository.findInvitationDetailById(id);
    }
    public List<InvitationList> displayAllInvitationList() {
        return invitationListRepository.findAll();
    }
    public List<InvitationList> displayNoExpiredInvitationList() {
        return invitationListRepository.findNoExpiredInvitationList();
    }
    public List<Invitation> displayMyInvitation(String name) {
        return invitationRepository.findMyInvitationByName(name);
    }
    public List<Participant> displayParticipant(String invitationId) {
        return participantRepository.findParticipantByInvitationId(invitationId);
    }
    public List<Invitation> displayInvitationByParticipantName(String name){
        return invitationRepository.findInvitationByParticipantName(name);
    }
    public List<InvitationList> displayInvitationListByKeyword(String keyword){
        return invitationListRepository.findInvitationListByKeyword(keyword);
    }

    public void deleteInvitation(String id) throws InvitationException {
        // 假设 InvitationRepository 是与数据库交互的对象
        Optional<Invitation> invitation = invitationRepository.findById(id);
        if (invitation.isEmpty()) {
            throw new InvitationException(404, "未找到邀请函信息");
        }
        invitationRepository.deleteById(id);
    }

}
