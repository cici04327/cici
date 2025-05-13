package travel.tests.config;

import com.mysql.cj.jdbc.MysqlDataSource;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;


import javax.sql.DataSource;

@TestConfiguration
public class TestDatasourceConfig {
    @Bean
    @Profile("physical")
    DataSource physicalDataSource() {
        var datasource = new MysqlDataSource();
        datasource.setUrl("jdbc:mysql://localhost:3306/travel-together");
        datasource.setUser("root");
        datasource.setPassword("root");
        return datasource;
    }
}
