package travel.service;

import org.springframework.stereotype.Component;
import travel.data.*;
import travel.entity.Invitation;
import travel.entity.InvitationDetail;
import travel.entity.InvitationList;
import travel.entity.Participant;

import java.io.InputStream;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class InvitationService {
  private final DataJdbcInvitationRepository invitationRepository;
  private final DataJdbcParticipantRepository participantRepository;
  private final DataJdbcInvitationListRepository invitationListRepository;
  private final DataJdbcInvitationDetailRepository invitationDetailRepository;
  private  final AttachmentRepository attachmentRepository;

    public InvitationService(DataJdbcInvitationRepository invitationRepository, DataJdbcParticipantRepository participantRepository, DataJdbcInvitationListRepository invitationListRepository,DataJdbcInvitationDetailRepository invitationDetailRepository,AttachmentRepository attachmentRepository) {
        this.invitationRepository = invitationRepository;
        this.participantRepository = participantRepository;
        this.invitationListRepository = invitationListRepository;
        this.invitationDetailRepository = invitationDetailRepository;
        this.attachmentRepository=attachmentRepository;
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
public void enroll(String id, String username) {
    Participant participant = new Participant();
    // 获取当前报名的邀请函
    Invitation currentInvitation = invitationRepository.findInvitationById(id);
    if (currentInvitation == null) {
        throw new InvitationException(404, "报名失败，邀请函不存在");
    }

    for (Participant p : participantRepository.findParticipantByInvitationId(id)) {
        if (p.getName().equals(username)) {
            throw new InvitationException(400, "报名失败，" + username + "已存在");
        }
    }

    if (currentInvitation.getUser().equals(username)) {
        throw new InvitationException(400, "报名失败，不能报名自己创建的邀请");
    }

    if (currentInvitation.getRegistered() >= currentInvitation.getNumber()) {
        throw new InvitationException(400, "报名失败，报名人数已满");
    }

    if (localDate.format(formatter).compareTo(String.valueOf(currentInvitation.getDeadline())) > 0) {
        throw new InvitationException(400, "报名失败，报名已截止");
    }

    // 获取用户已报名的所有邀请函
    List<Invitation> userInvitations = invitationRepository.findInvitationByParticipantName(username);

    // 检查是否有时间段冲突
    for (Invitation userInvitation : userInvitations) {
        if (datesOverlap(currentInvitation.getStartDate(), currentInvitation.getEndDate(),
                userInvitation.getStartDate(), userInvitation.getEndDate())) {
            throw new InvitationException(400, "报名失败，您已报名的邀请函[" + userInvitation.getTitle() +
                    "]时间段冲突，无法报名此邀请函");
        }
    }


    // 执行报名逻辑
    String percent = df.format((double) (currentInvitation.getRegistered() + 1) / currentInvitation.getNumber());
    invitationRepository.updateInvitationById(id, percent, currentInvitation.getRegistered() + 1);
    invitationListRepository.updateInvitationListById(id, percent);
    invitationDetailRepository.updateInvitationDetailById(id, currentInvitation.getRegistered() + 1);

    participant.setName(username);
    participant.setInvitationId(id);
    participant.setEnroll_date(LocalDate.now().format(formatter));
    participantRepository.save(participant);

    throw new InvitationException(200, "报名成功");
}
    public void cancelEnrollment(String id, String username) {
        // 检查邀请函是否存在
        Invitation invitation = invitationRepository.findInvitationById(id);
        if (invitation == null) {
            throw new InvitationException(404, "未找到邀请函信息");
        }

        // 检查是否已到报名截止日期
        if (localDate.format(formatter).compareTo(String.valueOf(invitation.getDeadline())) > 0) {
            throw new InvitationException(400, "已过报名截止日期，无法取消报名");
        }

        // 检查用户是否报名过该邀请函
        List<Participant> participants = participantRepository.findParticipantByInvitationId(id);
        boolean isEnrolled = participants.stream().anyMatch(p -> p.getName().equals(username));
        if (!isEnrolled) {
            throw new InvitationException(400, "用户未报名该邀请函");
        }

        // 更新报名人数和比例
        String percent = df.format((double) (invitation.getRegistered() - 1) / invitation.getNumber());
        invitationRepository.updateInvitationById(id, percent, invitation.getRegistered() - 1);

        // 删除报名记录
        participantRepository.deleteParticipantByInvitationIdAndName(id, username);
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return !(end1.isBefore(start2) || start1.isAfter(end2));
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


    public void deleteInvitation(String id) throws InvitationException {
        // 检查邀请函是否存在
        Optional<Invitation> invitation = invitationRepository.findById(id);
        if (invitation.isEmpty()) {
            throw new InvitationException(404, "未找到邀请函信息");
        }

        // 检查是否已有报名用户
        List<Participant> participants = participantRepository.findParticipantByInvitationId(id);
        if (!participants.isEmpty()) {
            throw new InvitationException(400, "邀请函已有报名用户，无法删除");
        }

        // 删除邀请函
        invitationRepository.deleteById(id);
    }

    public List<InvitationList> displayInvitationListByKeyword(String keyword){
        return invitationListRepository.findInvitationListByKeyword(keyword);
    }
    public List<InvitationList> displayInvitationListByDate(LocalDate startDate,LocalDate endDate){

        return invitationListRepository.findInvitationListByDate(startDate,endDate);
    }

    /**
     *上传附件到华为云obs
     */
    public String uploadAttachment(String id, InputStream stream) {
        var invitation = this.invitationRepository.findInvitationById(id);
        if (invitation == null) {
            throw new InvitationException("invitation[id: %s] not found", id);
        }

        var file = attachmentRepository.upload(stream);
        invitationRepository.updateInvitationAttachmentById(id,file);

        return file;
    }
    /**
     *从华为云obs下载附件
     */
    public InputStream downloadAttachment(String id) {
        var invitation = this.invitationRepository.findInvitationById(id);
        if (invitation == null) {
            throw new InvitationException("invitation[id: %s] not found", id);
        }

        var file = invitation.getAttachment();

        return attachmentRepository.download(file);
    }

    public List<InvitationList> displayAllInvitationListOrderedByCreateDate() {
        return invitationListRepository.findAllOrderedByCreateDateDesc();
    }
    public List<Participant> displayParticipantsOrderedByEnrollDate(String invitationId) {
        return participantRepository.findParticipantByInvitationIdOrderByEnrollDateDesc(invitationId);
    }
    public void deleteInvitationsByKeyword(String keyword) throws InvitationException {
        List<Invitation> invitations = invitationRepository.findAll().stream()
                .filter(invitation -> invitation.getTitle().contains(keyword))
                .collect(Collectors.toList());

        // 检查是否有报名的用户，防止误删除
        for (Invitation invitation : invitations) {
            List<Participant> participants = participantRepository.findParticipantByInvitationId(invitation.getId());
            if (!participants.isEmpty()) {
                throw new InvitationException(400, "无法删除，邀请函 [" + invitation.getTitle() + "] 已有报名用户");
            }
        }

        invitationRepository.deleteInvitationsByKeyword(keyword);
    }


}








