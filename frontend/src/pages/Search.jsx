import { useEffect, useRef, useState } from "react";
import api from "../api/axios";
import { apiErrorMessage } from "../api/errors";
import ForgeIcon from "../components/public/ForgeIcon";
import {
  AdminHeader,
  TableLoading,
  LoadError,
} from "../components/admin/AdminUI";

export default function Search() {
  const [query, setQuery] = useState(""),
    [submitted, setSubmitted] = useState(""),
    [results, setResults] = useState([]),
    [searched, setSearched] = useState(false),
    [loading, setLoading] = useState(false),
    [error, setError] = useState("");
  const request = useRef(null);
  useEffect(() => () => request.current?.abort(), []);
  const runSearch = async (e) => {
    e?.preventDefault();
    if (!query.trim()) return;
    request.current?.abort();
    const controller = new AbortController();
    request.current = controller;
    const term = query.trim();
    setLoading(true);
    setError("");
    try {
      const res = await api.get("/members/search", {
        params: { q: term },
        signal: controller.signal,
      });
      if (!controller.signal.aborted) {
        setResults(res.data);
        setSubmitted(term);
        setSearched(true);
      }
    } catch (failure) {
      if (!controller.signal.aborted)
        setError(apiErrorMessage(failure, "Could not search members."));
    } finally {
      if (!controller.signal.aborted) setLoading(false);
    }
  };
  const clear = () => {
    request.current?.abort();
    setQuery("");
    setSubmitted("");
    setResults([]);
    setSearched(false);
    setLoading(false);
    setError("");
  };
  return (
    <div>
      <AdminHeader
        title="Find a member"
        description="Search your member registry by first or last name."
      />
      <form className="search-bar" onSubmit={runSearch}>
        <label htmlFor="admin-member-search" className="admin-visually-hidden">
          Member name
        </label>
        <input
          id="admin-member-search"
          type="search"
          value={query}
          placeholder="Search by first or last name…"
          onChange={(e) => setQuery(e.target.value)}
          required
        />
        <button className="btn btn-primary" type="submit" disabled={loading}>
          <ForgeIcon name="search" size={16} />
          {loading ? "Searching…" : "Search"}
        </button>
        {(searched || query) && (
          <button type="button" className="btn btn-ghost" onClick={clear}>
            Clear
          </button>
        )}
      </form>
      {searched && !loading && !error && (
        <p className="admin-search-summary" role="status">
          {results.length} {results.length === 1 ? "member" : "members"} found
          for “{submitted}”
        </p>
      )}
      <div
        className="table-wrap"
        role="region"
        aria-label="Member search results"
        tabIndex={0}
      >
        {loading ? (
          <TableLoading label="Searching members" />
        ) : error ? (
          <LoadError message={error} retry={runSearch} />
        ) : !searched ? (
          <div className="empty-state">
            Enter a member's name to get started.
          </div>
        ) : !results.length ? (
          <div className="empty-state">
            No members matched “{submitted}”. Try another name.
          </div>
        ) : (
          <table className="data-table">
            <caption className="admin-visually-hidden">
              Member search results
            </caption>
            <thead>
              <tr>
                <th>ID</th>
                <th>First name</th>
                <th>Last name</th>
                <th>Phone</th>
                <th>Email</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {results.map((m) => (
                <tr key={m.memberId}>
                  <td>{m.memberId}</td>
                  <td>{m.firstName}</td>
                  <td>{m.lastName}</td>
                  <td>{m.phone}</td>
                  <td>{m.email}</td>
                  <td>
                    <span
                      className={
                        "badge " +
                        (m.status === "Active"
                          ? "badge-active"
                          : "badge-inactive")
                      }
                    >
                      {m.status}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
