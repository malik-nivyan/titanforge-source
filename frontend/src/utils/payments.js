// New financial API amounts are decimal strings. Avoid floating point even in previews.
export function cents(value) {
  if (!/^\d+(?:\.\d{1,2})?$/.test(String(value))) return null;
  const [whole, fraction = ''] = String(value).split('.');
  return BigInt(whole) * 100n + BigInt(fraction.padEnd(2, '0'));
}
export function money(value) {
  const amount = cents(value);
  if (amount === null) return 'PKR —';
  return `PKR ${(amount / 100n).toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')}.${(amount % 100n).toString().padStart(2, '0')}`;
}
export function balancePreview(balance, received) {
  const due = cents(balance), paid = cents(received);
  if (due === null || paid === null || paid <= 0n || paid > due) return null;
  const remaining = due - paid;
  return `${remaining / 100n}.${(remaining % 100n).toString().padStart(2, '0')}`;
}
export function localDate(date = new Date()) {
  return `${date.getFullYear()}-${String(date.getMonth()+1).padStart(2,'0')}-${String(date.getDate()).padStart(2,'0')}`;
}
export function matchesBalanceFilter(row, filter, today = localDate()) {
  if (filter === 'Outstanding') return cents(row.remainingAmount) > 0n;
  if (filter === 'Overdue') return row.overdue;
  if (filter === 'Upcoming') { const end = new Date(today+'T12:00:00'); end.setDate(end.getDate()+7); return cents(row.remainingAmount)>0n && row.expectedDate>=today && row.expectedDate<=localDate(end); }
  return filter === 'All' || row.status === filter;
}
