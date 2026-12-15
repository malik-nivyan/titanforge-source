import { useCallback, useEffect, useRef, useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { subscriptionLabel } from "../../utils/business";
import memberApi from "../../api/memberApi";
import { useMemberAuth } from "../../context/MemberAuthContext";
import PublicPage from "../../components/public/PublicPage";
import ForgeIcon from "../../components/public/ForgeIcon";
import { apiErrorMessage } from "../../api/errors";

import MemberBilling from "../../components/public/MemberBilling";
import "../../styles/gym-tenancy.css";
import {MULTI_GYM_ENABLED} from "../../utils/gymTenancy";
import MemberGymMemberships from "../../components/public/MemberGymMemberships";
import Enrollment from '../../components/Enrollment';
import GymPayments from '../../components/GymPayments';
const EMPTY = { subscription: null, checkins: [], savedGyms: [] };
const dateText = (value) => {
  if (!value) return "Not provided";
  const date = new Date(
    /^\d{4}-\d{2}-\d{2}$/.test(value) ? value + "T12:00:00" : value,
  );
  return Number.isNaN(date.getTime())
    ? "Date unavailable"
    : date.toLocaleDateString(undefined, {
        day: "numeric",
        month: "short",
        year: "numeric",
      });
};
function SectionState({ loading, error, onRetry, children }) {
  if (loading)
    return (
      <div
        className="forge-member-loading"
        role="status"
        aria-label="Loading account information"
      >
        <span />
        <span />
        <span />
      </div>
    );
  if (error)
    return (
      <div className="forge-member-section-error" role="alert">
        <p>{error}</p>
        <button onClick={onRetry} className="forge-text-button">
          Retry
        </button>
      </div>
    );
  return children;
}
export default function MemberAccount() {
  const { member, logout } = useMemberAuth();
  const [data, setData] = useState(EMPTY);
  const [loading, setLoading] = useState(true);
  const [sectionErrors, setSectionErrors] = useState({});
  const [cancelling, setCancelling] = useState(false);
  const [confirmCancel, setConfirmCancel] = useState(false);
  const [loggingOut, setLoggingOut] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const request = useRef(null);
  const navigate = useNavigate();
  const load = useCallback(async () => {
    request.current?.abort();
    const controller = new AbortController();
    request.current = controller;
    setLoading(true);
    setSectionErrors({});
    const keys = ["subscription", "checkins", "savedGyms"];
    const responses = await Promise.allSettled(
      ["/subscriptions/me", "/checkins/me", "/favorites/me"].map((url) =>
        memberApi.get(url, { signal: controller.signal }),
      ),
    );
    if (controller.signal.aborted) return;
    const next = { ...EMPTY },
      failures = {};
    responses.forEach((result, i) => {
      if (result.status === "fulfilled")
        next[keys[i]] = result.value.data || EMPTY[keys[i]];
      else
        failures[keys[i]] = apiErrorMessage(
          result.reason,
          "Could not load this part of your account. Please retry.",
        );
    });
    setData(next);
    setSectionErrors(failures);
    setLoading(false);
  }, [member?.memberId]);
  useEffect(() => {
    setData(EMPTY);
    load();
    return () => request.current?.abort();
  }, [load]);
  const handleLogout = async () => {
    if (loggingOut) return;
    setLoggingOut(true);
    setError("");
    try {
      await logout();
      navigate("/");
    } catch (failure) {
      setError(apiErrorMessage(failure, "Could not log out. Please retry."));
    } finally {
      setLoggingOut(false);
    }
  };
  const handleCancel = async () => {
    if (cancelling) return;
    setCancelling(true);
    setMessage("");
    setError("");
    try {
      await memberApi.post("/subscriptions/cancel", null, { params: { subscriptionId: data.subscription?.subscriptionId } });
      setMessage("Your subscription has been cancelled. Recorded payments are retained; no refund has been issued.");
      setConfirmCancel(false);
      await load();
    } catch (failure) {
      setError(apiErrorMessage(failure, "Could not cancel right now."));
    } finally {
      setCancelling(false);
    }
  };
  const { subscription, checkins, savedGyms } = data;
  const state = (key) => ({
    loading,
    error: sectionErrors[key],
    onRetry: load,
  });
  return (
    <PublicPage className="forge-account-page forge-editorial-account">
      <div className="forge-shell forge-member-shell">
        <header className="forge-member-welcome">
          <div>
            <span className="forge-eyebrow">
              YOUR TITANFORGE / MEMBER SPACE
            </span>
            <h1>
              Welcome, <em>{member?.fullName}</em>
            </h1>
            <p>
              Your training, on your terms. Everything you need for your next
              session.
            </p>
          </div>
          <button
            className="forge-button forge-button-glass forge-member-logout"
            onClick={handleLogout}
            disabled={loggingOut}
          >
            {loggingOut ? "Logging out…" : "Log Out"} <ForgeIcon size={16} />
          </button>
        </header>
        <nav className="forge-account-shortcuts" aria-label="Member account sections">
          <a href="#membership-heading">Memberships</a>
          <a href="#profile-heading">Your profile</a>
          <Link to="/intelligence">Fitness coach</Link>
          <Link to="/gyms">Find a gym</Link>
        </nav>
        {message && (
          <div className="forge-member-notice" role="status">
            {message}
          </div>
        )}
        {error && (
          <div className="forge-auth-error" role="alert">
            {error}
          </div>
        )}
        <div className="forge-member-layout">
          <div className="forge-member-primary">
            <section
              className="forge-member-panel forge-member-membership"
              aria-labelledby="membership-heading"
            >
              <div className="forge-member-section-heading">
                <div>
                  <span className="forge-eyebrow">{MULTI_GYM_ENABLED?'PLATFORM ACCESS':'THE COMMITMENT'}</span>
                  <h2 id="membership-heading">{MULTI_GYM_ENABLED?'Platform subscription.':'Your membership.'}</h2>
                </div>
                <ForgeIcon name="bolt" size={24} />
              </div>
              <SectionState {...state("subscription")}>
                {subscription ? (
                  <>
                    <div className="forge-member-plan-title">
                      <h3>{subscription.planName}</h3>
                      <span className="forge-member-status">
                        <span />
                        {subscriptionLabel(subscription.status)}
                      </span>
                    </div>
                    {subscription.monthlyFee != null && (
                      <p className="forge-member-plan-price">
                        <span>PKR</span>{" "}
                        {Number(subscription.monthlyFee).toLocaleString()}{" "}
                        <small>/ month</small>
                      </p>
                    )}
                    <dl className="forge-member-plan-facts">
                      <div>
                        <dt>Check-in allowance</dt>
                        <dd>
                          {subscription.checkinsPerMonth != null
                            ? subscription.checkinsPerMonth + " per month"
                            : "Unlimited check-ins"}
                        </dd>
                      </div>
                      <div>
                        <dt>{subscription.status === "PendingPayment" ? "Requested on" : "Membership started"}</dt>
                        <dd>{dateText(subscription.startDate)}</dd>
                      </div>
                    </dl>
                    {subscription.status === "PendingPayment" && <p className="forge-member-notice">Payment has not been confirmed. Check-in benefits begin only after staff verifies receipt of your quoted payment. Contact the gym to arrange payment.</p>}
                    {subscription.endDate && <p>Benefits end: {dateText(subscription.endDate)} (exclusive).</p>}
                    {subscription.pendingRequest && <div className="forge-member-notice"><p>{subscription.pendingRequest.planName}: awaiting payment confirmation. Your current benefits remain unchanged.</p><button className="forge-text-button" disabled={cancelling} onClick={async()=>{setCancelling(true);try{await memberApi.post("/subscriptions/cancel",null,{params:{subscriptionId:subscription.pendingRequest.subscriptionId}});await load();}catch(e){setError(apiErrorMessage(e,"Could not cancel pending request."));}finally{setCancelling(false);}}}>Cancel pending request</button></div>}
                    <div className="forge-member-plan-actions">
                      <Link
                        to={subscription.status === "Expired" || subscription.status === "Cancelled" ? "/plans?renew=1" : "/plans"}
                        className="forge-button forge-button-primary"
                      >
                        {subscription.status === "Expired" || subscription.status === "Cancelled" ? "Renew membership" : "Change Plan"} <ForgeIcon size={16} />
                      </Link>
                      <button
                        className="forge-text-button"
                        onClick={() => setConfirmCancel(true)}
                        disabled={cancelling || confirmCancel || !["Active","PendingPayment"].includes(subscription.status)}
                      >
                        Cancel Subscription
                      </button>
                    </div>
                    {confirmCancel && (
                      <div
                        className="forge-member-cancel-confirm"
                        role="group"
                        aria-label="Confirm subscription cancellation"
                      >
                        <p>
                          {MULTI_GYM_ENABLED?'Cancel your platform subscription? Platform-plan benefits end; gym memberships remain with their gyms.':'Cancel your current membership? This ends access to member check-ins.'}
                        </p>
                        <div>
                          <button
                            className="forge-button forge-button-glass"
                            onClick={handleCancel}
                            disabled={cancelling}
                          >
                            {cancelling
                              ? "Cancelling…"
                              : "Confirm cancellation"}
                          </button>
                          <button
                            className="forge-text-button"
                            onClick={() => setConfirmCancel(false)}
                            disabled={cancelling}
                          >
                            Keep membership
                          </button>
                        </div>
                      </div>
                    )}
                  </>
                ) : (
                  <div className="forge-member-empty-plan">
                    <h3>
                      Your next chapter <em>starts here.</em>
                    </h3>
                    <p>
                      {MULTI_GYM_ENABLED?'You do not have an active TitanForge platform subscription. Your gym memberships are listed separately below.':"You don't have an active plan yet. Explore the available memberships and find your fit."}
                    </p>
                    <Link
                      to="/plans"
                      className="forge-button forge-button-primary"
                    >
                      View Plans <ForgeIcon size={18} />
                    </Link>
                  </div>
                )}
              </SectionState>
            </section>
            {MULTI_GYM_ENABLED&&<MemberGymMemberships key={String(member?.memberId??"none")}/>}
            {MULTI_GYM_ENABLED&&<Enrollment key={'enrollment-'+String(member?.memberId??'none')}/>}
            {MULTI_GYM_ENABLED&&<GymPayments key={'gym-payments-'+String(member?.memberId??'none')}/>}
            <MemberBilling />
            <section
              className="forge-member-panel"
              aria-labelledby="saved-heading"
            >
              <div className="forge-member-section-heading">
                <div>
                  <span className="forge-eyebrow">YOUR SHORTLIST</span>
                  <h2 id="saved-heading">Saved gyms.</h2>
                </div>
                <ForgeIcon name="heart" size={23} />
              </div>
              <SectionState {...state("savedGyms")}>
                {savedGyms.length ? (
                  <ul className="forge-member-saved-list">
                    {savedGyms.map((g) => (
                      <li key={g.gymId}>
                        <Link to={"/gyms/" + g.gymId}>
                          <span className="forge-member-location-icon">
                            <ForgeIcon name="pin" size={20} />
                          </span>
                          <span>
                            <strong>{g.gymName}</strong>
                            <small>{g.gymCity}</small>
                          </span>
                          <ForgeIcon size={19} />
                        </Link>
                      </li>
                    ))}
                  </ul>
                ) : (
                  <div className="forge-member-empty">
                    <p>
                      Keep your favourite training spaces close. Tap the heart
                      on a gym to save it here.
                    </p>
                    <Link to="/gyms" className="forge-text-link">
                      Find your gym <ForgeIcon size={16} />
                    </Link>
                  </div>
                )}
              </SectionState>
            </section>
            <section
              className="forge-member-panel"
              aria-labelledby="checkins-heading"
            >
              <div className="forge-member-section-heading">
                <div>
                  <span className="forge-eyebrow">THE WORK YOU PUT IN</span>
                  <h2 id="checkins-heading">Recent check-ins.</h2>
                </div>
                <ForgeIcon name="check" size={24} />
              </div>
              <SectionState {...state("checkins")}>
                {checkins.length ? (
                  <ol className="forge-member-history">
                    {checkins.map((c) => (
                      <li key={c.checkinId}>
                        <span
                          className="forge-member-history-dot"
                          aria-hidden="true"
                        />
                        <div>
                          <strong>{c.gymName}</strong>
                          <span>{c.gymCity}</span>
                        </div>
                        <time dateTime={c.checkinTime}>
                          {dateText(c.checkinTime)}
                          <small>
                            {Number.isNaN(new Date(c.checkinTime).getTime())
                              ? ""
                              : new Date(c.checkinTime).toLocaleTimeString(
                                  undefined,
                                  { hour: "2-digit", minute: "2-digit" },
                                )}
                          </small>
                        </time>
                      </li>
                    ))}
                  </ol>
                ) : (
                  <div className="forge-member-empty">
                    <p>
                      No check-ins yet. Visit a partner gym and scan its QR code
                      when you arrive.
                    </p>
                    <Link to="/gyms" className="forge-text-link">
                      Explore partner gyms <ForgeIcon size={16} />
                    </Link>
                  </div>
                )}
              </SectionState>
            </section>
          </div>
          <aside className="forge-member-sidebar">
            <section className="forge-member-panel forge-intel-account">
              <span className="forge-eyebrow">TITANFORGE FITNESS COACH</span>
              <h2>Your fitness coach.</h2>
              <p>Build a practical routine, understand each movement and plan your recovery. Personalized guidance works offline.</p>
              <Link to="/intelligence" className="forge-button forge-button-glass">Explore your coach <ForgeIcon name="bolt" size={16}/></Link>
            </section>
            <section
              className="forge-member-panel forge-member-profile"
              aria-labelledby="profile-heading"
            >
              <span className="forge-member-avatar" aria-hidden="true">
                {member?.fullName
                  ?.split(" ")
                  .filter(Boolean)
                  .slice(0, 2)
                  .map((word) => word[0])
                  .join("")}
              </span>
              <span className="forge-eyebrow">YOUR DETAILS</span>
              <h2 id="profile-heading">Member profile.</h2>
              <dl>
                <div>
                  <dt>Full name</dt>
                  <dd>{member?.fullName}</dd>
                </div>
                <div>
                  <dt>Email address</dt>
                  <dd>{member?.email}</dd>
                </div>
              </dl>
            </section>
            <section className="forge-member-next">
              <span className="forge-eyebrow">KEEP MOVING FORWARD</span>
              <h2>
                Find your
                <br />
                <em>next session.</em>
              </h2>
              <p>Revisit a favourite or discover somewhere new to train.</p>
              <Link to="/gyms" className="forge-button forge-button-glass">
                Explore gyms <ForgeIcon size={18} />
              </Link>
            </section>
          </aside>
        </div>
      </div>
    </PublicPage>
  );
}
