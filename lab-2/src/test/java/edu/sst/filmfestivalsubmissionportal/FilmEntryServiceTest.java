package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.BadRequestException;
import edu.sst.filmfestivalsubmissionportal.exception.ResourceNotFoundException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;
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
class FilmEntryServiceTest {

    @Mock
    private FilmEntryRepository filmEntryRepository;

    @Mock
    private FilmmakerProfileRepository profileRepository;

    @InjectMocks
    private FilmEntryService service;

    private FilmmakerProfile owner(Long id) {
        FilmmakerProfile p = new FilmmakerProfile("Mira Sen", "mira@example.test", "Doc director", Set.of("documentary"));
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    private FilmEntry film(Long id, FilmmakerProfile owner) {
        FilmEntry f = new FilmEntry("Night Market", "Short documentary about an evening market", Set.of("short-film"), owner);
        ReflectionTestUtils.setField(f, "id", id);
        return f;
    }

    @Test
    void createLinksFilmToExistingOwner() {
        FilmmakerProfile mira = owner(1L);
        when(profileRepository.findById(1L)).thenReturn(Optional.of(mira));
        when(filmEntryRepository.save(any(FilmEntry.class))).thenAnswer(inv -> {
            FilmEntry saved = inv.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 10L);
            return saved;
        });

        FilmEntryCreateRequest req = new FilmEntryCreateRequest();
        req.setTitle("Night Market");
        req.setSynopsis("Short documentary about an evening market");
        req.setTags(Set.of("short-film"));
        req.setOwnerId(1L);

        FilmEntryResponse res = service.create(req);

        assertThat(res.id()).isEqualTo(10L);
        assertThat(res.ownerId()).isEqualTo(1L);
        assertThat(res.ownerName()).isEqualTo("Mira Sen");
        assertThat(res.tags()).containsExactly("short-film");
    }

    @Test
    void createThrows404ForMissingOwner() {
        when(profileRepository.findById(999L)).thenReturn(Optional.empty());

        FilmEntryCreateRequest req = new FilmEntryCreateRequest();
        req.setTitle("Lost Reel");
        req.setOwnerId(999L);

        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findByOwnerIdVerifiesOwnerExistsFirst() {
        when(profileRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> service.findByOwnerId(404L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findByOwnerIdReturnsOwnedFilms() {
        FilmmakerProfile mira = owner(1L);
        when(profileRepository.existsById(1L)).thenReturn(true);
        when(filmEntryRepository.findByOwner_Id(1L)).thenReturn(List.of(film(10L, mira)));

        List<FilmEntryResponse> res = service.findByOwnerId(1L);

        assertThat(res).hasSize(1);
        assertThat(res.getFirst().title()).isEqualTo("Night Market");
    }

    @Test
    void patchPreservesOmittedFieldsAndRejectsNullOwner() {
        FilmmakerProfile mira = owner(1L);
        FilmEntry existing = film(10L, mira);
        when(filmEntryRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(filmEntryRepository.save(existing)).thenReturn(existing);

        FilmEntryPatchRequest okPatch = new FilmEntryPatchRequest();
        okPatch.setTitle("Night Market: Director's Cut");

        FilmEntryResponse updated = service.patch(10L, okPatch);
        assertThat(updated.title()).isEqualTo("Night Market: Director's Cut");
        assertThat(updated.synopsis()).isEqualTo("Short documentary about an evening market");
        assertThat(updated.tags()).containsExactly("short-film");

        FilmEntryPatchRequest badPatch = new FilmEntryPatchRequest();
        badPatch.setOwnerId(null);

        assertThatThrownBy(() -> service.patch(10L, badPatch))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void searchByTagDelegatesNormalizedTag() {
        FilmmakerProfile mira = owner(1L);
        when(filmEntryRepository.findDistinctByTag("Short-Film")).thenReturn(List.of(film(10L, mira)));

        List<FilmEntryResponse> res = service.searchByTag("  Short-Film  ");
        assertThat(res).hasSize(1);
        assertThat(res.getFirst().title()).isEqualTo("Night Market");
    }
}
