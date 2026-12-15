package com.titanforge.gym.config;

import com.titanforge.gym.model.Gym;
import com.titanforge.gym.model.Trainer;
import com.titanforge.gym.repository.GymRepository;
import com.titanforge.gym.repository.TrainerRepository;
import com.titanforge.gym.security.JwtAuthFilter;
import com.titanforge.gym.security.JwtUtil;
import com.titanforge.gym.security.RateLimitFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = com.titanforge.gym.controller.GymController.class, properties = {
        "app.jwt.secret=0123456789abcdef0123456789abcdef",
        "app.jwt.expiration-ms=60000",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration"
})
@Import({SecurityConfig.class, JwtAuthFilter.class, RateLimitFilter.class, JwtUtil.class})
class SecurityConfigTest {
    @Autowired private MockMvc mockMvc;
    @MockBean private GymRepository gymRepository;
    @MockBean private TrainerRepository trainerRepository;

    @Test
    void gymListingsArePublic() throws Exception {
        when(gymRepository.findAll()).thenReturn(List.of(Gym.builder().gymId(7).name("Titan Gym").city("Lahore").build()));

        mockMvc.perform(get("/api/gyms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Titan Gym"));
    }

    @Test
    void publicTrainerResponseOmitsPrivateContactFields() throws Exception {
        Trainer trainer = Trainer.builder().trainerId(4).firstName("Taylor").lastName("Lee")
                .specialization("Strength").email("private@example.invalid").phone("0000000000").build();
        when(trainerRepository.findByGymId(7)).thenReturn(List.of(trainer));

        mockMvc.perform(get("/api/gyms/7/trainers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Taylor"))
                .andExpect(jsonPath("$[0].specialization").value("Strength"))
                .andExpect(jsonPath("$[0].email").doesNotExist())
                .andExpect(jsonPath("$[0].phone").doesNotExist());
    }

    @Test
    void staffApiRejectsUnauthenticatedAndMemberPrincipals() throws Exception {
        mockMvc.perform(get("/api/members")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/members").with(user("member").authorities(() -> "ROLE_MEMBER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void corsAllowsOnlyConfiguredOrigin() throws Exception {
        mockMvc.perform(options("/api/gyms")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        mockMvc.perform(options("/api/gyms")
                        .header("Origin", "https://untrusted.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
