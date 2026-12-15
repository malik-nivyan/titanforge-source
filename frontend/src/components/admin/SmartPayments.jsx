import { useCallback, useEffect, useRef, useState } from 'react';
import Pagination from './Pagination';
import useDebouncedValue from '../../hooks/useDebouncedValue';
import {saveCsv,captureReportContext} from '../../utils/reports';
import {useLocation} from 'react-router-dom';
import api from '../../api/axios';
import { apiErrorMessage } from '../../api/errors';
import { requestForPayload } from '../../utils/business';
import { money, balancePreview, localDate } from '../../utils/payments';
import { AdminHeader, FormHeading, TableLoading, LoadError, useConfirmation } from './AdminUI';
import SubscriptionPayments from './SubscriptionPayments';
import PaymentReceipt from './PaymentReceipt';
import '../../styles/payments.css';
import '../../styles/workflows.css';

export default function SmartPayments() {
  const location=useLocation();
  const [rows,setRows]=useState([]),[members,setMembers]=useState([]),[packages,setPackages]=useState([]);
  const [loading,setLoading]=useState(true),[loadError,setLoadError]=useState(''),[error,setError]=useState(''),[message,setMessage]=useState('');
  const [memberId,setMemberId]=useState(''),[packageId,setPackageId]=useState(''),[selected,setSelected]=useState(null),[history,setHistory]=useState([]),[audit,setAudit]=useState([]);
  const [filter,setFilter]=useState('All'),[query,setQuery]=useState(''),[busy,setBusy]=useState(false),[historyLoading,setHistoryLoading]=useState(false),[historyError,setHistoryError]=useState(false),[receipt,setReceipt]=useState(null);
  const [historyPage,setHistoryPage]=useState(0),[historyTotal,setHistoryTotal]=useState(0),[auditPage,setAuditPage]=useState(0),[auditTotal,setAuditTotal]=useState(0);
  const [mode,setMode]=useState('Full'),[amount,setAmount]=useState(''),[date,setDate]=useState(localDate),[method,setMethod]=useState('Cash'),[expected,setExpected]=useState(''),[verified,setVerified]=useState(false);
  const [page,setPage]=useState(0),[size,setSize]=useState(25),[total,setTotal]=useState(0),[memberSearch,setMemberSearch]=useState('');
  const search=useDebouncedValue(query),memberLookup=useDebouncedValue(memberSearch);
  const quoteRequest=useRef(null),payRequest=useRef(null),request=useRef(null),selection=useRef(0),inFlight=useRef(false);
  const {confirm,confirmation}=useConfirmation();
  useEffect(()=>{if(location.state?.renewalMemberId){setMemberId(String(location.state.renewalMemberId));setPackageId(String(location.state.renewalPackageId||""));}},[location.state]);
  const load=useCallback(async()=>{
    request.current?.abort();const controller=new AbortController();request.current=controller;
    setLoading(true);setLoadError('');
    try{const [o,p]=await Promise.all([api.get('/payment-obligations/page',{params:{status:filter,query:search,page,size},signal:controller.signal}),api.get('/payment-obligations/packages',{signal:controller.signal})]);if(controller.signal.aborted)return;setRows(o.data.content);setTotal(o.data.totalElements);if(o.data.totalPages>0&&page>=o.data.totalPages)setPage(o.data.totalPages-1);setPackages(p.data);}
    catch(e){if(!controller.signal.aborted)setLoadError(apiErrorMessage(e,'Could not load package payment data.'));}
    finally{if(!controller.signal.aborted)setLoading(false);}
  },[filter,search,page,size]);
  useEffect(()=>{load();return()=>{request.current?.abort();selection.current++;};},[load]);
  useEffect(()=>{const c=new AbortController();Promise.all([api.get('/members/page',{params:{query:memberLookup,page:0,size:25},signal:c.signal}),memberId?api.get('/members/'+memberId,{signal:c.signal}):Promise.resolve(null)]).then(([r,current])=>{if(c.signal.aborted)return;const options=r.data.content;if(current&&!options.some(m=>m.memberId===current.data.memberId))options.unshift(current.data);setMembers(options);}).catch(e=>{if(!c.signal.aborted)setError(apiErrorMessage(e,'Could not search members.'));});return()=>c.abort();},[memberLookup,memberId]);
  const choose=async row=>{
    const generation=++selection.current;setSelected(row);setHistoryPage(0);setAuditPage(0);setHistory([]);setAudit([]);setHistoryLoading(true);setHistoryError(false);setError('');setVerified(false);setMode('Full');setAmount('');setExpected(row.expectedDate||'');payRequest.current=null;
    try{const [o,h,a]=await Promise.all([api.get(`/payment-obligations/${row.obligationId}`),api.get(`/payment-obligations/${row.obligationId}/history/page`),api.get(`/payment-obligations/${row.obligationId}/audit/page`)]);if(selection.current!==generation)return;setSelected(o.data);setExpected(o.data.expectedDate||'');setHistory(h.data.content);setHistoryTotal(h.data.totalElements);setAudit(a.data.content);setAuditTotal(a.data.totalElements);}
    catch(e){if(selection.current===generation){setHistoryError(true);setError(apiErrorMessage(e,'Could not load this obligation.'));}}
    finally{if(selection.current===generation)setHistoryLoading(false);}
  };
  const moreHistory=async(type)=>{if(!selected||historyLoading)return;const generation=selection.current;setHistoryLoading(true);try{const next=(type==='history'?historyPage:auditPage)+1;const r=await api.get('/payment-obligations/'+selected.obligationId+'/'+type+'/page',{params:{page:next,size:25}});if(generation!==selection.current)return;if(type==='history'){setHistory(p=>[...p,...r.data.content]);setHistoryPage(next);}else{setAudit(p=>[...p,...r.data.content]);setAuditPage(next);}}catch(e){if(generation===selection.current)setError(apiErrorMessage(e,'Could not load more history.'));}finally{if(generation===selection.current)setHistoryLoading(false);}};
  const mutate=async operation=>{
    if(inFlight.current)return;inFlight.current=true;setBusy(true);setError('');setMessage('');
    try{await operation();}catch(e){setError(apiErrorMessage(e,'Payment action could not be completed. Refresh the balance and retry.'));}
    finally{inFlight.current=false;setBusy(false);}
  };
  const create=e=>{e.preventDefault();mutate(async()=>{
    const payload={memberId:Number(memberId),membershipId:Number(packageId)};quoteRequest.current=requestForPayload(quoteRequest.current,payload);
    const r=await api.post('/payment-obligations',payload,{headers:{'Idempotency-Key':quoteRequest.current.key}});
    await load();await choose(r.data);setMessage('Package quote saved. No payment has been recorded and no access has been activated.');
  });};
  const record=e=>{e.preventDefault();if(!selected)return;mutate(async()=>{
    const payload={memberId:selected.memberId,mode,amount:mode==='Full'?selected.remainingAmount:amount,paymentDate:date,paymentMethod:method,expectedDate:mode==='Partial'?expected:null,verified};
    payRequest.current=requestForPayload(payRequest.current,payload);
    await api.post(`/payment-obligations/${selected.obligationId}/instalments`,payload,{headers:{'Idempotency-Key':payRequest.current.key}});
    await load();await choose(selected);setMessage('Verified manual instalment recorded. Membership access has not been changed.');
  });};
  const trash=async payment=>{
    if(!(await confirm({title:payment.deleted?'Restore this receipt?':'Move this receipt to trash?',description:'The balance and collected revenue will change. Financial history remains. Existing membership access is not automatically revoked or activated.',action:payment.deleted?'Restore receipt':'Move to trash',danger:!payment.deleted})))return;
    mutate(async()=>{if(payment.deleted)await api.post(`/payments/${payment.paymentId}/restore`);else await api.delete(`/payments/${payment.paymentId}`);await load();await choose(selected);setMessage('Receipt and outstanding balance updated.');});
  };
  const preview=selected?balancePreview(selected.remainingAmount,mode==='Full'?selected.remainingAmount:amount):null;
  const pack=packages.find(p=>String(p.membershipId)===packageId);
  const visible=rows;
  return <div className="smart-payments">
    <AdminHeader title="Payments & balances" description="Package-priced obligations, verified manual instalments and clear outstanding balances." action={<button className="btn btn-ghost" disabled={busy||loading} onClick={async()=>{await load();if(selected)await choose(selected);}}>Refresh balances</button>}/>
    {error&&<div className="alert alert-error" role="alert">{error}</div>}{message&&<div className="alert alert-success" role="status">{message}</div>}
    <p className="payment-policy">Gym member dues · PKR · No live payment gateway. Record only funds already received. Financial status and membership access are separate.</p>
    {loading?<TableLoading label="Loading payment obligations"/>:loadError?<LoadError message={loadError} retry={load}/>:<>
      <form className="plate admin-editor" onSubmit={create}><FormHeading title="New package obligation" description="Prices come from the backend. An existing outstanding quote for this member/package is reused."/>{location.state?.renewalMemberId && String(memberId)===String(location.state.renewalMemberId) && <p className="forge-renewal-context">Renewal quote for gym member #{location.state.renewalMemberId}. Current exclusive expiry: {members.find(m=>m.memberId===location.state.renewalMemberId)?.expiresOn || "Requires staff review"}. Funds must be fully verified before a separate authorized activation. Do not consume unused current time.</p>}<fieldset disabled={busy}><div className="form-grid">
        <div className="field"><label htmlFor="quote-member-search">Search gym members</label><input id="quote-member-search" type="search" value={memberSearch} onChange={e=>setMemberSearch(e.target.value)} placeholder="Name, member ID, phone or email"/><small>Search before choosing. Showing up to 25 matches.</small></div><div className="field"><label htmlFor="quote-member">Member</label><select id="quote-member" required value={memberId} onChange={e=>{setMemberId(e.target.value);quoteRequest.current=null;}}><option value="">Select a member…</option>{members.map(m=><option key={m.memberId} value={m.memberId}>{m.firstName} {m.lastName} · #{m.memberId}</option>)}</select>{!members.length&&<small>No gym members available. Add a member first.</small>}</div>
        <div className="field"><label htmlFor="quote-package">Membership package</label><select id="quote-package" required value={packageId} onChange={e=>{setPackageId(e.target.value);quoteRequest.current=null;}}><option value="">Select a package…</option>{packages.map(p=><option key={p.membershipId} value={p.membershipId}>{p.name} · {p.durationMonths} months · {money(p.fee)}</option>)}</select>{!packages.length&&<small>No packages available. An administrator must add a package.</small>}</div>
        <div className="field"><label htmlFor="package-price">Package amount (PKR)</label><input id="package-price" readOnly value={pack?money(pack.fee):''}/><small>Current list price. Saving locks the server's agreed quote for this obligation.</small></div>
      </div><div className="actions-row"><button className="btn btn-primary" disabled={!memberId||!packageId}>Save package obligation</button></div></fieldset></form>
      <div className="payment-filters"><div className="field"><label htmlFor="balance-filter">Financial status</label><select id="balance-filter" value={filter} onChange={e=>{setFilter(e.target.value);setPage(0);}}>{['All','Unpaid','Partially paid','Fully paid','Outstanding','Upcoming','Overdue'].map(v=><option key={v}>{v}</option>)}</select></div><div className="field"><label htmlFor="balance-search">Find member or package</label><input id="balance-search" type="search" value={query} onChange={e=>{setQuery(e.target.value);setPage(0);}}/></div><span>{total} obligations</span><button className="btn btn-ghost" disabled={busy||loading||!!loadError} onClick={()=>mutate(async()=>{const context=captureReportContext();const r=await api.get("/business/reports/balances.csv",{params:{status:filter,query},responseType:"blob"});saveCsv(r.data,"balances",context);})}>Export filtered balances</button></div>
      <div className="table-wrap" tabIndex={0} role="region" aria-label="Outstanding obligations"><table className="data-table"><thead><tr><th>Member / package</th><th>Agreed</th><th>Received</th><th>Outstanding</th><th>Expected date</th><th>Financial / access status</th><th>Action</th></tr></thead><tbody>{visible.map(o=><tr key={o.obligationId} className={selected?.obligationId===o.obligationId?'selected':''}><td>{o.memberName}<small className="payment-secondary">#{o.obligationId} · {o.packageName} · {o.durationMonths} months</small></td><td>{money(o.agreedAmount)}</td><td>{money(o.receivedAmount)}</td><td>{money(o.remainingAmount)}</td><td>{o.expectedDate||'Not scheduled'}{o.overdue&&<span className="badge badge-pending">Overdue</span>}</td><td><span className={'badge '+(o.status==='Fully paid'?'badge-paid':'badge-pending')}>{o.status}</span><small className="payment-secondary">Access: {o.membershipStatus}</small></td><td><button className="btn btn-ghost btn-sm" disabled={busy} onClick={()=>choose(o)}>{o.status==='Fully paid'?'View history':'Add instalment'}</button></td></tr>)}</tbody></table>{!visible.length&&<p className="empty-state">No obligations match. Historical unallocated payments remain in the legacy history.</p>}</div>
    </>}
    <Pagination page={page} size={size} total={total} onPage={setPage} onSize={v=>{setSize(v);setPage(0);}} disabled={loading||busy}/>
    {selected&&<section className="plate admin-editor section-gap" aria-label="Selected payment obligation"><FormHeading title={selected.memberName+" · "+selected.packageName} description="Financial status and membership access are managed separately."/><dl className="payment-summary"><div><dt>Agreed amount</dt><dd>{money(selected.agreedAmount)}</dd></div><div><dt>Verified receipts</dt><dd>{money(selected.receivedAmount)}</dd></div><div><dt>Outstanding</dt><dd>{money(selected.remainingAmount)}</dd></div></dl>
      {historyLoading?<TableLoading label="Loading payment history"/>:historyError?<LoadError message="The latest balance and history could not be loaded." retry={()=>choose(selected)}/>:<>
        {selected.status!=='Fully paid'&&<form onSubmit={record}><fieldset disabled={busy||!!loadError}><legend className="payment-legend">Record verified manual payment</legend><div className="form-grid">
          <div className="field"><label htmlFor="instalment-mode">Payment mode</label><select id="instalment-mode" value={mode} onChange={e=>{setMode(e.target.value);setVerified(false);}}><option>Full</option><option>Partial</option></select></div>
          <div className="field"><label htmlFor="instalment-amount">Amount received (PKR)</label><input id="instalment-amount" required inputMode="decimal" readOnly={mode==='Full'} value={mode==='Full'?selected.remainingAmount:amount} onChange={e=>{if(/^\d*(?:\.\d{0,2})?$/.test(e.target.value))setAmount(e.target.value);}}/></div>
          <div className="field"><label htmlFor="instalment-method">Payment method</label><select id="instalment-method" value={method} onChange={e=>setMethod(e.target.value)}>{['Cash','Card','Bank Transfer','Mobile Wallet'].map(m=><option key={m}>{m}</option>)}</select></div>
          <div className="field"><label htmlFor="instalment-date">Payment date</label><input id="instalment-date" required type="date" max={localDate()} value={date} onChange={e=>setDate(e.target.value)}/></div>
          {mode==='Partial'&&<div className="field"><label htmlFor="remaining-date">Expected remaining payment date</label><input id="remaining-date" required type="date" min={localDate()} value={expected} onChange={e=>setExpected(e.target.value)}/></div>}
        </div><p aria-live="polite">Remaining after this payment: <strong>{preview===null?'Enter a valid amount within the balance':money(preview)}</strong></p><label className="payment-attestation"><input type="checkbox" required checked={verified} onChange={e=>setVerified(e.target.checked)}/> I verified these funds were actually received for this member and obligation.</label><div className="actions-row"><button className="btn btn-primary" disabled={!verified||preview===null}>{busy?'Recording…':mode==='Full'?'Record full payment':'Record partial payment'}</button></div></fieldset></form>}
        {selected.status!=='Fully paid'&&<form className="payment-due-editor" onSubmit={e=>{e.preventDefault();mutate(async()=>{await api.put(`/payment-obligations/${selected.obligationId}/due-date`,{expectedDate:expected});await load();await choose(selected);setMessage('Expected payment date updated.');});}}><div className="field"><label htmlFor="obligation-due">Expected payment date</label><input id="obligation-due" required type="date" min={localDate()} value={expected} onChange={e=>setExpected(e.target.value)} disabled={busy}/></div><button className="btn btn-ghost" disabled={busy}>Update due date</button></form>}
        <h3>Receipts & history</h3><div className="table-wrap" tabIndex={0} role="region" aria-label="Instalment history"><table className="data-table"><thead><tr><th>Reference / date</th><th>Amount / method</th><th>Status</th><th>Actions</th></tr></thead><tbody>{history.map(p=><tr key={p.paymentId}><td>{p.reference||`Legacy #${p.paymentId}`}<small className="payment-secondary">{p.paymentDate}</small></td><td>{money(p.amount)}<small className="payment-secondary">{p.paymentMethod} · {p.source}</small></td><td>{p.deleted?'Trashed':p.status==='Paid'?'Verified receipt':p.status}</td><td><div className="admin-row-actions"><button className="btn btn-ghost btn-sm" disabled={busy} onClick={()=>mutate(async()=>{const r=await api.get(`/payment-obligations/${selected.obligationId}/receipts/${p.paymentId}`);setReceipt(r.data);})}>Receipt</button>{p.source==='MANUAL'&&<button className="btn btn-ghost btn-sm" disabled={busy} onClick={()=>trash(p)}>{p.deleted?'Restore':'Trash'}</button>}</div></td></tr>)}</tbody></table>{!history.length&&<p className="empty-state">No verified funds received yet.</p>}</div>
        {history.length<historyTotal&&<button className="btn btn-ghost" onClick={()=>moreHistory('history')} disabled={historyLoading}>Load more receipts ({history.length} of {historyTotal})</button>}<details><summary>Financial audit history ({auditTotal})</summary><ul>{audit.map(a=><li key={a.auditId}>{a.eventType.replaceAll('_',' ')} · {a.actor} · {new Date(a.occurredAt).toLocaleString()}{a.expectedDate?' · Due '+a.expectedDate:''}</li>)}</ul>{audit.length<auditTotal&&<button className="btn btn-ghost" onClick={()=>moreHistory('audit')} disabled={historyLoading}>Load more audit entries ({audit.length} of {auditTotal})</button>}</details>
      </>}
    </section>}
    <details className="section-gap"><summary>Platform subscription receipts (separate member system)</summary><SubscriptionPayments/></details>
    {receipt&&<PaymentReceipt payment={receipt.payment} obligation={receipt.obligation} close={()=>setReceipt(null)}/>} {confirmation}
  </div>;
}
