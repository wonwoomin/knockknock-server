package AISL.KNOCK_KNOCK.repository;

import AISL.KNOCK_KNOCK.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;


public interface UserRepository extends JpaRepository<User, Integer> {
}
