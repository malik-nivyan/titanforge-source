package com.titanforge.gym.payment;
import java.math.BigDecimal;
/** Future server-only adapter contract. Deliberately no implementation, bean or public callback. */
public interface PaymentProvider {
    record Initiation(String merchantReference,String providerReference,String checkoutUrl) {}
    enum Status { PENDING, SUCCEEDED, FAILED, CANCELLED }
    record VerifiedStatus(String merchantReference,String providerReference,BigDecimal amount,String currency,Status status) {}
    Initiation initiate(String merchantReference,BigDecimal amount,String currency,String idempotencyKey);
    VerifiedStatus verify(String providerReference);
    // An adapter must authenticate raw webhook bytes before returning a verified result.
    VerifiedStatus verifyWebhook(byte[] rawBody,java.util.Map<String,String> headers);
}
