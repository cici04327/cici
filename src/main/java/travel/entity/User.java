package travel.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Table("user")
public class User {
    @Id
    private String id;
    private String username;
    private String password;
    @Column("phoneNumber")
    private String phoneNumber;
    private String email;

}
