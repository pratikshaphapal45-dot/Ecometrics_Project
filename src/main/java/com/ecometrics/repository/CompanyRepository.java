
package com.ecometrics.repository;

import com.ecometrics.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Integer> {

    boolean existsByEmail(String email);

}
