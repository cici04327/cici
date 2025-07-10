package travel.data;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import travel.domain.Invitation;

import java.time.LocalDate;
import java.util.List;

@Repository("djInvitationRepository")
public interface DataJdbcInvitationRepository extends CrudRepository<Invitation, String> {
    //查询所有邀请函
    @Override
    List<Invitation> findAll();


    //根据name查询我的邀请函
    @Query("select * from invitation where user= :name")
    List<Invitation> findMyInvitationByName(String name);

    //查询所有未过期的邀请函
    @Modifying
    @Query("UPDATE invitation SET percent= :percent,registered= :registered WHERE id= :id")
    void updateInvitationById(@Param("id") String id, @Param("percent") String percent, @Param("registered") int registered);

    @Query("SELECT COUNT(*) > 0 FROM invitation WHERE user = :username AND " +
            "((start_date <= :endDate AND end_date >= :startDate))")
    boolean hasConflict(@Param("username") String username,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

    //插入邀请函
    @Modifying
    @Query("insert into invitation(id,title,description,start_date,end_date,number,user,deadline,percent,registered) values(:id,:title,:description,:startDate,:endDate,:number,:user,:deadline,:percent,:registered)")
    void insertInvitation(String id, String title, String description, LocalDate startDate, LocalDate endDate, int number, String user, LocalDate deadline, String percent, int registered);


   //@Override 是一个非常有用的注解，它帮助开发者确保方法的正确重写，防止方法签名错误。


    @Query("select invitation.id,title,description,start_date,end_date,number,user,deadline,percent,registered from invitation LEFT JOIN participant on invitation.id=participant.invitationId WHERE participant.name= :name")
    List<Invitation> findInvitationByParticipantName(@Param("name") String name);

    @Query("select * from invitation where invitation.id= :id")
    Invitation findInvitationById(@Param("id") String id);
    @Modifying
    @Query("UPDATE invitation SET attachment= :attachment WHERE id= :id")
    void updateInvitationAttachmentById(@Param("id") String id, String attachment);


    @Modifying
    @Query("DELETE FROM invitation WHERE title like CONCAT('%',:keyword,'%')")
    void deleteInvitationsByKeyword(@Param("keyword") String keyword);

    @Query("SELECT * FROM invitation WHERE deadline > :today OR registered < number")
    List<Invitation> findActiveInvitations(LocalDate today);
    List<Invitation> findByUser(String user);
    @Modifying
    @Query("UPDATE invitation SET deadline = :newDeadline WHERE id = :id")
    void updateInvitationDeadlineById(@Param("id") String id, @Param("newDeadline") LocalDate newDeadline);



}

















