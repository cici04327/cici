package travel.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@Table("participant")
public class Participant {
    @Id
    private String id;
    @Column("invitationId")
    private String invitationId;
    private String name;

    private String enroll_date;
}
