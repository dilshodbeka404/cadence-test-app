package uz.cadence_test.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import uz.cadence_test.domain.Bill;

import java.util.Objects;
import java.util.Optional;

@Repository
public class BillRepositoryImpl implements BillRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Optional<Bill> findBillByIdAndLock(String billId) {
        Bill bill = entityManager.find(Bill.class, billId);
        if (Objects.isNull(bill)) {
            return Optional.empty();
        }
        entityManager.lock(bill, LockModeType.PESSIMISTIC_WRITE);
        return Optional.of(bill);
    }
}
