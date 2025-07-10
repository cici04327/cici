package travel.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("user")
public class User {
    @Id
    private String id;
    private String username;
    private String password;
    @Column("phoneNumber")
    private String phoneNumber;
    private String email;
    private Integer age;
}
