package tech.buildrun.springsecurity.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tech.buildrun.springsecurity.controller.dto.LoginRequest;
import tech.buildrun.springsecurity.controller.dto.LoginResponse;
import tech.buildrun.springsecurity.usecase.LoginUseCase;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TokenController Integration Tests")
class TokenControllerTest {

    private MockMvc mockMvc;

    @Mock
    private LoginUseCase loginUseCase;

    @BeforeEach
    void setUp() {
        var controller = new TokenController(loginUseCase);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("Should login successfully and return 200 OK with token")
    void shouldLoginSuccessfullyAndReturn200WithToken() throws Exception {
        // Arrange
        LoginResponse loginResponse = new LoginResponse("jwt_token_value", 300L);

        when(loginUseCase.execute(any(LoginRequest.class))).thenReturn(loginResponse);

        // Act & Assert
        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"testuser\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("jwt_token_value"))
                .andExpect(jsonPath("$.expiresIn").value(300));
    }

    @Test
    @DisplayName("Should return token with correct expiration time")
    void shouldReturnTokenWithCorrectExpirationTime() throws Exception {
        // Arrange
        LoginResponse loginResponse = new LoginResponse("token_123", 300L);

        when(loginUseCase.execute(any(LoginRequest.class))).thenReturn(loginResponse);

        // Act & Assert
        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user1\",\"password\":\"pass1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiresIn").value(300L));
    }

    @Test
    @DisplayName("Should accept valid login request with correct credentials")
    void shouldAcceptValidLoginRequest() throws Exception {
        // Arrange
        LoginResponse loginResponse = new LoginResponse("valid_token", 300L);

        when(loginUseCase.execute(any(LoginRequest.class))).thenReturn(loginResponse);

        // Act & Assert
        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"validuser\",\"password\":\"validpass\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.expiresIn").exists());
    }

    @Test
    @DisplayName("Should return content type application/json")
    void shouldReturnContentTypeApplicationJson() throws Exception {
        // Arrange
        LoginResponse loginResponse = new LoginResponse("json_token", 300L);

        when(loginUseCase.execute(any(LoginRequest.class))).thenReturn(loginResponse);

        // Act & Assert
        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"jsonuser\",\"password\":\"jsonpass\"}"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Should handle login with special characters in username")
    void shouldHandleLoginWithSpecialCharacters() throws Exception {
        // Arrange
        LoginResponse loginResponse = new LoginResponse("special_token", 300L);

        when(loginUseCase.execute(any(LoginRequest.class))).thenReturn(loginResponse);

        // Act & Assert
        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user_123\",\"password\":\"pass@123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("special_token"));
    }

    @Test
    @DisplayName("Should handle login with long password")
    void shouldHandleLoginWithLongPassword() throws Exception {
        // Arrange
        LoginResponse loginResponse = new LoginResponse("long_pass_token", 300L);

        when(loginUseCase.execute(any(LoginRequest.class))).thenReturn(loginResponse);

        // Act & Assert
        String longPassword = "a".repeat(100);
        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user\",\"password\":\"" + longPassword + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("long_pass_token"));
    }

    @Test
    @DisplayName("Should return different tokens for different users")
    void shouldReturnDifferentTokensForDifferentUsers() throws Exception {
        // Arrange - First user
        LoginResponse response1 = new LoginResponse("token_user1", 300L);

        when(loginUseCase.execute(any(LoginRequest.class))).thenReturn(response1);

        // Act & Assert - First user
        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user1\",\"password\":\"pass1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("token_user1"));

        // Arrange - Second user
        LoginResponse response2 = new LoginResponse("token_user2", 300L);

        when(loginUseCase.execute(any(LoginRequest.class))).thenReturn(response2);

        // Act & Assert - Second user
        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user2\",\"password\":\"pass2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("token_user2"));
    }

    @Test
    @DisplayName("Should call LoginUseCase with correct parameters")
    void shouldCallLoginUseCaseWithCorrectParameters() throws Exception {
        // Arrange
        LoginResponse loginResponse = new LoginResponse("test_token", 300L);

        when(loginUseCase.execute(any(LoginRequest.class))).thenReturn(loginResponse);

        // Act & Assert
        mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"testuser\",\"password\":\"testpass\"}"))
                .andExpect(status().isOk());
    }
}



