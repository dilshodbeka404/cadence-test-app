package uz.cadence_test.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.cadence_test.domain.Bill;

public interface BillRepository extends JpaRepository<Bill, String>, BillRepositoryCustom {
}
