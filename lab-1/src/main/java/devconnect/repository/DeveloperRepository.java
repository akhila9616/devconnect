package devconnect.repository;

import devconnect.entity.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    Optional<Developer> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s) = LOWER(:skill)")
    List<Developer> findDistinctBySkill(@Param("skill") String skill);
}
