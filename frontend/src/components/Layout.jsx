import { Outlet, useLocation } from "react-router-dom";
import { useEffect, useRef, useState } from "react";
import { apiErrorMessage } from "../api/errors";
import Sidebar from "./Sidebar";
import ForgeIcon from "./public/ForgeIcon";
import { useAuth } from "../context/AuthContext";
import api from "../api/axios";
import {MULTI_GYM_ENABLED,resolveGymSelection} from "../utils/gymTenancy";
const TITLES = {
  "/admin/gym-payments": "Gym payment management",
  "/admin": "Overview",
  "/admin/members": "Members",
  "/admin/memberships": "Memberships",
  "/admin/trainers": "Trainers",
  "/admin/payments": "Payments",
  "/admin/search": "Search",
  "/admin/gym-tenancy": "Gym access",
};
function savedCollapse() {
  try {
    return localStorage.getItem("tf_admin_sidebar_collapsed") === "1";
  } catch {
    return false;
  }
}
export default function Layout() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const [error, setError] = useState("");
  const [loggingOut, setLoggingOut] = useState(false);
  const [collapsed, setCollapsed] = useState(savedCollapse);
  const [open, setOpen] = useState(false);
  const [mobile, setMobile] = useState(
    () => window.matchMedia("(max-width: 860px)").matches,
  );
  const [gymScope, setGymScope] = useState(null);
  const [scopeError, setScopeError] = useState("");
  const menu = useRef(null);
  const close = () => {
    setOpen(false);
    requestAnimationFrame(() => menu.current?.focus());
  };
  useEffect(() => {
    const media = window.matchMedia("(max-width: 860px)");
    const update = () => {
      setMobile(media.matches);
      if (!media.matches) setOpen(false);
    };
    media.addEventListener("change", update);
    return () => media.removeEventListener("change", update);
  }, []);
  useEffect(() => {
    setOpen(false);
  }, [location.pathname]);
  useEffect(() => {
    if (!MULTI_GYM_ENABLED || user?.role !== "Staff") { setGymScope(null); setScopeError(""); return; }
    let live = true;
    api.get("/gym-tenancy/scope").then(({data}) => {
      if (!live) return;
      if (!data.enabled) { setGymScope(null); return; }
      const stored = sessionStorage.getItem("tf_gym_id");
      const selected = resolveGymSelection(data,stored);
      if (selected != null) sessionStorage.setItem("tf_gym_id", String(selected));
      else sessionStorage.removeItem("tf_gym_id");
      setGymScope({...data, selectedGymId:selected});
      setScopeError("");
    }).catch(() => { if (live) setScopeError("Gym access settings are unavailable."); });
    return () => { live = false; };
  }, [user?.role, user?.username, location.pathname]);
  useEffect(() => {
    if (!mobile || !open) return;
    const previousOverflow = document.documentElement.style.overflow;
    document.documentElement.style.overflow = "hidden";
    const sidebar = document.getElementById("admin-navigation");
    const focusables = () =>
      [...sidebar.querySelectorAll("a, button")].filter(
        (e) => !e.disabled && e.getClientRects().length,
      );
    focusables()[0]?.focus();
    const onKey = (e) => {
      if (e.key === "Escape") close();
      if (e.key === "Tab") {
        const elements = focusables(),
          first = elements[0],
          last = elements.at(-1);
        if (e.shiftKey && document.activeElement === first) {
          e.preventDefault();
          last?.focus();
        } else if (!e.shiftKey && document.activeElement === last) {
          e.preventDefault();
          first?.focus();
        }
      }
    };
    document.addEventListener("keydown", onKey);
    return () => {
      document.documentElement.style.overflow = previousOverflow;
      document.removeEventListener("keydown", onKey);
    };
  }, [mobile, open]);
  const toggleCollapse = () =>
    setCollapsed((value) => {
      const next = !value;
      try {
        localStorage.setItem("tf_admin_sidebar_collapsed", next ? "1" : "0");
      } catch {}
      return next;
    });
  const handleLogout = async () => {
    if (loggingOut) return;
    setLoggingOut(true);
    setError("");
    try {
      await logout();
      sessionStorage.removeItem("tf_gym_id");
    } catch (failure) {
      setError(apiErrorMessage(failure, "Could not log out. Please retry."));
    } finally {
      setLoggingOut(false);
    }
  };
  return (
    <div
      className={
        "app-shell admin-site" +
        (collapsed ? " is-collapsed" : "") +
        (open ? " is-drawer-open" : "") +
        (gymScope?.enabled ? " has-gym-scope" : "")
      }
    >
      <a className="admin-skip-link" href="#admin-content">
        Skip to workspace content
      </a>
      <Sidebar
        collapsed={collapsed}
        onToggle={toggleCollapse}
        mobile={mobile}
        open={open}
        onClose={close}
      />
      {mobile && open && (
        <div
          className="admin-drawer-backdrop"
          aria-hidden="true"
          onClick={close}
        />
      )}
      <div
        className="main-panel"
        inert={mobile && open ? "" : undefined}
        aria-hidden={mobile && open ? true : undefined}
      >
        <header className="topbar">
          <div className="admin-topbar-heading">
            <button
              ref={menu}
              className="admin-menu-button admin-icon-button"
              onClick={() => setOpen(true)}
              aria-label="Open navigation"
              aria-controls="admin-navigation"
              aria-expanded={open}
            >
              <ForgeIcon name="menu" size={21} />
            </button>
            <span>
              Workspace <span aria-hidden="true">/</span>{" "}
              <strong>{TITLES[location.pathname] || "Management"}</strong>
            </span>
          </div>
          <div className="admin-account-controls">
            {gymScope?.enabled && <label className="admin-gym-scope"><span className="admin-visually-hidden">Active gym workspace</span><select aria-label="Active gym workspace" value={gymScope.selectedGymId??""} onChange={e=>{const id=e.target.value?Number(e.target.value):null;if(id==null)sessionStorage.removeItem("tf_gym_id");else sessionStorage.setItem("tf_gym_id",String(id));setGymScope(s=>({...s,selectedGymId:id}));}}><option value="">Choose gym</option>{gymScope.gyms.map(g=><option key={g.gymId} value={g.gymId}>{g.name}</option>)}</select></label>}
            <span className="admin-account-name">{user?.username}</span>
            <span className="role-pill">{user?.role}</span>
            <button
              className="btn btn-ghost btn-sm"
              onClick={handleLogout}
              disabled={loggingOut}
            >
              <ForgeIcon name="logout" size={15} />
              <span>{loggingOut ? "Logging out…" : "Log Out"}</span>
            </button>
          </div>
        </header>
        <main className="content" id="admin-content" tabIndex={-1}>
          {scopeError && <div className="alert alert-error" role="alert">{scopeError}</div>}
          {gymScope?.enabled && !gymScope.selectedGymId && <div className="alert alert-info" role="status">Select one of your assigned gym workspaces before opening its member or financial records.</div>}
          {error && (
            <div className="alert alert-error" role="alert">
              {error}
            </div>
          )}
          {MULTI_GYM_ENABLED && user?.role === 'Staff' && (!gymScope?.selectedGymId || scopeError)
            ? null
            : <Outlet key={MULTI_GYM_ENABLED ? `${user?.username}:${gymScope?.selectedGymId??'platform'}` : 'legacy'} />}
        </main>
      </div>
    </div>
  );
}
