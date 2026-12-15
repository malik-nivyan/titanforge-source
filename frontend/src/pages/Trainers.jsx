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
const EMPTY = {
  trainerId: "",
  firstName: "",
  lastName: "",
  gender: "Male",
  age: "",
  phone: "",
  email: "",
  specialization: "",
  hireDate: "",
};

export default function Trainers() {
  const [trainers, setTrainers] = useState([]);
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
      .get("/trainers/page", {params:{query:search,page,size},signal: controller.signal })
      .then((res) => {
        if (!controller.signal.aborted){setTrainers(res.data.content);setTotal(res.data.totalElements);if(page>0&&page>=res.data.totalPages)setPage(Math.max(0,res.data.totalPages-1));}
      })
      .catch((failure) => {
        if (!controller.signal.aborted)
          setLoadError(apiErrorMessage(failure, "Could not load trainers."));
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
  };

  useEffect(() => {
    load();
    return () => request.current?.abort();
  }, [search,page,size]);

  const selectRow = (t) => {
    if (busy) return;
    setSelectedId(t.trainerId);
    setForm({
      trainerId: t.trainerId,
      firstName: t.firstName,
      lastName: t.lastName,
      gender: t.gender || "Male",
      age: t.age ?? "",
      phone: t.phone || "",
      email: t.email || "",
      specialization: t.specialization || "",
      hireDate: t.hireDate || "",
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
      trainerId: Number(form.trainerId),
      firstName: form.firstName,
      lastName: form.lastName,
      gender: form.gender,
      age: Number(form.age),
      phone: form.phone,
      email: form.email,
      specialization: form.specialization,
      hireDate: form.hireDate || null,
    };
    setBusy(true);
    try {
      if (selectedId) await api.put(`/trainers/${selectedId}`, payload);
      else await api.post("/trainers", payload);
      resetForm();
      setMessage(
        selectedId ? "The trainer was updated." : "The trainer was added.",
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
        title: "Remove this trainer?",
        description:
          "This removes the selected trainer record. Linked records may prevent removal. This action cannot be undone.",
        action: "Remove",
      }))
    )
      return;
    setBusy(true);
    setMessage("");
    setError("");
    try {
      await api.delete(`/trainers/${selectedId}`);
      resetForm();
      setMessage("The trainer was removed.");
      load();
    } catch (err) {
      setError(apiErrorMessage(err, "Could not delete this trainer."));
    } finally {
      setBusy(false);
    }
  };

  const filtered = trainers;
  return (
    <div>
      <AdminHeader
        title="Trainers"
        description="Manage your coaching team, contact information and specializations."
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
        label="Filter trainers"
        value={query}
        onChange={v=>{setQuery(v);setPage(0);}}
        count={total}
        onRefresh={load}
      />

      <div
        className="table-wrap section-gap"
        role="region"
        aria-label="Trainers table"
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
              : "No trainers yet. Add the first record below."}
          </div>
        ) : (
          <table className="data-table">
            <caption className="admin-visually-hidden">
              Trainers. Select Edit to update a record.
            </caption>
            <thead>
              <tr>
                <th>ID</th>
                <th>First</th>
                <th>Last</th>
                <th>Specialization</th>
                <th>Phone</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((t) => (
                <tr
                  key={t.trainerId}
                  className={t.trainerId === selectedId ? "selected" : ""}
                  onClick={() => selectRow(t)}
                >
                  <td>{t.trainerId}</td>
                  <td style={{ fontFamily: "var(--font-body)" }}>
                    {t.firstName}
                  </td>
                  <td style={{ fontFamily: "var(--font-body)" }}>
                    {t.lastName}
                  </td>
                  <td style={{ fontFamily: "var(--font-body)" }}>
                    {t.specialization}
                  </td>
                  <td>{t.phone}</td>
                  <td>
                    <button
                      className="btn btn-ghost btn-sm"
                      type="button"
                      aria-label={"Edit " + (t.firstName + " " + t.lastName)}
                      onClick={(e) => {
                        e.stopPropagation();
                        selectRow(t);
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
          title={selectedId ? "Edit trainer #" + selectedId : "Add trainer"}
          description="Review the details below, then save your changes."
        />
        <fieldset disabled={busy || loading || !!loadError}>
          <div className="form-grid">
            <div className="field">
              <label htmlFor="trainers-id">ID</label>
              <input
                id="trainers-id"
                value={form.trainerId}
                disabled={!!selectedId}
                onChange={(e) =>
                  setForm({ ...form, trainerId: e.target.value })
                }
              />
            </div>
            <div className="field">
              <label htmlFor="trainers-first-name">First Name</label>
              <input
                id="trainers-first-name"
                value={form.firstName}
                onChange={(e) =>
                  setForm({ ...form, firstName: e.target.value })
                }
              />
            </div>
            <div className="field">
              <label htmlFor="trainers-last-name">Last Name</label>
              <input
                id="trainers-last-name"
                value={form.lastName}
                onChange={(e) => setForm({ ...form, lastName: e.target.value })}
              />
            </div>
            <div className="field">
              <label htmlFor="trainers-gender">Gender</label>
              <select
                id="trainers-gender"
                value={form.gender}
                onChange={(e) => setForm({ ...form, gender: e.target.value })}
              >
                <option>Male</option>
                <option>Female</option>
              </select>
            </div>
            <div className="field">
              <label htmlFor="trainers-age">Age</label>
              <input
                id="trainers-age"
                value={form.age}
                onChange={(e) => setForm({ ...form, age: e.target.value })}
              />
            </div>
            <div className="field">
              <label htmlFor="trainers-phone">Phone</label>
              <input
                id="trainers-phone"
                value={form.phone}
                onChange={(e) => setForm({ ...form, phone: e.target.value })}
              />
            </div>
            <div className="field">
              <label htmlFor="trainers-email">Email</label>
              <input
                id="trainers-email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
              />
            </div>
            <div className="field">
              <label htmlFor="trainers-specialization">Specialization</label>
              <input
                id="trainers-specialization"
                value={form.specialization}
                onChange={(e) =>
                  setForm({ ...form, specialization: e.target.value })
                }
              />
            </div>
            <div className="field">
              <label htmlFor="trainers-hire-date">Hire Date</label>
              <input
                id="trainers-hire-date"
                type="date"
                value={form.hireDate}
                onChange={(e) => setForm({ ...form, hireDate: e.target.value })}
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
                Remove
              </button>
            )}
            <button className="btn btn-primary" type="submit">
              {busy ? "Saving…" : selectedId ? "Update" : "Add Trainer"}
            </button>
          </div>
        </fieldset>
      </form>
      {confirmation}
    </div>
  );
}
