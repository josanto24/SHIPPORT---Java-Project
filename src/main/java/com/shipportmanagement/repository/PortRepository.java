package com.shipportmanagement.repository;

import com.shipportmanagement.model.Port;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortRepository extends JpaRepository<Port, Long> {
    boolean existsByPortIdIgnoreCase(String portId);
    boolean existsByPortIdIgnoreCaseAndIdNot(String portId, Long id);
    boolean existsByPortCodeIgnoreCase(String portCode);
    boolean existsByPortCodeIgnoreCaseAndIdNot(String portCode, Long id);
}
