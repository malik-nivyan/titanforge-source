import {
  lazy,
  Suspense,
  useCallback,
  useEffect,
  useRef,
  useState,
} from "react";
import { Link } from "react-router-dom";
import api from "../api/axios";
import StatCard from "../components/StatCard";
import ForgeIcon from "../components/public/ForgeIcon";
import {
  AdminHeader,
  LoadError,
  useConfirmation,
} from "../components/admin/AdminUI";
import { apiErrorMessage } from "../api/errors";
import BusinessOverview from "../components/admin/BusinessOverview";
import "../styles/workflows.css";
const RevenueChart = lazy(() => import("../components/admin/RevenueChart"));
const money = (n) =>
  "PKR " + Number(n || 0).toLocaleString("en-PK", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
export default function Dashboard() {
  const [stats, setStats] = useState(null),
    [loading, setLoading] = useState(true),
    [checking, setChecking] = useState(false),
    [checkResult, setCheckResult] = useState(""),
    [error, setError] = useState("");
  const [month,setMonth] = useState("");
  const [businessReady,setBusinessReady] = useState(false);
  const request = useRef(null);
  const { confirm, confirmation } = useConfirmation();
  const load = useCallback(async () => {
    request.current?.abort();
    const controller = new AbortController();
    request.current = controller;
    setLoading(true);
    setError("");
    try {
      const res = await api.get("/dashboard/stats", {
        signal: controller.signal,
        params: month ? {from:month+"-01",to:month+"-"+new Date(Number(month.slice(0,4)),Number(month.slice(5,7)),0).getDate()} : {},
      });
      if (!controller.signal.aborted) {setStats(res.data);setBusinessReady(res.headers["x-titanforge-business"] === "4A");}
    } catch (failure) {
      if (!controller.signal.aborted)
        setError(apiErrorMessage(failure, "Could not load the dashboard."));
    } finally {
      if (!controller.signal.aborted) setLoading(false);
    }
  }, [month]);
  useEffect(() => {
    load();
    return () => request.current?.abort();
  }, [load]);
  const runExpiryCheck = async () => {
    if (
      checking ||
      !(await confirm({
        title: "Review expired memberships?",
        description:
          "The expiry check marks expired memberships that are still Active as Inactive. Review the reported count before continuing.",
        action: "Run Expiry Check",
        danger: false,
      }))
    )
      return;
    setChecking(true);
    setCheckResult("");
    try {
      const res = await api.post("/dashboard/expiry-check");
      setCheckResult(res.data);
      load();
    } catch (failure) {
      setError(apiErrorMessage(failure, "Expiry check failed."));
    } finally {
      setChecking(false);
    }
  };
  return (
    <div className="admin-dashboard">
      <AdminHeader
        title="Business overview"
        description="A clear view of your members, recorded revenue and membership status."
        action={
          <>
            {businessReady && <label>Financial period <input type="month" aria-label="Financial reporting month" value={month} onChange={e=>setMonth(e.target.value)} /><button type="button" className="btn btn-ghost" onClick={()=>setMonth("")}>All dates</button></label>}
            <button className="btn btn-ghost" onClick={load} disabled={loading}>
              <ForgeIcon name="refresh" size={16} />
              Refresh overview
            </button>
            <Link className="btn btn-primary" to="/admin/members">
              <ForgeIcon name="users" size={16} />
              Manage members
            </Link>
          </>
        }
      />
      {checkResult && (
        <div className="alert alert-success" role="status">
          {checkResult}
        </div>
      )}
      {error ? (
        <LoadError message={error} retry={load} />
      ) : loading ? (
        <div
          className="stats-row admin-kpi-loading"
          role="status"
          aria-label="Loading business overview"
        >
          {[0, 1, 2, 3].map((n) => (
            <div className="stat-card plate" key={n}>
              <span />
              <span />
              <span />
            </div>
          ))}
        </div>
      ) : !stats ? (
        <div className="empty-state">No dashboard data is available.</div>
      ) : (
        <>
          <div className="stats-row">
            <StatCard
              label="Total members"
              value={stats.totalMembers}
              icon="users"
              note="Registered gym members"
            />
            <StatCard
              label="Active members"
              value={stats.activeMembers}
              icon="check"
              color="#38bdf8"
              note="Currently eligible gym members"
            />
            <StatCard
              label="Paid revenue"
              value={money(stats.paidRevenue)}
              icon="card"
              note="Gym dues · excludes trash"
            />
            <StatCard
              label="Pending dues"
              value={money(stats.pendingRevenue)}
              icon="clock"
              color="#ffb14a"
              note="Uncollected gym dues"
            />
          </div>
          {stats.platformPaidRevenue != null && <p className="alert" role="status">Platform subscriptions (separate ledger): collected {money(stats.platformPaidRevenue)} · awaiting confirmation {money(stats.platformPendingRevenue)}. The chart below shows gym member dues only.</p>}
          {stats.outstandingReceivables != null && <p className="alert" role="status">Gym package obligations (all dates): agreed {money(stats.packageObligations)} · verified receipts {money(stats.obligationReceipts)} · outstanding {money(stats.outstandingReceivables)}. Receipts are already included in paid revenue; obligations are not revenue.</p>}
          <BusinessOverview />
          <div className="admin-overview-grid">
            <section className="plate panel admin-revenue-panel">
              <div className="admin-section-heading">
                <div>
                  <span className="admin-eyebrow">FINANCIAL OVERVIEW</span>
                  <h2>Payment distribution</h2>
                  <p>Paid and pending amounts, in Pakistani rupees.</p>
                </div>
                <span className="admin-period-label">{month || "All recorded dates"}</span>
              </div>
              <Suspense
                fallback={
                  <div className="admin-chart-skeleton" role="status">
                    Loading payment chart…
                  </div>
                }
              >
                <RevenueChart
                  paid={stats.paidRevenue}
                  pending={stats.pendingRevenue}
                />
              </Suspense>
              <Link to="/admin/payments" className="admin-panel-link">
                View payment records <ForgeIcon size={16} />
              </Link>
            </section>
            <section className="plate panel admin-health-panel">
              <span className="admin-health-icon">
                <ForgeIcon name="shield" size={25} />
              </span>
              <span className="admin-eyebrow">MEMBERSHIP REVIEW</span>
              <h2>
                {stats.expiredActiveCount > 0
                  ? "Status needs attention"
                  : "Membership status"}
              </h2>
              <strong className="admin-health-value">
                {stats.expiredActiveCount}
              </strong>
              <p>
                {stats.expiredActiveCount > 0
                  ? "Expired memberships are still marked Active. Run the expiry check to update their status."
                  : "No expired memberships are currently marked Active."}
              </p>
              {stats.expiredActiveCount > 0 ? (
                <button
                  className="btn btn-primary"
                  onClick={runExpiryCheck}
                  disabled={checking}
                >
                  {checking ? "Running…" : "Run Expiry Check"}
                  <ForgeIcon size={15} />
                </button>
              ) : (
                <Link to="/admin/members" className="btn btn-ghost">
                  View members <ForgeIcon size={15} />
                </Link>
              )}
            </section>
          </div>
          <section
            className="admin-quick-actions"
            aria-labelledby="workspace-actions"
          >
            <div>
              <span className="admin-eyebrow">YOUR DAILY WORKSPACE</span>
              <h2 id="workspace-actions">Keep things moving.</h2>
            </div>
            <Link to="/admin/members">
              <ForgeIcon name="users" />
              <span>
                Manage members<small>Profiles, trainers and enrolment</small>
              </span>
              <ForgeIcon size={16} />
            </Link>
            <Link to="/admin/payments">
              <ForgeIcon name="card" />
              <span>
                Payment records<small>Paid, pending and deleted records</small>
              </span>
              <ForgeIcon size={16} />
            </Link>
            <Link to="/admin/search">
              <ForgeIcon name="search" />
              <span>
                Find a member<small>Search your member registry</small>
              </span>
              <ForgeIcon size={16} />
            </Link>
          </section>
        </>
      )}
      {confirmation}
    </div>
  );
}
