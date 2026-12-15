// Decimal strings travel to BigDecimal without a JavaScript floating-point conversion.
export function paymentPayload(form) {
  return { memberId: Number(form.memberId), amount: form.amount === '' ? null : String(form.amount), paymentDate: form.paymentDate || null, paymentMethod: form.paymentMethod, status: form.status };
}
export function requestForPayload(previous, payload, uuid = () => crypto.randomUUID()) {
  const signature = JSON.stringify(payload);
  return previous?.signature === signature ? previous : { signature, key: uuid() };
}
export function subscriptionLabel(status) { return status === 'PendingPayment' ? 'Awaiting payment confirmation' : status; }
