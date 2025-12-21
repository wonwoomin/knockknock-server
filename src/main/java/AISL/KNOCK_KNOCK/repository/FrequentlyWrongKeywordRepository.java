package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.FrequentlyWrongKeyword;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FrequentlyWrongKeywordRepository extends JpaRepository<FrequentlyWrongKeyword, Long> {

    Optional<FrequentlyWrongKeyword> findByUserIdAndKeywordId(Long userId, Long keywordId);
}
