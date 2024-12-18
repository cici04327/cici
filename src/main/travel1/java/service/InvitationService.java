package service;

import com.fasterxml.jackson.databind.ObjectMapper;
import data.InvitationRepository;
import jakarta.servlet.http.HttpServletResponse;
import entity.PostMsg;
import entity.Tourist;
import entity.Invitation;
import entity.InvitationDetail;
import entity.InvitationList;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
@Component
public class InvitationService {
    private final InvitationRepository invitationRepository=new InvitationRepository();
    //时间
    LocalDate localDate=LocalDate.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    boolean flag = true;
    Tourist tourist=new Tourist();
    PostMsg postMsg=new PostMsg();
    int id=1;

    public void add(Invitation invitation,String username){
        InvitationDetail invitationDetail=new InvitationDetail();
        InvitationList invitationList=new InvitationList();


        if (localDate.format(formatter).compareTo(invitation.getStartDate()) > 0) {
            flag=false;
            throw new InvitationException(400,"发布失败，开始日期不能早于当前日期");
        }
        if (invitation.getStartDate().compareTo(invitation.getEndDate()) > 0) {
            flag=false;
            throw new InvitationException(400,"发布失败，开始日期不能晚于结束日期");
        }

        if(flag){

            invitationDetail.setId(id);
            invitationDetail.setTitle(invitation.getTitle());
            invitationDetail.setDescription(invitation.getDescription());
            invitationDetail.setStartDate(invitation.getStartDate());
            invitationDetail.setEndDate(invitation.getEndDate());
            invitationDetail.setNumber(invitation.getNumber());
            invitationDetail.setRegistered(8);
            invitationDetail.setDeadline(invitation.getDeadline());

            invitationList.setId(id);
            invitationList.setTitle(invitation.getTitle());
            invitationList.setUser(username);
            invitationList.setCreateDate(localDate.format(formatter));
            invitationList.setPercent((double) invitationDetail.getRegistered() / invitation.getNumber());

            invitationRepository.save(invitationDetail,invitationList);

            id=id+1;
    }

    }
    public void enroll(int id,String username){
        for(InvitationDetail i:invitationRepository.getList2()){
            if(i.getId()==id){
                for(Tourist t: invitationRepository.getList3()){
                    if(t.getName().equals(username)){
                        flag=false;
                        throw new InvitationException(400,"报名失败，"+username+"已存在");
                    }
                }
                for(InvitationList inv: invitationRepository.getList1()){
                    if(inv.getUser()==username){
                        flag=false;
                        throw new InvitationException(400,"报名失败，不能报名自己创建的邀请");
                    }
                }
                if(i.getRegistered()>=i.getNumber()){
                    flag=false;
                    throw new InvitationException(400,"报名失败，报名人数已满");
                }
                if(localDate.format(formatter).compareTo(i.getDeadline())>0){
                    flag=false;
                    throw new InvitationException(400,"报名失败，报名已截止");
                }
                if(flag){
                    tourist.setName(username);
                    tourist.setCreated(localDate.format(formatter));
                    invitationRepository.application(tourist);

                    i.setRegistered(i.getRegistered()+1);
                    for(InvitationList inv: invitationRepository.getList1()){
                        inv.setPercent((double) i.getRegistered() /i.getNumber());
                    }
                    throw new InvitationException(200,"报名成功");
                }
            }
        }
    }
    public void display(int id, HttpServletResponse resp) throws IOException {
        var mapper = new ObjectMapper();
        for (InvitationDetail invitationDetail1 : invitationRepository.getList2()) {
            if(invitationDetail1.getId()==id){
                resp.setContentType("application/json");
                resp.getWriter().println(mapper.writeValueAsString(invitationDetail1));
                break;
            }
            else{
                throw new InvitationException(400,"没有此邀请");
            }
        }
    }
    public void displayAll( HttpServletResponse resp) throws IOException {
        var mapper = new ObjectMapper();
        resp.setContentType("application/json");
        resp.getWriter().println(mapper.writeValueAsString(invitationRepository.getList1()));
    }
    public void displayMsg(HttpServletResponse resp,int code,String msg) throws IOException {
        var mapper = new ObjectMapper();
        resp.setContentType("application/json");
        postMsg.setCode(code);
        postMsg.setMsg(msg);
        resp.getWriter().println(mapper.writeValueAsString(postMsg));
    }

}
