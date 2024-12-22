package travel.data;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import travel.entity.InvitationList;

import java.time.LocalDate;
import java.util.List;

@Repository("djInvitationListRepository")
public interface DataJdbcInvitationListRepository extends CrudRepository<InvitationList, String> {
//插入邀请函列表
    @Modifying
    @Query("insert into invitation_list(id, title, createDate, user, percent) values(:id, :title, :createDate, :user, :percent)")
    void insertInvitationList(String id, String title, LocalDate createDate, String user, String percent);
//修改百分比
    @Modifying
    @Query("update invitation_list set percent= :percent where id= :id")
    void updateInvitationListById(@Param("id") String id, @Param("percent") String percent);
 //查询所有邀请函列表
    @Override
    List<InvitationList> findAll();

    @Query("SELECT invitation_list.id, invitation_list.title, createDate, invitation_list.user, invitation_list.percent FROM invitation_list LEFT JOIN invitation ON invitation_list.id=invitation.id WHERE deadline>now()")
    List<InvitationList> findNoExpiredInvitationList();

    @Query("select * from invitation_list left join invitation on invitation_list.id=invitation.id where invitation.title like CONCAT('%',:keyword,'%') or invitation.description like CONCAT('%',:keyword,'%')")
    List<InvitationList> findInvitationListByKeyword( String keyword);
    @Query("select * from invitation_list left join invitation on invitation_list.id=invitation.id " +
            "where (invitation.start_date >= :startDate AND end_date <= :endDate)"

    )
    List<InvitationList> findInvitationListByDate( LocalDate startDate,LocalDate endDate);
    @Query("SELECT * FROM invitation_list ORDER BY createDate DESC")
    List<InvitationList> findAllOrderedByCreateDateDesc();
}
