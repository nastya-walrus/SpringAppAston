package org.springappaston.user.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springappaston.user.UserServiceApplication;
import org.springappaston.user.dto.UserDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = UserServiceApplication.class)
@AutoConfigureMockMvc
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:15")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test")
                    .withReuse(true);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        if (!postgres.isRunning()) {
            postgres.start();
        }
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }


    private int createUserAndGetId(UserDto userDTO) throws Exception {
        MvcResult result = mockMvc.perform(post("/user/createUser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        JsonNode node = objectMapper.readTree(body);
        return node.path("id").asInt();
    }

    private int createUser(String name, String email, int age) throws Exception {
        return createUserAndGetId(new UserDto(0, name, email, age));
    }


    @Test
    void createUser_shouldReturn201_andContainHateoasLinks() throws Exception {
        UserDto userDTO = new UserDto(0, "Саша", "sasha@mail.ru", 25);

        mockMvc.perform(post("/user/createUser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$.name").value("Саша"))
                .andExpect(jsonPath("$.email").value("sasha@mail.ru"))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.update-user.href").exists())
                .andExpect(jsonPath("$._links.delete-user.href").exists());
    }

    @Test
    void getUser_shouldReturnUserDTO_withHateoasLinks() throws Exception {
        int id = createUser("Костя", "kostya@mail.ru", 25);

        mockMvc.perform(get("/user/getUser/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$.name").value("Костя"))
                .andExpect(jsonPath("$.email").value("kostya@mail.ru"))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.all-users.href").exists());
    }

    @Test
    void getAllUsers_shouldReturnEmbeddedList_withLinks() throws Exception {
        int a = createUser("Alice", "alice@test.com", 28);
        int b = createUser("Bob", "bob@test.com", 30);

        mockMvc.perform(get("/user/getAllUsers"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$._embedded").exists())
                .andExpect(jsonPath("$._embedded.*").isNotEmpty())
                .andExpect(jsonPath("$._embedded.*[0].id").exists())
                .andExpect(jsonPath("$._embedded.*[0].name").exists())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    void updateUser_shouldReturn200_andUpdatedContent() throws Exception {
        int id = createUser("Костя", "kostya@mail.ru", 25);

        UserDto updated = new UserDto(id, "Константин", "konstantine@mail.ru", 30);

        mockMvc.perform(put("/user/updateUser/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaTypes.HAL_JSON))
                .andExpect(jsonPath("$.name").value("Константин"))
                .andExpect(jsonPath("$.email").value("konstantine@mail.ru"))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.delete-user.href").exists());
    }

    @Test
    void deleteUser_shouldReturn204_and_then404OnFetch() throws Exception {
        int id = createUser("Константин", "konstantine@mail.ru", 30);

        mockMvc.perform(delete("/user/deleteUser/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/user/getUser/{id}", id))
                .andExpect(status().isNotFound());
    }


    @Test
    void createUser_invalidData_shouldReturn400() throws Exception {
        UserDto invalid = new UserDto(0, "", "not-an-email", -5);

        mockMvc.perform(post("/user/createUser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUser_nonExistent_shouldReturn404() throws Exception {
        mockMvc.perform(get("/user/getUser/{id}", 99999))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateUser_nonExistent_shouldReturn404() throws Exception {
        UserDto update = new UserDto(99999, "NoOne", "noone@test.com", 40);

        mockMvc.perform(put("/user/updateUser/{id}", 99999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUser_nonExistent_shouldReturn404() throws Exception {
        mockMvc.perform(delete("/user/deleteUser/{id}", 99999))
                .andExpect(status().isNotFound());
    }
}
