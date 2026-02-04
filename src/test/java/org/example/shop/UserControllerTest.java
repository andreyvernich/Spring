package org.example.shop;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.example.shop.entity.User;
import org.example.shop.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void testGetAllUsers_ShouldReturnUserSummaryView() throws Exception {

        User user = new User("BoJack Horseman", "bojack@yandex.ru");
        userRepository.save(user);

        MvcResult result = mockMvc.perform(get("/api/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].name").value("BoJack Horseman"))
                .andExpect(jsonPath("$[0].email").value("bojack@yandex.ru"))
                .andExpect(jsonPath("$[0].phone").doesNotExist()) // Should not include details
                .andExpect(jsonPath("$[0].orders").doesNotExist()) // Should not include orders
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertNotNull(response);
    }

    @Test
    void testGetUserById_ShouldReturnUserDetailsView() throws Exception {

        User user = new User("BoJack Horseman", "bojack@yandex.ru");
        user.setPhone("1234567890");
        User savedUser = userRepository.save(user);

        mockMvc.perform(get("/api/users/{id}", savedUser.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedUser.getId()))
                .andExpect(jsonPath("$.name").value("BoJack Horseman"))
                .andExpect(jsonPath("$.email").value("bojack@yandex.ru"))
                .andExpect(jsonPath("$.phone").value("1234567890"))
                .andExpect(jsonPath("$.orders").isArray());
    }

    @Test
    void testCreateUser_WithValidData_ShouldReturnCreated() throws Exception {

        User user = new User("BoJack Horseman", "bojack@yandex.ru");
        user.setPhone("0987654321");

        objectMapper.configure(SerializationFeature.WRAP_ROOT_VALUE, false);
        ObjectWriter ow = objectMapper.writer().withDefaultPrettyPrinter();
        String requestJson = ow.writeValueAsString(user);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("BoJack Horseman"))
                .andExpect(jsonPath("$.email").value("bojack@yandex.ru"));
    }

    @Test
    void testCreateUser_WithInvalidEmail_ShouldReturnBadRequest() throws Exception {

        User user = new User("BoJack Horseman", "invalid-email");

        String requestJson = objectMapper.writeValueAsString(user);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.email").value("Email should be valid"));
    }

    @Test
    void testUpdateUser_ShouldUpdateSuccessfully() throws Exception {

        User user = new User("BoJack Horseman", "bojack@yandex.ru");
        User savedUser = userRepository.save(user);

        User updatedUser = new User();
        updatedUser.setName("Tony Stark");
        updatedUser.setEmail("tonystark@yandex.ru");
        updatedUser.setPhone("5555555555");

        String requestJson = objectMapper.writeValueAsString(updatedUser);

        mockMvc.perform(put("/api/users/{id}", savedUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Tony Stark"))
                .andExpect(jsonPath("$.email").value("tonystark@yandex.ru"))
                .andExpect(jsonPath("$.phone").value("5555555555"));
    }

    @Test
    void testDeleteUser_ShouldReturnNoContent() throws Exception {

        User user = new User("BoJack Horseman", "bojack@yandex.ru");
        User savedUser = userRepository.save(user);

        mockMvc.perform(delete("/api/users/{id}", savedUser.getId()))
                .andExpect(status().isNoContent());

        assertTrue(userRepository.findById(savedUser.getId()).isEmpty());
    }
}
