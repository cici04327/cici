package travel.data;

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


}
