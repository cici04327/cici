package travel.data;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import travel.domain.InvitationDetail;

import java.time.LocalDate;
import java.util.List;

@Repository("djInvitationDetailRepository")
public interface DataJdbcInvitationDetailRepository extends CrudRepository<InvitationDetail,String> {
    @Modifying
    @Query("insert into invitation_detail(id, title, description, startDate, endDate, number, registered, deadline) values (:id, :title, :description, :startDate, :endDate, :number, :registered, :deadline)")
    void insertInvitationDetail(String id, String title, String description, LocalDate startDate, LocalDate endDate, int number, int registered, LocalDate deadline);
    @Modifying
    @Query("update invitation_detail set registered= :registered where id= :id")
    void updateInvitationDetailById(@Param("id") String id, @Param("registered") int registered);

    @Query("select * from invitation_detail where id= :id")
    List<InvitationDetail> findInvitationDetailById(String id);




}
