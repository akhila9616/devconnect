package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.controller.FilmEntryController;
import edu.sst.filmfestivalsubmissionportal.controller.FilmmakerProfileController;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.exception.DuplicateEmailException;
import edu.sst.filmfestivalsubmissionportal.exception.ResourceNotFoundException;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {FilmmakerProfileController.class, FilmEntryController.class})
class FilmFestivalApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FilmmakerProfileService profileService;

    @MockitoBean
    private FilmEntryService filmEntryService;

    @Test
    void createProfileReturns201() throws Exception {
        FilmmakerProfileResponse response = new FilmmakerProfileResponse(
                1L, "Mira Sen", "mira@example.test", "Independent documentary filmmaker",
                List.of("documentary")
        );
        when(profileService.create(any(FilmmakerProfileCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Mira Sen",
                                  "email": "mira@example.test",
                                  "bio": "Independent documentary filmmaker",
                                  "tags": ["documentary"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mira Sen"))
                .andExpect(jsonPath("$.email").value("mira@example.test"))
                .andExpect(jsonPath("$.tags[0]").value("documentary"));
    }

    @Test
    void createProfileRejectsInvalidEmailWith400() throws Exception {
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bad Email",
                                  "email": "not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createProfileReturns409OnDuplicateEmail() throws Exception {
        when(profileService.create(any(FilmmakerProfileCreateRequest.class)))
                .thenThrow(new DuplicateEmailException("Email already exists."));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Mira Sen",
                                  "email": "mira@example.test"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void patchDistinguishesOmittedFromExplicitNull() throws Exception {
        FilmmakerProfileResponse response = new FilmmakerProfileResponse(
                1L, "Mira Sen", "mira@example.test", "",
                List.of("documentary")
        );
        when(profileService.patch(eq(1L), any(FilmmakerProfilePatchRequest.class))).thenReturn(response);

        mockMvc.perform(patch("/api/profiles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bio\": null}"))
                .andExpect(status().isOk());

        ArgumentCaptor<FilmmakerProfilePatchRequest> captor =
                ArgumentCaptor.forClass(FilmmakerProfilePatchRequest.class);
        verify(profileService).patch(eq(1L), captor.capture());

        FilmmakerProfilePatchRequest captured = captor.getValue();
        assertThat(captured.isBioProvided()).isTrue();
        assertThat(captured.getBio()).isNull();
        assertThat(captured.isNameProvided()).isFalse();
        assertThat(captured.isEmailProvided()).isFalse();
        assertThat(captured.isTagsProvided()).isFalse();
    }

    @Test
    void createAndRetrieveListingByOwnerReturnsExpectedStatusAndDto() throws Exception {
        FilmEntryResponse film = new FilmEntryResponse(
                10L, "Night Market", "Short documentary about an evening market",
                List.of("short-film"), 1L, "Mira Sen"
        );
        when(filmEntryService.create(any(FilmEntryCreateRequest.class))).thenReturn(film);
        when(filmEntryService.findByOwnerId(1L)).thenReturn(List.of(film));
        when(filmEntryService.searchByTag("short-film")).thenReturn(List.of(film));

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Night Market",
                                  "synopsis": "Short documentary about an evening market",
                                  "tags": ["short-film"],
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Night Market"))
                .andExpect(jsonPath("$.ownerId").value(1));

        mockMvc.perform(get("/api/listings/by-owner/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ownerName").value("Mira Sen"));

        mockMvc.perform(get("/api/listings/search").param("tag", "short-film"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));
    }

    @Test
    void missingListingReturns404() throws Exception {
        when(filmEntryService.findById(999L))
                .thenThrow(new ResourceNotFoundException("Film listing not found with id: 999"));

        mockMvc.perform(get("/api/listings/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void emptySearchReturnsEmptyArrayWith200() throws Exception {
        when(profileService.searchByTag("silent")).thenReturn(List.of());

        mockMvc.perform(get("/api/profiles/search").param("tag", "silent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
