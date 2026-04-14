package AlexandreS.authentication.repository;

import AlexandreS.authentication.dto.UsersResponseDTO;
import AlexandreS.authentication.entitys.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository< UserEntity,Long> {
    boolean existsByEmail(String email);

    Optional<UserEntity> findByEmail(String email);

}
