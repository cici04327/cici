    package travel.domain;

    import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
    import com.fasterxml.jackson.databind.annotation.JsonSerialize;
    import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
    import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
    import lombok.Builder;
    import lombok.Data;
    import org.springframework.data.annotation.Id;
    import org.springframework.data.relational.core.mapping.Column;
    import org.springframework.data.relational.core.mapping.Table;
    import lombok.AllArgsConstructor;
    import lombok.AccessLevel;
    import java.time.LocalDate;
    import lombok.NoArgsConstructor;
    @Data
    @Builder

    @NoArgsConstructor
    @AllArgsConstructor(access = AccessLevel.PUBLIC)
    @Table(name = "invitation")
    public class Invitation {
        @Id
        private String id;
        private String title;
        private String description;
        @JsonSerialize(using = LocalDateSerializer.class)
        @JsonDeserialize(using = LocalDateDeserializer.class)
        @Column("start_Date")
        private LocalDate startDate;
        @JsonSerialize(using = LocalDateSerializer.class)
        @JsonDeserialize(using = LocalDateDeserializer.class)
        @Column("end_Date")
        private LocalDate endDate;
        private int number;
        private String user;
        @JsonSerialize(using = LocalDateSerializer.class)
        @JsonDeserialize(using = LocalDateDeserializer.class)
        private LocalDate deadline;
        private String percent;
        private int registered;
        private  String attachment;

        private String creator;
        private int expense;
    }