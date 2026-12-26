package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.BadRequestException;
import edu.sst.filmfestivalsubmissionportal.exception.DuplicateEmailException;
import edu.sst.filmfestivalsubmissionportal.exception.ResourceNotFoundException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FilmmakerProfileServiceTest {

    @Mock
    private FilmmakerProfileRepository profileRepository;

    @InjectMocks
    private FilmmakerProfileService service;

    private FilmmakerProfile sampleProfile(Long id, String name, String email) {
        FilmmakerProfile p = new FilmmakerProfile(name, email, "Independent documentary filmmaker", Set.of("documentary"));
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    @Test
    void createStoresNormalizedProfileAndReturnsDto() {
        FilmmakerProfileCreateRequest req = new FilmmakerProfileCreateRequest();
        req.setName("  Mira Sen  ");
        req.setEmail("  Mira@Example.Test ");
        req.setBio("Independent documentary filmmaker");
        req.setTags(Set.of("documentary"));

        when(profileRepository.findByEmailIgnoreCase("mira@example.test")).thenReturn(Optional.empty());
        when(profileRepository.save(any(FilmmakerProfile.class))).thenAnswer(inv -> {
            FilmmakerProfile saved = inv.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 1L);
            return saved;
        });

        FilmmakerProfileResponse res = service.create(req);

        assertThat(res.id()).isEqualTo(1L);
        assertThat(res.name()).isEqualTo("Mira Sen");
        assertThat(res.email()).isEqualTo("mira@example.test");
        assertThat(res.tags()).containsExactly("documentary");
    }

    @Test
    void createThrows409OnDuplicateEmail() {
        FilmmakerProfileCreateRequest req = new FilmmakerProfileCreateRequest();
        req.setName("Duplicate Mira");
        req.setEmail("MIRA@example.test");

        when(profileRepository.findByEmailIgnoreCase("mira@example.test"))
                .thenReturn(Optional.of(sampleProfile(1L, "Mira Sen", "mira@example.test")));

        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    void findByIdThrows404WhenMissing() {
        when(profileRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void replaceUpdatesAllEditableFields() {
        FilmmakerProfile existing = sampleProfile(1L, "Mira Sen", "mira@example.test");
        when(profileRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(profileRepository.findByEmailIgnoreCase("mira.sen@example.test")).thenReturn(Optional.empty());
        when(profileRepository.save(existing)).thenReturn(existing);

        FilmmakerProfileReplaceRequest req = new FilmmakerProfileReplaceRequest();
        req.setName("Mira Sen-Roy");
        req.setEmail("mira.sen@example.test");
        req.setBio("Award-winning director");
        req.setTags(Set.of("documentary", "feature"));

        FilmmakerProfileResponse res = service.replace(1L, req);

        assertThat(res.name()).isEqualTo("Mira Sen-Roy");
        assertThat(res.email()).isEqualTo("mira.sen@example.test");
        assertThat(res.bio()).isEqualTo("Award-winning director");
        assertThat(res.tags()).containsExactlyInAnyOrder("documentary", "feature");
    }

    @Test
    void patchChangesOnlySuppliedFieldsAndPreservesOthers() {
        FilmmakerProfile existing = sampleProfile(1L, "Mira Sen", "mira@example.test");
        when(profileRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(profileRepository.save(existing)).thenReturn(existing);

        FilmmakerProfilePatchRequest req = new FilmmakerProfilePatchRequest();
        req.setBio("Updated filmmaker bio");

        FilmmakerProfileResponse res = service.patch(1L, req);

        assertThat(res.name()).isEqualTo("Mira Sen");
        assertThat(res.email()).isEqualTo("mira@example.test");
        assertThat(res.bio()).isEqualTo("Updated filmmaker bio");
        assertThat(res.tags()).containsExactly("documentary");
    }

    @Test
    void patchRejectsExplicitNullOnRequiredField() {
        FilmmakerProfile existing = sampleProfile(1L, "Mira Sen", "mira@example.test");
        when(profileRepository.findById(1L)).thenReturn(Optional.of(existing));

        FilmmakerProfilePatchRequest req = new FilmmakerProfilePatchRequest();
        req.setName(null);

        assertThatThrownBy(() -> service.patch(1L, req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("name cannot be null");
    }

    @Test
    void patchAllowsExplicitNullOnOptionalBio() {
        FilmmakerProfile existing = sampleProfile(1L, "Mira Sen", "mira@example.test");
        when(profileRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(profileRepository.save(existing)).thenReturn(existing);

        FilmmakerProfilePatchRequest req = new FilmmakerProfilePatchRequest();
        req.setBio(null);

        FilmmakerProfileResponse res = service.patch(1L, req);

        assertThat(res.bio()).isEmpty();
        assertThat(res.name()).isEqualTo("Mira Sen");
    }

    @Test
    void searchByTagReturnsEmptyListWhenNoMatches() {
        when(profileRepository.findDistinctByTag("noir")).thenReturn(List.of());
        assertThat(service.searchByTag("  noir ")).isEmpty();
    }

    @Test
    void searchByTagRejectsBlankParameter() {
        assertThatThrownBy(() -> service.searchByTag("   "))
                .isInstanceOf(BadRequestException.class);
    }
}
