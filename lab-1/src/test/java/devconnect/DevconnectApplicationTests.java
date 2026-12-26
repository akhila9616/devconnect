package devconnect;

import devconnect.controller.DeveloperController;
import devconnect.controller.ProjectController;
import devconnect.dto.DeveloperCreateRequest;
import devconnect.dto.DeveloperPatchRequest;
import devconnect.dto.DeveloperResponse;
import devconnect.dto.ProjectCreateRequest;
import devconnect.dto.ProjectResponse;
import devconnect.service.DeveloperService;
import devconnect.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {DeveloperController.class, ProjectController.class})
class DevconnectApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeveloperService developerService;

    @MockitoBean
    private ProjectService projectService;

    @Test
    void createDeveloperReturns201() throws Exception {
        DeveloperResponse response = new DeveloperResponse(
                1L, "Ada Lovelace", "ada@devconnect.test", "Backend engineer",
                List.of("Java", "Spring Boot"), Instant.parse("2026-01-01T00:00:00Z")
        );
        when(developerService.create(any(DeveloperCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ada Lovelace",
                                  "email": "ada@devconnect.test",
                                  "bio": "Backend engineer",
                                  "skills": ["Java", "Spring Boot"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ada@devconnect.test"));
    }

    @Test
    void patchDeveloperReturns200() throws Exception {
        DeveloperResponse response = new DeveloperResponse(
                1L, "Ada Lovelace", "ada@devconnect.test", "Principal engineer",
                List.of("Java"), Instant.parse("2026-01-01T00:00:00Z")
        );
        when(developerService.patch(eq(1L), any(DeveloperPatchRequest.class))).thenReturn(response);

        mockMvc.perform(patch("/api/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bio\":\"Principal engineer\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Principal engineer"));
    }

    @Test
    void createAndFetchProjectByOwnerReturnsExpectedDto() throws Exception {
        ProjectResponse response = new ProjectResponse(
                10L, "CLI Hub", "Developer tools suite",
                List.of("Java"), 1L, "Ada Lovelace",
                Instant.parse("2026-01-01T00:00:00Z")
        );
        when(projectService.create(any(ProjectCreateRequest.class))).thenReturn(response);
        when(projectService.findByOwnerId(1L)).thenReturn(List.of(response));

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "CLI Hub",
                                  "description": "Developer tools suite",
                                  "skills": ["Java"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(1));

        mockMvc.perform(get("/api/projects/by-owner/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("CLI Hub"));
    }
}
