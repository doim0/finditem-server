package kr.hs.dgsw.finditemserver;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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

        MockMultipartFile data = new MockMultipartFile(
                "data",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                """
                        {
                          "title": "테스트 분실물",
                          "description": "통합 테스트로 등록한 분실물입니다.",
                          "lostLocation": "도서관",
                          "lostAt": "2026-05-28"
                        }
                        """.getBytes()
        );

        mockMvc.perform(multipart("/lost-items")
                        .file(data)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("테스트 분실물"))
                .andExpect(jsonPath("$.imageUrl").doesNotExist())
                .andExpect(jsonPath("$.imageHash").doesNotExist())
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
        MockMultipartFile data = new MockMultipartFile(
                "data",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                """
                        {
                          "title": "인증 없는 등록",
                          "description": "인증 없이 등록하면 실패해야 합니다.",
                          "foundLocation": "본관",
                          "storageLocation": "교무실",
                          "foundAt": "2026-05-28"
                        }
                        """.getBytes()
        );

        mockMvc.perform(multipart("/found-items")
                        .file(data))
                .andExpect(status().isForbidden());
    }

    @Test
    void canCreateWithImageAndSearchSimilarImage() throws Exception {
        String loginResponse = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "manager@finditem.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        String accessToken = extractJsonString(loginResponse, "accessToken");

        MockMultipartFile data = new MockMultipartFile(
                "data",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                """
                        {
                          "title": "이미지 검색용 빨간 지갑",
                          "description": "이미지 유사도 검색 테스트 데이터입니다.",
                          "foundLocation": "도서관",
                          "storageLocation": "교무실",
                          "foundAt": "2026-05-28"
                        }
                        """.getBytes()
        );
        MockMultipartFile image = new MockMultipartFile("image", "wallet.png", "image/png", redImageBytes());

        mockMvc.perform(multipart("/found-items")
                        .file(data)
                        .file(image)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imageHash").isString())
                .andExpect(jsonPath("$.imageUrl").isString());

        MockMultipartFile queryImage = new MockMultipartFile("image", "query.png", "image/png", redImageBytes());
        mockMvc.perform(multipart("/lost-items/image-search")
                        .file(queryImage)
                        .param("maxDistance", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].distance").value(0))
                .andExpect(jsonPath("$[0].item.title").value("이미지 검색용 빨간 지갑"));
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

    private byte[] redImageBytes() throws Exception {
        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(Color.RED);
        graphics.fillRect(0, 0, 32, 32);
        graphics.dispose();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", outputStream);
        return outputStream.toByteArray();
    }
}
