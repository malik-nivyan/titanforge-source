import { useEffect, useRef, useState } from "react";
import api from "../api/axios";
import SmartPayments from "../components/admin/SmartPayments";
import SubscriptionPayments from "../components/admin/SubscriptionPayments";
import { paymentPayload, requestForPayload } from "../utils/business";
import { apiErrorMessage } from "../api/errors";
import ForgeIcon from "../components/public/ForgeIcon";
import {
  AdminHeader,
  TableTools,
  TableLoading,
  LoadError,
  FormHeading,
  useConfirmation,
} from "../components/admin/AdminUI";

import Pagination from "../components/admin/Pagination";
import useDebouncedValue from "../hooks/useDebouncedValue";
const EMPTY = {
  memberId: "",
  amount: "",
  paymentDate: "",
  paymentMethod: "Cash",
  status: "Paid",
};
const cleanDecimal = (v) => /^\d*(?:\.\d{0,2})?$/.test(v);

function LegacyPayments({ historyOnly = false }) {
  const [payments, setPayments] = useState([]);
  const [trashed, setTrashed] = useState([]);
  const [members, setMembers] = useState([]);
  const [showTrash, setShowTrash] = useState(false);
  const [form, setForm] = useState(EMPTY);
  const [selectedId, setSelectedId] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState("");
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");
  const [query, setQuery] = useState("");
  const request = useRef(null);
  const [page,setPage]=useState(0),[size,setSize]=useState(25),[total,setTotal]=useState(0);
  const search=useDebouncedValue(query);
  const createRequest = useRef(null);
  const [businessReady, setBusinessReady] = useState(false);
  const { confirm, confirmation } = useConfirmation();

  const load = () => {
    request.current?.abort();
    const controller = new AbortController();
    request.current = controller;
    setLoading(true);
    setLoadError("");
    Promise.all([api.get('/payments/page',{params:{trash:showTrash,query:search,page,size},signal:controller.signal}),historyOnly?Promise.resolve(null):api.get('/members/page',{params:{page:0,size:100},signal:controller.signal})])
      .then(([p,m])=>{if(controller.signal.aborted)return;if(showTrash)setTrashed(p.data.content);else setPayments(p.data.content);setTotal(p.data.totalElements);setBusinessReady(true);if(m)setMembers(m.data.content);if(p.data.totalPages>0&&page>=p.data.totalPages)setPage(p.data.totalPages-1);})
      .catch((failure) => {
        if (!controller.signal.aborted)
          setLoadError(apiErrorMessage(failure, "Could not load payments."));
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
  };

  useEffect(() => {
    load();
    return () => request.current?.abort();
  }, [search,page,size,showTrash]);

  const resetForm = () => {
    setForm(EMPTY);
    createRequest.current = null;
    setSelectedId(null);
    setError("");
    setMessage("");
  };

  const selectRow = (p) => {
    if (busy) return;
    setSelectedId(p.paymentId);
    setForm({
      memberId: p.memberId,
      amount: p.amount ?? "",
      paymentDate: p.paymentDate || "",
      paymentMethod: p.paymentMethod || "Cash",
      status: p.status || "Paid",
    });
  };

  const buildPayload = () => paymentPayload(form);

  const handleSave = async () => {
    if (busy) return;
    setError("");
    setMessage("");
    if (!form.memberId) {
      setError("Pick which member this payment belongs to.");
      return;
    }
    setBusy(true);
    try {
      if (selectedId) {
        await api.put(`/payments/${selectedId}`, buildPayload());
      } else {
        const payload = buildPayload();
        createRequest.current = requestForPayload(createRequest.current, payload);
        await api.post("/payments", payload, { headers: { "Idempotency-Key": createRequest.current.key } });
      }
      resetForm();
      setMessage("Payment saved.");
      load();
    } catch (err) {
      setError(apiErrorMessage(err, "Check all fields and try again."));
    } finally {
      setBusy(false);
    }
  };

  const handleDelete = async (id) => {
    if (busy) return;
    setError("");
    setMessage("");
    if (
      !(await confirm({
        title: "Move this payment to trash?",
        description:
          "The payment will be hidden from the active records list. It can be restored from Trash.",
        action: "Move to trash",
      }))
    )
      return;
    setBusy(true);
    try {
      await api.delete(`/payments/${id}`);
      if (selectedId === id) resetForm();
      setMessage("Payment moved to trash.");
      load();
    } catch (err) {
      setError(apiErrorMessage(err, "Could not delete this payment."));
    } finally {
      setBusy(false);
    }
  };

  const handleRestore = async (id) => {
    if (busy) return;
    setError("");
    setMessage("");
    setBusy(true);
    try {
      await api.post(`/payments/${id}/restore`);
      setMessage("Payment restored.");
      load();
    } catch (err) {
      setError(apiErrorMessage(err, "Could not restore this payment."));
    } finally {
      setBusy(false);
    }
  };

  const memberName = (id) => {
    const receipt=[...payments,...trashed].find(p=>p.memberId===id);
    if(receipt?.memberName)return receipt.memberName;
    const m = members.find((x) => x.memberId === id);
    return m ? `${m.firstName} ${m.lastName}` : id;
  };

  const rows = showTrash ? trashed : payments;

  return (
    <div>
      <AdminHeader
        title={showTrash ? "Payment trash" : "Payments"}
        description={
          showTrash
            ? "Restore trashed payments. Financial history is retained."
            : "Record member dues and manage paid and pending payment records."
        }
        action={
          <button
            className="btn btn-ghost"
            onClick={() => {
              setShowTrash(!showTrash);setPage(0);
              resetForm();
              setQuery("");
            }}
          >
            <ForgeIcon name={showTrash ? "arrow" : "trash"} size={16} />
            {showTrash ? "Back to Payments" : "Payment trash"}
          </button>
        }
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
      <TableTools
        label="Filter payments"
        value={query}
        onChange={v=>{setQuery(v);setPage(0);}}
        count={total}
        onRefresh={load}
      />

      <div
        className="table-wrap section-gap"
        role="region"
        aria-label="Payments table"
        tabIndex={0}
      >
        {loading ? (
          <TableLoading label="Loading payments" />
        ) : loadError ? (
          <LoadError message={loadError} retry={load} />
        ) : rows.length === 0 ? (
          <div className="empty-state">
            {query
              ? "No payments match your filter."
              : showTrash
                ? "Trash is empty."
                : "No payments recorded yet."}
          </div>
        ) : (
          <table className="data-table">
            <caption className="admin-visually-hidden">
              Payment records. Select Edit to update a payment.
            </caption>
            <thead>
              <tr>
                <th>ID</th>
                <th>Member</th>
                <th>Amount</th>
                <th>Date</th>
                <th>Method</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((p) => (
                <tr
                  key={p.paymentId}
                  className={
                    !showTrash && p.paymentId === selectedId ? "selected" : ""
                  }
                  onClick={() => !showTrash && selectRow(p)}
                  style={{ cursor: showTrash ? "default" : "pointer" }}
                >
                  <td>{p.paymentId}</td>
                  <td style={{ fontFamily: "var(--font-body)" }}>
                    {memberName(p.memberId)}
                  </td>
                  <td>PKR {Number(p.amount).toLocaleString()}</td>
                  <td>{p.paymentDate}</td>
                  <td style={{ fontFamily: "var(--font-body)" }}>
                    {p.paymentMethod}
                  </td>
                  <td>
                    <span
                      className={`badge ${p.status === "Paid" ? "badge-paid" : "badge-pending"}`}
                    >
                      {p.status}
                    </span>
                  </td>
                  <td onClick={(e) => e.stopPropagation()}>
                    {showTrash ? (
                      <div className="admin-row-actions">
                        <button
                          className="btn btn-ghost btn-sm"
                          disabled={busy}
                          onClick={() => handleRestore(p.paymentId)}
                        >
                          Restore
                        </button>
                      </div>
                    ) : (
                      <div className="admin-row-actions">
                        <button
                          className="btn btn-ghost btn-sm"
                          disabled={busy}
                          aria-label={"Edit payment " + p.paymentId}
                          onClick={() => {
                            selectRow(p);
                            requestAnimationFrame(() =>
                              document
                                .getElementById("payments-member")
                                ?.focus(),
                            );
                          }}
                        >
                          Edit
                        </button>
                        <button
                          className="btn btn-danger btn-sm"
                          disabled={busy}
                          onClick={() => handleDelete(p.paymentId)}
                        >
                          Delete
                        </button>
                      </div>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <Pagination page={page} size={size} total={total} onPage={setPage} onSize={v=>{setSize(v);setPage(0);}} disabled={loading||busy}/>
      {!showTrash && (!historyOnly || selectedId) && (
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
            title={
              selectedId ? "Edit payment #" + selectedId : "Record payment"
            }
            description="Choose a member and enter the payment details."
          />
          <fieldset disabled={busy || loading || !!loadError}>
            <div className="form-grid">
              <div className="field">
                <label htmlFor="payments-member">Member</label>
                <select
                  id="payments-member"
                  value={form.memberId}
                  onChange={(e) =>
                    setForm({ ...form, memberId: e.target.value })
                  }
                >
                  <option value="">Select a member…</option>{form.memberId&&!members.some(m=>String(m.memberId)===String(form.memberId))&&<option value={form.memberId}>{memberName(Number(form.memberId))} (ID {form.memberId})</option>}
                  {members.map((m) => (
                    <option key={m.memberId} value={m.memberId}>
                      {m.firstName} {m.lastName} (ID {m.memberId})
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label htmlFor="payments-amount-pkr-">Amount (PKR)</label>
                <input
                  id="payments-amount-pkr-"
                  inputMode="decimal"
                  value={form.amount}
                  onChange={(e) =>
                    cleanDecimal(e.target.value) && setForm({ ...form, amount: e.target.value })
                  }
                />
              </div>
              <div className="field">
                <label htmlFor="payments-payment-date">Payment Date</label>
                <input
                  id="payments-payment-date"
                  type="date"
                  value={form.paymentDate}
                  onChange={(e) =>
                    setForm({ ...form, paymentDate: e.target.value })
                  }
                />
              </div>
              <div className="field">
                <label htmlFor="payments-method">Method</label>
                <select
                  id="payments-method"
                  value={form.paymentMethod}
                  onChange={(e) =>
                    setForm({ ...form, paymentMethod: e.target.value })
                  }
                >
                  <option>Cash</option>
                  <option>Card</option>
                  <option>Bank Transfer</option>
                  <option>Mobile Wallet</option>
                </select>
              </div>
              <div className="field">
                <label htmlFor="payments-status">Status</label>
                <select
                  id="payments-status"
                  value={form.status}
                  onChange={(e) => setForm({ ...form, status: e.target.value })}
                >
                  <option>Paid</option>
                  <option>Pending</option>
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
              <button className="btn btn-primary" type="submit">
                {busy
                  ? "Saving…"
                  : selectedId
                    ? "Update Payment"
                    : "Record Payment"}
              </button>
            </div>
          </fieldset>
        </form>
      )}
      {businessReady && <SubscriptionPayments />}
      {confirmation}
    </div>
  );
}

export default function Payments() {
  const [capability,setCapability]=useState(null),[view,setView]=useState('smart');
  useEffect(()=>{const c=new AbortController();api.get('/payments/capabilities',{signal:c.signal}).then(r=>{if(!c.signal.aborted)setCapability(r.headers['x-titanforge-payments']||'legacy');}).catch(()=>{if(!c.signal.aborted)setCapability('legacy');});return()=>c.abort();},[]);
  if(capability===null)return <TableLoading label="Loading payment capabilities"/>;
  if(capability!=='4B')return <LegacyPayments/>;
  return <><div className="actions-row section-gap"><button className="btn btn-ghost" aria-pressed={view==='smart'} onClick={()=>setView('smart')}>Packages & instalments</button><button className="btn btn-ghost" aria-pressed={view==='legacy'} onClick={()=>setView('legacy')}>All payments & legacy history</button></div>{view==='smart'?<SmartPayments/>:<LegacyPayments historyOnly/>}</>;
}
