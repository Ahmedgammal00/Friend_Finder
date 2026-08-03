package com.friendfinder;

import com.friendfinder.activity.repository.ActivityLogRepository;
import com.friendfinder.auth.service.PasswordResetNotificationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FriendFinderApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @MockBean
    private PasswordResetNotificationService passwordResetNotificationService;

    @Test
    void contextLoads() {
    }

    @Test
    void healthEndpointIsPublicAndReportsUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));
    }

    @Test
    void socialFlowSupportsFriendsPostsNotificationsAndMessages() throws Exception {
        AuthenticatedUser alice = register("alice-flow", "alice-flow@example.com", "Alice Flow");
        AuthenticatedUser bob = register("bob-flow", "bob-flow@example.com", "Bob Flow");

        long requestId = objectMapper.readTree(mockMvc.perform(post("/api/v1/friend-requests")
                        .header("Authorization", bearer(alice.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"receiverId\":" + bob.id() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andReturn().getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", bearer(bob.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].type", hasItem("FRIEND_REQUEST")));

        mockMvc.perform(post("/api/v1/friend-requests/{requestId}/accept", requestId)
                        .header("Authorization", bearer(bob.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ACCEPTED")));

        mockMvc.perform(get("/api/v1/friends")
                        .header("Authorization", bearer(alice.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].friend.username", is("bob-flow")));

        long postId = objectMapper.readTree(mockMvc.perform(post("/api/v1/posts")
                        .header("Authorization", bearer(alice.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"caption\":\"A tested post\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/v1/posts/{postId}/like", postId)
                        .header("Authorization", bearer(bob.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.likedByCurrentUser", is(true)));

        mockMvc.perform(post("/api/v1/posts/{postId}/comments", postId)
                        .header("Authorization", bearer(bob.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Nice post\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", is("Nice post")));

        mockMvc.perform(post("/api/v1/messages/{receiverId}", bob.id())
                        .header("Authorization", bearer(alice.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Hello from the integration test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", is("Hello from the integration test")));

        mockMvc.perform(get("/api/v1/messages/thread/{otherUserId}", alice.id())
                        .header("Authorization", bearer(bob.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].senderUsername", is("alice-flow")));

        mockMvc.perform(patch("/api/v1/posts/{postId}", postId)
                        .header("Authorization", bearer(alice.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"caption\":\"Edited tested post\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.caption", is("Edited tested post")));

        mockMvc.perform(delete("/api/v1/posts/{postId}", postId)
                        .header("Authorization", bearer(alice.token())))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", bearer(alice.token())))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", bearer(alice.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].type", hasItem("FRIEND_ACCEPTED")))
                .andExpect(jsonPath("$.content[*].type", hasItem("POST_LIKE")))
                .andExpect(jsonPath("$.content[*].type", hasItem("POST_COMMENT")));

        assertThat(activityLogRepository.count()).isGreaterThan(0);
    }

    @Test
    void uploadRejectsUnsupportedContentTypes() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "payload.txt", MediaType.TEXT_PLAIN_VALUE, "not an image".getBytes()
        );

        AuthenticatedUser user = register("upload-flow", "upload-flow@example.com", "Upload Flow");

        mockMvc.perform(multipart("/api/v1/media")
                        .file(file)
                        .param("type", "IMAGE")
                        .param("usageType", "POST")
                        .header("Authorization", bearer(user.token())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Only image and video files are supported")));
    }

    @Test
    void passwordResetChangesPasswordAndConsumesToken() throws Exception {
        register("reset-flow", "reset-flow@example.com", "Reset Flow");

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"reset-flow@example.com\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message", is("If an account exists for this email, a password reset link has been sent.")));

        ArgumentCaptor<String> tokenCaptor = ArgumentCaptor.forClass(String.class);
        verify(passwordResetNotificationService).send(any(), tokenCaptor.capture());

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + tokenCaptor.getValue() + "\",\"password\":\"NewPassword123!\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"reset-flow@example.com\",\"password\":\"NewPassword123!\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + tokenCaptor.getValue() + "\",\"password\":\"AnotherPassword123!\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Reset link is invalid or expired")));
    }

    private AuthenticatedUser register(String username, String email, String fullName) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"email\":\"" + email
                                + "\",\"password\":\"Password123!\",\"fullName\":\"" + fullName + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return new AuthenticatedUser(body.get("user").get("id").asLong(), body.get("token").asText());
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private record AuthenticatedUser(long id, String token) {
    }
}
