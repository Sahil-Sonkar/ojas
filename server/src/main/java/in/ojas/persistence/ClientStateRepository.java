package in.ojas.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ClientStateRepository extends JpaRepository<ClientStateEntity, UUID> {
}
