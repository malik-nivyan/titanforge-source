import {useCallback,useEffect,useState} from 'react';
import api from '../api/axios';
import {apiErrorMessage} from '../api/errors';
import {AdminHeader} from '../components/admin/AdminUI';
import '../styles/workflows.css';
import '../styles/gym-tenancy.css';
import {MULTI_GYM_ENABLED} from '../utils/gymTenancy';
import EmailVerificationAdmin from '../components/admin/EmailVerificationAdmin';

function GymSelect({gyms,value,onChange,label}){return <label className="field"><span>{label}</span><select value={value??''} onChange={e=>onChange(e.target.value?Number(e.target.value):'')}><option value="">Select a gym</option>{gyms.map(g=><option key={g.gymId} value={g.gymId}>{g.name} · {g.city}</option>)}</select></label>}
export default function GymTenancy(){
 const [data,setData]=useState(null),[error,setError]=useState(''),[message,setMessage]=useState(''),[busy,setBusy]=useState(false),[retry,setRetry]=useState(0);
 const load=useCallback(()=>{setError('');api.get('/gym-tenancy/admin/options').then(r=>setData(r.data)).catch(e=>setError(apiErrorMessage(e,'Could not load gym ownership options.')));},[retry]);
 useEffect(()=>{if(MULTI_GYM_ENABLED)load();},[load]);
 const run=async fn=>{if(busy)return;setBusy(true);setError('');setMessage('');try{await fn();setMessage('Gym ownership saved.');await load();}catch(e){setError(apiErrorMessage(e,'Could not save gym ownership.'));}finally{setBusy(false);}};
 const updateStaff=(id,selected,gymId)=>{const ids=selected.includes(gymId)?selected.filter(x=>x!==gymId):[...selected,gymId];setData(d=>({...d,staff:d.staff.map(s=>s.loginId===id?{...s,gymIds:ids}:s)}));};
 if(!MULTI_GYM_ENABLED)return <div className="tf-tenancy-page"><AdminHeader title="Gym access & record ownership" description="Prepared for the Phase 6C migration."/><div className="alert" role="status">This setup becomes available after the reviewed Phase 6C migration is applied and multi-gym mode is enabled.</div></div>;
 if(!data&&!error)return <div role="status" className="admin-page-loading">Loading gym ownership setup…</div>;
 return <div className="tf-tenancy-page">
  <AdminHeader title="Gym access & record ownership" description="Connect existing records to a gym before staff access is enabled. Existing member IDs and financial histories stay in place."/>
  {error&&<div className="alert alert-error" role="alert">{error}<button className="btn btn-ghost btn-sm" onClick={()=>setRetry(x=>x+1)}>Retry</button></div>}
  {message&&<div className="alert alert-success" role="status">{message}</div>}
  {data&&<>
   <EmailVerificationAdmin/>
   <div className="alert" role="note">Unassigned legacy rows are hidden from gym staff once Phase 6C enforcement is activated. Review your business records before assigning ownership. Member IDs, membership terms and recorded receipts are retained.</div>
   <section className="section-gap tf-tenancy-panel"><h2>Staff gym access</h2><p>Each staff login can access only the selected gyms. If assigned more than one, that staff member chooses a workspace in the header.</p>{data.staff.map(s=><article className="tf-tenancy-row" key={s.loginId}><div><strong>{s.username}</strong><small>Login #{s.loginId}</small></div><div className="tf-tenancy-checks">{data.gyms.map(g=><label key={g.gymId}><input type="checkbox" checked={s.gymIds.includes(g.gymId)} disabled={busy} onChange={()=>updateStaff(s.loginId,s.gymIds,g.gymId)}/>{g.name}</label>)}</div><button className="btn btn-primary btn-sm" disabled={busy} onClick={()=>run(()=>api.put('/gym-tenancy/admin/staff/'+s.loginId,{gymIds:s.gymIds}))}>Save access</button></article>)}</section>
   <section className="section-gap tf-tenancy-panel"><h2>Existing gym member records</h2><p>Assign each existing record using your verified business files. A gym assignment does not change its payment history or current package.</p>{data.members.map(m=><article className="tf-tenancy-row" key={m.memberId}><div><strong>#{m.memberId} · {m.label}</strong><small>{m.email||'No email recorded'} · package #{m.membershipId??'—'}</small></div><GymSelect label="Owning gym" gyms={data.gyms} value={m.gymId} onChange={gymId=>setData(d=>({...d,members:d.members.map(x=>x.memberId===m.memberId?{...x,gymId}:x)}))}/><button className="btn btn-ghost btn-sm" disabled={busy||!m.gymId} onClick={()=>run(()=>api.put('/gym-tenancy/admin/members/'+m.memberId,{gymId:m.gymId}))}>Assign</button></article>)}</section>
   <section className="section-gap tf-tenancy-panel"><h2>Membership packages</h2><p>Packages are visible to staff only within the gym assigned here.</p>{data.packages.map(p=><article className="tf-tenancy-row" key={p.membershipId}><div><strong>Package #{p.membershipId} · {p.name}</strong></div><GymSelect label="Owning gym" gyms={data.gyms} value={p.gymId} onChange={gymId=>setData(d=>({...d,packages:d.packages.map(x=>x.membershipId===p.membershipId?{...x,gymId}:x)}))}/><button className="btn btn-ghost btn-sm" disabled={busy||!p.gymId} onClick={()=>run(()=>api.put('/gym-tenancy/admin/packages/'+p.membershipId,{gymId:p.gymId}))}>Assign</button></article>)}</section>
   <section className="section-gap tf-tenancy-panel"><h2>Trainers</h2><p>Trainer records are assigned to one gym. Existing trainer Gym IDs are shown for review.</p>{data.trainers.map(t=><article className="tf-tenancy-row" key={t.trainerId}><div><strong>Trainer #{t.trainerId} · {t.label}</strong></div><GymSelect label="Owning gym" gyms={data.gyms} value={t.gymId} onChange={gymId=>setData(d=>({...d,trainers:d.trainers.map(x=>x.trainerId===t.trainerId?{...x,gymId}:x)}))}/><button className="btn btn-ghost btn-sm" disabled={busy||!t.gymId} onClick={()=>run(()=>api.put('/gym-tenancy/admin/trainers/'+t.trainerId,{gymId:t.gymId}))}>Assign</button></article>)}</section>
  </>}
 </div>;
}
