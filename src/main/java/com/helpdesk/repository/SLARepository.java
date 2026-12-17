
package com.helpdesk.repository;

import com.helpdesk.model.SLAPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SLARepository extends JpaRepository<SLAPolicy, Long> {

    Optional<SLAPolicy> findByPriority(String priority);

    List<SLAPolicy> findByIsActiveTrue();
}
