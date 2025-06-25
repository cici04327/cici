package travel.domain;

import com.obs.services.model.MultipartUploadListing;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("participant")
public class Participant {
    @Id
    private String id;

    @Column("invitationId")   // 字段名与数据库保持一致
    private String invitationId;

    private String name;

    @Column("enroll_Date")   // 这里和数据库字段名匹配
    private String enrollDate;



}
