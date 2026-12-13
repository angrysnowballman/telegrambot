package com.betbot.services;

import com.betbot.model.PaymentSession;
import com.betbot.model.enums.PaymentType;
import com.betbot.model.repository.PaymentSessionRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class PaymentSessionService {
    private final PaymentSessionRepository paymentSessionRepository;

    public PaymentSessionService(PaymentSessionRepository paymentSessionRepository) {
        this.paymentSessionRepository = paymentSessionRepository;
    }

    private PaymentSession getOrCreateUserSession(Long chatId) {
        Optional<PaymentSession> userSession = paymentSessionRepository.findByChatIdAndIsSuccessFalse(chatId);
        return userSession.orElseGet(() -> {
            PaymentSession newSession = new PaymentSession();
            newSession.setChatId(chatId);
            return paymentSessionRepository.save(newSession);
        });
    }

    public void setAmountRub(Long chatId, int price) {
        PaymentSession paymentSession = getOrCreateUserSession(chatId);
        paymentSession.setAmountRub(price);
        paymentSessionRepository.save(paymentSession);
    }
    public int getAmountRub(Long chatId) {
        return getOrCreateUserSession(chatId).getAmountRub();
    }

    public void setIsSuccess(Long chatId) {
        PaymentSession paymentSession = getOrCreateUserSession(chatId);
        paymentSession.setSuccess(true);
        paymentSessionRepository.save(paymentSession);
    }

    public boolean getIsSuccess(Long chatId) {
        return getOrCreateUserSession(chatId).isSuccess();
    }

    public void setCryptoCurrency(Long chatId, String currency) {
        PaymentSession paymentSession = getOrCreateUserSession(chatId);
        paymentSession.setCurrency(currency);
        paymentSessionRepository.save(paymentSession);
    }

    public String getCryptoCurrency(Long chatId) {
        return getOrCreateUserSession(chatId).getCurrency();
    }

    public void setPaymentType(
            Long chatId,
            PaymentType paymentType
    ) {
        PaymentSession paymentSession = getOrCreateUserSession(chatId);
        paymentSession.setPaymentType(paymentType);
        paymentSessionRepository.save(paymentSession);
    }

    public PaymentType getPaymentType(Long chatId) {
        return getOrCreateUserSession(chatId).getPaymentType();
    }
}
