package travel.tests;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Sql("classpath:s.sql")
@ActiveProfiles("physical")
public class  LoginApplicationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void register() throws Exception {
        String userJson = """
                {
                    "username": "testUser",
                    "password": "testPassword"
                }
                """;
        mockMvc.perform(post("/travel_together/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200  ))
                .andExpect(jsonPath("$.msg").value("注册成功"));

    }
}
