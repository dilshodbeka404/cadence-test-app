package uz.cadence_test.repository;

import uz.cadence_test.domain.Bill;

import java.util.Optional;

public interface BillRepositoryCustom {
    Optional<Bill> findBillByIdAndLock(String billId);
}
