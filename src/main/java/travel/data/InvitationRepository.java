package travel.data;

import org.springframework.stereotype.Component;
import travel.entity.InvitationDetail;
import travel.entity.InvitationList;
import travel.entity.Tourist;

import java.util.ArrayList;
import java.util.List;
@Component
public class  InvitationRepository {
    List<InvitationList> list1=new ArrayList<>();
    List<InvitationDetail> list2=new ArrayList<>();
    List<Tourist> list3=new ArrayList<>();

    public List<InvitationList> getList1() {
        return list1;
    }

    public List<InvitationDetail> getList2() {
        return list2;
    }

    public List<Tourist> getList3() {
        return list3;
    }

    public void save(InvitationDetail invitationDetail, InvitationList invitationList){
        list1.add(invitationList);
        list2.add(invitationDetail);
    }
    public void application(Tourist tourist){
        list3.add(tourist);
    }




}
