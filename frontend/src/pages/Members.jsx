import { useEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";
import Enrollment from '../components/Enrollment';
import {useAuth} from "../context/AuthContext";
import {MULTI_GYM_ENABLED} from "../utils/gymTenancy";
import api from "../api/axios";
import { apiErrorMessage } from "../api/errors";
import {
  AdminHeader,
  TableTools,
  TableLoading,
  LoadError,
  FormHeading,
  useConfirmation,
} from "../components/admin/AdminUI";

import "../styles/workflows.css";
import Pagination from "../components/admin/Pagination";
import useDebouncedValue from "../hooks/useDebouncedValue";
const EMPTY = {
  memberId: "",
  firstName: "",
  lastName: "",
  gender: "Male",
  age: "",
  phone: "",
  email: "",
  joinDate: "",
  trainerId: "",
  status: "Active",
  membershipId: "",
};

const cleanName = (v) => v.replace(/[^A-Za-z ]/g, "");
const cleanDigits = (v) => v.replace(/[^0-9]/g, "");
const cleanPhone = (v) => v.replace(/[^0-9-]/g, "");

export default function Members() {
  const {user}=useAuth();
  const [members, setMembers] = useState([]);
  const [trainers, setTrainers] = useState([]);
  const [plans, setPlans] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [selectedId, setSelectedId] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState("");
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");
  const [linkResult,setLinkResult]=useState(null),[linkError,setLinkError]=useState(""),[linkBusy,setLinkBusy]=useState(false);
  const [query, setQuery] = useState("");
  const request = useRef(null);
  const [page,setPage]=useState(0),[size,setSize]=useState(25),[total,setTotal]=useState(0);
  const search=useDebouncedValue(query);
  const references=useRef(null);
  const { confirm, confirmation } = useConfirmation();

  const load = () => {
    request.current?.abort();
    const controller = new AbortController();
    request.current = controller;
    setLoading(true);
    setLoadError("");
    if(!references.current)references.current=Promise.all([api.get('/trainers'),api.get('/memberships')]).catch(e=>{references.current=null;throw e;});
    Promise.all([api.get('/members/page',{params:{query:search,page,size},signal:controller.signal}),references.current])
      .then(([m, [t, p]]) => {
        if (controller.signal.aborted) return;
        setMembers(m.data.content);
        setTotal(m.data.totalElements);
        if(m.data.totalPages>0&&page>=m.data.totalPages)setPage(m.data.totalPages-1);
        setTrainers(t.data);
        setPlans(p.data);
      })
      .catch((failure) => {
        if (!controller.signal.aborted)
          setLoadError(
            apiErrorMessage(failure, "Could not load members and their plans."),
          );
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
  };

  useEffect(() => {
    load();
    return () => request.current?.abort();
  }, [search,page,size]);

  const selectRow = (m) => {
    if (busy) return;
    setSelectedId(m.memberId);
    setForm({
      firstName: m.firstName,
      lastName: m.lastName,
      gender: m.gender || "Male",
      age: m.age ?? "",
      phone: m.phone || "",
      email: m.email || "",
      joinDate: m.joinDate || "",
      trainerId: m.trainerId ?? "",
      status: m.status || "Active",
      membershipId: m.membershipId ?? "",
    });
  };

  const resetForm = () => {
    setForm(EMPTY);
    setSelectedId(null);
    setError("");
    setMessage("");
  };

  const buildPayload = () => ({
    memberId: selectedId || (form.memberId ? Number(form.memberId) : null),
    firstName: form.firstName,
    lastName: form.lastName,
    gender: form.gender,
    age: form.age === "" ? null : Number(form.age),
    phone: form.phone,
    email: form.email,
    joinDate: form.joinDate || null,
    trainerId: form.trainerId === "" ? null : Number(form.trainerId),
    status: form.status,
    membershipId: form.membershipId === "" ? null : Number(form.membershipId),
  });

  const handleSave = async () => {
    if (busy) return;
    setError("");
    setMessage("");
    if (!form.trainerId || !form.membershipId) {
      setError("Pick a trainer and a plan for this member.");
      return;
    }
    setBusy(true);
    try {
      if (selectedId) {
        await api.put(`/members/${selectedId}`, buildPayload());
      } else {
        await api.post("/members", buildPayload());
      }
      resetForm();
      setMessage(
        selectedId ? "The member was updated." : "The member was added.",
      );
      load();
    } catch (err) {
      setError(apiErrorMessage(err, "Check all fields and try again."));
    } finally {
      setBusy(false);
    }
  };

  const handleDelete = async () => {
    if (!selectedId || busy) return;
    if (
      !(await confirm({
        title: "Remove this member?",
        description:
          "This removes the selected member record. Linked records may prevent removal. This action cannot be undone.",
        action: "Remove",
      }))
    )
      return;
    setBusy(true);
    setMessage("");
    setError("");
    try {
      await api.delete(`/members/${selectedId}`);
      resetForm();
      setMessage("The member was removed.");
      load();
    } catch (err) {
      setError(apiErrorMessage(err, "Could not delete this member."));
    } finally {
      setBusy(false);
    }
  };

  const trainerName = (id) => {
    const t = trainers.find((x) => x.trainerId === id);
    return t ? `${t.firstName} ${t.lastName}` : id;
  };
  const planName = (id) => {
    const p = plans.find((x) => x.membershipId === id);
    return p ? p.name : id;
  };
  const startAccountLink=async m=>{if(linkBusy)return;setLinkBusy(true);setLinkError("");setLinkResult(null);try{const r=await api.post(`/gym-tenancy/members/${m.memberId}/link-request`);setLinkResult({member:m,code:r.data.handoffCode,expiresAt:r.data.expiresAt});}catch(e){setLinkError(apiErrorMessage(e,"Could not create a member approval request."));}finally{setLinkBusy(false);}};

  const filtered = members;
  return (
    <div>
      <Enrollment staff />
      <AdminHeader
        title="Members"
        description="Manage member profiles, trainer assignments and membership enrolment."
      />

      {error && (
        <div className="alert alert-error" role="alert">
          {error}
        </div>
      )}
      {message && (
        <div className="alert alert-success" role="status">
          {message}
        </div>
      )}
      {linkError&&<div className="alert alert-error" role="alert">{linkError}</div>}
      {linkResult&&<div className="alert alert-success tf-link-handoff" role="status"><div><strong>One time member approval code</strong><p>Give this code to {linkResult.member.firstName} in person. It expires in 15 minutes. The member must sign in and approve before the account link is created.</p><code>{linkResult.code}</code><small>Do not send this code in an email, message, or public channel.</small></div><button className="btn btn-ghost btn-sm" onClick={()=>setLinkResult(null)}>Dismiss</button></div>}
      <TableTools
        label="Filter members"
        value={query}
        onChange={v=>{setQuery(v);setPage(0);}}
        count={total}
        onRefresh={load}
      />

      <div
        className="table-wrap section-gap"
        role="region"
        aria-label="Members table"
        tabIndex={0}
      >
        {loading ? (
          <TableLoading />
        ) : loadError ? (
          <LoadError message={loadError} retry={load} />
        ) : filtered.length === 0 ? (
          <div className="empty-state">
            {query
              ? "No records match your filter."
              : "No members yet. Add the first record below."}
          </div>
        ) : (
          <table className="data-table">
            <caption className="admin-visually-hidden">
              Members. Select Edit to update a record.
            </caption>
            <thead>
              <tr>
                <th>ID</th>
                <th>First</th>
                <th>Last</th>
                <th>Phone</th>
                <th>Status</th>
                <th>Trainer</th>
                <th>Plan</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((m) => (
                <tr
                  key={m.memberId}
                  className={m.memberId === selectedId ? "selected" : ""}
                  onClick={() => selectRow(m)}
                >
                  <td>{m.memberId}</td>
                  <td style={{ fontFamily: "var(--font-body)" }}>
                    {m.firstName}
                  </td>
                  <td style={{ fontFamily: "var(--font-body)" }}>
                    {m.lastName}
                  </td>
                  <td>{m.phone}</td>
                  <td>
                    <span
                      className={`badge ${(m.effectiveStatus || m.status) === "Active" ? "badge-active" : "badge-inactive"}`}
                    >
                      {m.effectiveStatus || m.status}
                    </span>
                  </td>
                  <td style={{ fontFamily: "var(--font-body)" }}>
                    {trainerName(m.trainerId)}
                  </td>
                  <td style={{ fontFamily: "var(--font-body)" }}>
                    {planName(m.membershipId)}
                  </td>
                  <td>
                    <button
                      className="btn btn-ghost btn-sm"
                      type="button"
                      aria-label={"Edit " + (m.firstName + " " + m.lastName)}
                      onClick={(e) => {
                        e.stopPropagation();
                        selectRow(m);
                        requestAnimationFrame(() =>
                          document
                            .querySelector(
                              "#admin-edit-form input:not(:disabled)",
                            )
                            ?.focus(),
                        );
                      }}
                    >
                      Edit
                    </button>
                    <Link className="btn btn-ghost btn-sm" onClick={e=>e.stopPropagation()} to="/admin/payments" state={{renewalMemberId:m.memberId,renewalPackageId:m.membershipId}}>Prepare renewal</Link>
                    {MULTI_GYM_ENABLED&&user?.role==='Staff'&&m.gymId!=null&&<button className="btn btn-ghost btn-sm" type="button" disabled={linkBusy} onClick={e=>{e.stopPropagation();startAccountLink(m);}}>Link platform account</button>}{MULTI_GYM_ENABLED&&user?.role==='Staff'&&m.gymId!=null&&<button className="btn btn-ghost btn-sm" disabled={linkBusy} onClick={async e=>{e.stopPropagation();setLinkError('');try{const r=await api.get('/gym-tenancy/members/'+m.memberId+'/link-request');setMessage('Member #'+m.memberId+' · '+r.data.status);}catch(error){setLinkError(apiErrorMessage(error,'Could not load link status.'));}}}>Check link status</button>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <Pagination page={page} size={size} total={total} onPage={setPage} onSize={v=>{setSize(v);setPage(0);}} disabled={loading||busy}/>
      <form
        className="plate admin-editor"
        id="admin-edit-form"
        onSubmit={(e) => {
          e.preventDefault();
          handleSave();
        }}
        aria-busy={busy}
      >
        <FormHeading
          title={selectedId ? "Edit member #" + selectedId : "Register member"}
          description="Review the details below, then save your changes."
        />
        <fieldset disabled={busy || loading || !!loadError}>
          <div className="form-grid">
            {!selectedId && <div className="field"><label htmlFor="members-new-id">Member ID</label><input id="members-new-id" required type="number" min="1" step="1" value={form.memberId} onChange={e=>setForm({...form,memberId:e.target.value})} /><small>Choose an unused gym member ID.</small></div>}
            <div className="field">
              <label htmlFor="members-first-name">First Name</label>
              <input
                id="members-first-name"
                value={form.firstName}
                onChange={(e) =>
                  setForm({ ...form, firstName: cleanName(e.target.value) })
                }
              />
            </div>
            <div className="field">
              <label htmlFor="members-last-name">Last Name</label>
              <input
                id="members-last-name"
                value={form.lastName}
                onChange={(e) =>
                  setForm({ ...form, lastName: cleanName(e.target.value) })
                }
              />
            </div>
            <div className="field">
              <label htmlFor="members-gender">Gender</label>
              <select
                id="members-gender"
                value={form.gender}
                onChange={(e) => setForm({ ...form, gender: e.target.value })}
              >
                <option>Male</option>
                <option>Female</option>
              </select>
            </div>
            <div className="field">
              <label htmlFor="members-age">Age</label>
              <input
                id="members-age"
                inputMode="numeric"
                value={form.age}
                onChange={(e) =>
                  setForm({ ...form, age: cleanDigits(e.target.value) })
                }
              />
            </div>
            <div className="field">
              <label htmlFor="members-phone">Phone</label>
              <input
                id="members-phone"
                inputMode="tel"
                value={form.phone}
                onChange={(e) =>
                  setForm({ ...form, phone: cleanPhone(e.target.value) })
                }
                placeholder="0301-1234567"
              />
            </div>
            <div className="field">
              <label htmlFor="members-email">Email</label>
              <input
                id="members-email"
                type="email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                placeholder="name@example.com"
              />
            </div>
            <div className="field">
              <label htmlFor="members-joined">Joined</label>
              <input
                id="members-joined"
                type="date"
                value={form.joinDate}
                onChange={(e) => setForm({ ...form, joinDate: e.target.value })}
              />
            </div>
            <div className="field">
              <label htmlFor="members-trainer">Trainer</label>
              <select
                id="members-trainer"
                value={form.trainerId}
                onChange={(e) =>
                  setForm({ ...form, trainerId: e.target.value })
                }
              >
                <option value="">Select a trainer…</option>
                {trainers.map((t) => (
                  <option key={t.trainerId} value={t.trainerId}>
                    {t.firstName} {t.lastName} — {t.specialization}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label htmlFor="members-status">Status</label>
              <select
                id="members-status"
                value={form.status}
                onChange={(e) => setForm({ ...form, status: e.target.value })}
              >
                <option>Active</option>
                <option>Inactive</option>
              </select>
            </div>
            <div className="field">
              <label htmlFor="members-plan">Plan</label>
              <select
                id="members-plan"
                value={form.membershipId}
                onChange={(e) =>
                  setForm({ ...form, membershipId: e.target.value })
                }
              >
                <option value="">Select a plan…</option>
                {plans.map((p) => (
                  <option key={p.membershipId} value={p.membershipId}>
                    {p.name} — PKR {Number(p.fee).toLocaleString()}
                  </option>
                ))}
              </select>
            </div>
          </div>
          <div className="actions-row">
            {selectedId && (
              <button
                className="btn btn-ghost"
                type="button"
                onClick={resetForm}
              >
                New
              </button>
            )}
            {selectedId && (
              <button
                className="btn btn-danger"
                type="button"
                onClick={handleDelete}
              >
                Remove
              </button>
            )}
            <button className="btn btn-primary" type="submit">
              {busy ? "Saving…" : selectedId ? "Update" : "Register"}
            </button>
          </div>
        </fieldset>
      </form>
      {confirmation}
    </div>
  );
}
