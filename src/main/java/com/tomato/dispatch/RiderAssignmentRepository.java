package com.tomato.dispatch;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface RiderAssignmentRepository extends JpaRepository<RiderAssignment, UUID> {}
