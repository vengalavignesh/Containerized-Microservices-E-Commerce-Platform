package com.ecommerce.dispatch.repository;

import com.ecommerce.dispatch.entity.DispatchRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DispatchRecordRepository extends JpaRepository<DispatchRecord, Long> {
}
