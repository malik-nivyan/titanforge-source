import { useEffect, useRef, useState } from "react";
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

import Pagination from "../components/admin/Pagination";
import useDebouncedValue from "../hooks/useDebouncedValue";
import "../styles/workflows.css";
const EMPTY = { membershipId: "", name: "", durationMonths: "", fee: "" };

export default function Memberships() {
  const [plans, setPlans] = useState([]);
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
  const { confirm, confirmation } = useConfirmation();

  const load = () => {
    request.current?.abort();
    const controller = new AbortController();
    request.current = controller;
    setLoading(true);
    setLoadError("");
    api
      .get("/memberships/page", {params:{query:search,page,size},signal: controller.signal })
      .then((res) => {
        if (!controller.signal.aborted){setPlans(res.data.content);setTotal(res.data.totalElements);if(page>0&&page>=res.data.totalPages)setPage(Math.max(0,res.data.totalPages-1));}
      })
      .catch((failure) => {
        if (!controller.signal.aborted)
          setLoadError(apiErrorMessage(failure, "Could not load plans."));
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
  };

  useEffect(() => {
    load();
    return () => request.current?.abort();
  }, [search,page,size]);

  const selectRow = (p) => {
    if (busy) return;
    setSelectedId(p.membershipId);
    setForm({
      membershipId: p.membershipId,
      name: p.name,
      durationMonths: p.durationMonths,
      fee: p.fee,
    });
  };

  const resetForm = () => {
    setForm(EMPTY);
    setSelectedId(null);
    setError("");
    setMessage("");
  };

  const handleSave = async () => {
    if (busy) return;
    setError("");
    setMessage("");
    const payload = {
      membershipId: Number(form.membershipId),
      name: form.name,
      durationMonths: Number(form.durationMonths),
      fee: form.fee === "" ? null : String(form.fee),
    };
    setBusy(true);
    try {
      if (selectedId) await api.put(`/memberships/${selectedId}`, payload);
      else await api.post("/memberships", payload);
      resetForm();
      setMessage(
        selectedId
          ? "The membership plan was updated."
          : "The membership plan was added.",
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
        title: "Remove this membership plan?",
        description:
          "This removes the selected membership plan record. Linked records may prevent removal. This action cannot be undone.",
        action: "Delete Plan",
      }))
    )
      return;
    setBusy(true);
    setMessage("");
    setError("");
    try {
      await api.delete(`/memberships/${selectedId}`);
      resetForm();
      setMessage("The membership plan was removed.");
      load();
    } catch (err) {
      setError(
        apiErrorMessage(
          err,
          "Could not delete \u2014 this plan may still be in use.",
        ),
      );
    } finally {
      setBusy(false);
    }
  };

  const filtered = plans;
  return (
    <div>
      <AdminHeader
        title="Memberships"
        description="Manage gym membership tiers, their duration and recorded fee."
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
        label="Filter memberships"
        value={query}
        onChange={v=>{setQuery(v);setPage(0);}}
        count={total}
        onRefresh={load}
      />

      <div
        className="table-wrap section-gap"
        role="region"
        aria-label="Memberships table"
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
              : "No memberships yet. Add the first record below."}
          </div>
        ) : (
          <table className="data-table">
            <caption className="admin-visually-hidden">
              Memberships. Select Edit to update a record.
            </caption>
            <thead>
              <tr>
                <th>ID</th>
                <th>Plan Name</th>
                <th>Duration (Mos)</th>
                <th>Fee (PKR)</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((p) => (
                <tr
                  key={p.membershipId}
                  className={p.membershipId === selectedId ? "selected" : ""}
                  onClick={() => selectRow(p)}
                >
                  <td>{p.membershipId}</td>
                  <td style={{ fontFamily: "var(--font-body)" }}>{p.name}</td>
                  <td>{p.durationMonths}</td>
                  <td>{Number(p.fee).toLocaleString()}</td>
                  <td>
                    <button
                      className="btn btn-ghost btn-sm"
                      type="button"
                      aria-label={"Edit " + p.name}
                      onClick={(e) => {
                        e.stopPropagation();
                        selectRow(p);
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
          title={
            selectedId
              ? "Edit membership plan #" + selectedId
              : "Add membership plan"
          }
          description="Review the details below, then save your changes."
        />
        <fieldset disabled={busy || loading || !!loadError}>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="memberships-plan-id">Plan ID</label>
              <input
                id="memberships-plan-id"
                value={form.membershipId}
                disabled={!!selectedId}
                onChange={(e) =>
                  setForm({ ...form, membershipId: e.target.value })
                }
              />
            </div>
            <div className="field">
              <label htmlFor="memberships-plan-name">Plan Name</label>
              <input
                id="memberships-plan-name"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
              />
            </div>
            <div className="field">
              <label htmlFor="memberships-duration-months-">
                Duration (months)
              </label>
              <input
                id="memberships-duration-months-"
                value={form.durationMonths}
                onChange={(e) =>
                  setForm({ ...form, durationMonths: e.target.value })
                }
              />
            </div>
            <div className="field">
              <label htmlFor="memberships-fee-pkr-">Fee (PKR)</label>
              <input
                id="memberships-fee-pkr-"
                inputMode="decimal"
                value={form.fee}
                onChange={(e) => setForm({ ...form, fee: e.target.value })}
              />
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
                Delete Plan
              </button>
            )}
            <button className="btn btn-primary" type="submit">
              {busy ? "Saving…" : selectedId ? "Update" : "Add Plan"}
            </button>
          </div>
        </fieldset>
      </form>
      {confirmation}
    </div>
  );
}
