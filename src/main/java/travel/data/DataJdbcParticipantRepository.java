package travel.data;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import travel.entity.Participant;

import java.util.List;

@Repository("djParticipantRepository")
public interface DataJdbcParticipantRepository extends CrudRepository<Participant, String> {
    @Override
    Participant save(Participant participant);

    @Override
    List<Participant> findAll();

    @Query("select * from participant where invitationId=:invitationId")
    List<Participant> findParticipantByInvitationId(@Param("invitationId") String invitationId);

    List<Participant> findByInvitationId(String invitationId);
    @Query("SELECT * FROM participant WHERE invitationId = :invitationId ORDER BY enroll_date DESC")
    List<Participant> findParticipantByInvitationIdOrderByEnrollDateDesc(@Param("invitationId") String invitationId);

    // 根据邀请函 ID 和用户名删除报名记录
        @Modifying
        @Query("DELETE FROM participant WHERE invitationId = :invitationId AND name = :name")
        void deleteParticipantByInvitationIdAndName(@Param("invitationId") String invitationId, @Param("name") String name);



}
