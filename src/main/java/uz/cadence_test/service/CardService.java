package uz.cadence_test.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.cadence_test.domain.Card;
import uz.cadence_test.dto.OutboundTransactionHoldEmbedded;
import uz.cadence_test.dto.TransactionItemDto;
import uz.cadence_test.repository.CardRepository;

@Slf4j
@Service
@Transactional(timeout = 20)
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;

    public void withdraw(TransactionItemDto item) {
        Card card = cardRepository.findAndLockById(item.getCardId())
                .orElseThrow(() -> new IllegalArgumentException("Card not found id: " + item.getCardId()));

        OutboundTransactionHoldEmbedded holdEmbedded = new OutboundTransactionHoldEmbedded();
        holdEmbedded.setCardId(item.getCardId());
        holdEmbedded.setAmount(item.getAmount());
        holdEmbedded.setBillId(item.getBillId());
        holdEmbedded.setCreateDateTime(item.getCreateDateTime());

        card.getOutboundTransactionHold().put(String.join("_", item.getBillId(), item.getCardId()), holdEmbedded);
        card.setOutboundBalance(card.getOutboundBalance() + item.getAmount());
        cardRepository.save(card);
    }

    public void withdrawReverse(TransactionItemDto item) {
        Card card = cardRepository.findAndLockById(item.getCardId())
                .orElseThrow(() -> new IllegalArgumentException("Card not found id: " + item.getCardId()));

        card.getOutboundTransactionHold().remove(String.join("_", item.getBillId(), item.getCardId()));
        card.setOutboundBalance(card.getOutboundBalance() - item.getAmount());
        cardRepository.save(card);
    }
}

