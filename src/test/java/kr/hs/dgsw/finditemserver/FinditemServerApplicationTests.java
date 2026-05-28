package kr.hs.dgsw.finditemserver;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FinditemServerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    void canLoginAndCreateLostItem() throws Exception {
        String loginResponse = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "demo@finditem.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.refreshToken").isString())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String accessToken = extractJsonString(loginResponse, "accessToken");

        mockMvc.perform(post("/lost-items")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "테스트 분실물",
                                  "description": "통합 테스트로 등록한 분실물입니다.",
                                  "imageUrl": "https://example.com/test.jpg",
                                  "lostLocation": "도서관",
                                  "lostAt": "2026-05-28"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("테스트 분실물"))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void canReadPublicItemLists() throws Exception {
        mockMvc.perform(get("/lost-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists());

        mockMvc.perform(get("/found-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists());
    }

    @Test
    void rejectsCreateWithoutAuthentication() throws Exception {
        mockMvc.perform(post("/found-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "인증 없는 등록",
                                  "description": "인증 없이 등록하면 실패해야 합니다.",
                                  "imageUrl": "https://example.com/test.jpg",
                                  "foundLocation": "본관",
                                  "storageLocation": "교무실",
                                  "foundAt": "2026-05-28"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    private String extractJsonString(String json, String fieldName) {
        String prefix = "\"" + fieldName + "\":\"";
        int start = json.indexOf(prefix);
        if (start < 0) {
            throw new IllegalArgumentException("JSON field not found: " + fieldName);
        }
        int valueStart = start + prefix.length();
        int valueEnd = json.indexOf('"', valueStart);
        return json.substring(valueStart, valueEnd);
    }
}
