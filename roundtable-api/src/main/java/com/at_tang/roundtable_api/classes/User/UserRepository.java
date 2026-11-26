package at_tang.stringlight_api.classes.User;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


public interface UserRepository extends JpaRepository<User, Long>{


    Optional<User> findByEmail(String email);

    Optional<User> findByUserId(Long userId);


}
