
package com.ecometrics.repository;

import com.ecometrics.entity.ActivityRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRecordRepository
        extends JpaRepository<ActivityRecord, Integer> {

    List<ActivityRecord> findByCompanyId(Integer companyId);

}

