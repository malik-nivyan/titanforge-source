import { useEffect, useState } from 'react';
import api from '../../api/axios';
import { apiErrorMessage } from '../../api/errors';

// This ledger belongs to platform subscriptions, not the staff-managed member registry.
export default function SubscriptionPayments() {
  const [rows, setRows] = useState([]), [error, setError] = useState(''), [loading, setLoading] = useState(true);
  const [selected, setSelected] = useState(''), [reference, setReference] = useState(''), [method, setMethod] = useState('Cash');
  const [date, setDate] = useState(''), [attested, setAttested] = useState(false), [busy, setBusy] = useState(false), [message, setMessage] = useState('');
  const load = async () => { setLoading(true); setError(''); try { const r = await api.get('/staff/subscription-payments'); setRows(r.data); } catch (e) { setError(apiErrorMessage(e, 'Could not load subscription payment requests.')); } finally { setLoading(false); } };
  useEffect(() => { load(); }, []);
  const confirm = async e => {
    e.preventDefault(); if (busy || !attested) return; setBusy(true); setError(''); setMessage('');
    try { await api.post(`/staff/subscription-payments/${selected}/confirm`, { receiptReference: reference, paymentMethod: method, paymentDate: date }); setSelected(''); setReference(''); setAttested(false); await load(); setMessage('Receipt recorded. Membership benefits are active.'); }
    catch (e) { setError(apiErrorMessage(e, 'Could not confirm payment.')); } finally { setBusy(false); }
  };
  return <section className="plate panel section-gap" aria-labelledby="subscription-payments-heading">
    <h2 id="subscription-payments-heading">Platform subscription payments</h2>
    <p>Separate from gym member dues. Confirm only funds you have actually received outside TitanForge. This does not charge a card or transfer money.</p>
    {error && <p className="alert alert-error" role="alert">{error}</p>}{message && <p className="alert alert-success" role="status">{message}</p>}
    {loading ? <p role="status">Loading requests…</p> : <div className="table-wrap"><table className="data-table"><caption className="admin-visually-hidden">Platform subscription payment ledger</caption><thead><tr><th>Request</th><th>Platform member ID</th><th>Subscription</th><th>Quoted amount</th><th>Status</th><th>Receipt</th></tr></thead><tbody>{rows.map(p => <tr key={p.paymentId}><td>{p.paymentId}</td><td>{p.memberId}</td><td>{p.subscriptionId}</td><td>PKR {Number(p.amount).toLocaleString(undefined,{minimumFractionDigits:2})}</td><td>{p.status}</td><td>{p.receiptReference || 'Not confirmed'}</td></tr>)}</tbody></table>{!rows.length && <p className="empty-state">No subscription payment requests.</p>}</div>}
    <form onSubmit={confirm} className="admin-editor"><fieldset disabled={busy || loading}><legend>Confirm an externally received payment</legend><div className="form-grid">
      <div className="field"><label htmlFor="platform-payment">Pending request</label><select id="platform-payment" required value={selected} onChange={e => {setSelected(e.target.value);setAttested(false);}}><option value="">Choose a request…</option>{rows.filter(p=>p.status==='Pending').map(p=><option key={p.paymentId} value={p.paymentId}>#{p.paymentId} · Platform member {p.memberId} · PKR {p.amount}</option>)}</select></div>
      <div className="field"><label htmlFor="platform-receipt">Unique receipt reference</label><input id="platform-receipt" required maxLength={100} pattern={'[A-Za-z0-9][A-Za-z0-9._\\x2F\\x2D]*'} title="Use letters, digits, dots, underscores, slashes or hyphens." value={reference} onChange={e=>setReference(e.target.value)} /></div>
      <div className="field"><label htmlFor="platform-method">Payment method</label><select id="platform-method" value={method} onChange={e=>setMethod(e.target.value)}><option>Cash</option><option>Bank Transfer</option><option>Mobile Wallet</option><option>Card</option></select></div>
      <div className="field"><label htmlFor="platform-date">Date received</label><input id="platform-date" required type="date" value={date} onChange={e=>setDate(e.target.value)} /></div>
    </div><label><input type="checkbox" checked={attested} onChange={e=>setAttested(e.target.checked)} required /> I verified the full quoted amount was received and the receipt belongs to this request.</label><div className="actions-row"><button className="btn btn-primary" disabled={!selected || !attested}>{busy?'Confirming…':'Confirm received payment'}</button></div></fieldset></form>
  </section>;
}
