import { useEffect, useRef, useState } from "react";
import { Link, NavLink, useLocation } from "react-router-dom";
import { useMemberAuth } from "../../context/MemberAuthContext";
import { useAuth } from "../../context/AuthContext";
import ForgeIcon from "./ForgeIcon";
import BrandWordmark from "./BrandWordmark";
export default function PublicNav() {
  const { member } = useMemberAuth();
  const { user } = useAuth();
  const [open, setOpen] = useState(false);
  const [scrolled, setScrolled] = useState(false);
  const toggle = useRef(null);
  const panel = useRef(null);
  const location = useLocation();
  useEffect(() => setOpen(false), [location.pathname, location.search]);
  useEffect(() => {
    const scroll = () => setScrolled(window.scrollY > 24);
    scroll();
    window.addEventListener("scroll", scroll, { passive: true });
    return () => window.removeEventListener("scroll", scroll);
  }, []);
  useEffect(() => {
    if (!open) return;
    const key = (e) => {
      if (e.key === "Escape") {
        setOpen(false);
        toggle.current?.focus();
      }
      if (e.key === "Tab") {
        const links = panel.current?.querySelectorAll("a");
        if (
          links?.length &&
          !e.shiftKey &&
          document.activeElement === links[links.length - 1]
        ) {
          e.preventDefault();
          toggle.current?.focus();
        }
        if (e.shiftKey && document.activeElement === toggle.current) {
          e.preventDefault();
          links?.[links.length - 1]?.focus();
        }
      }
    };
    document.addEventListener("keydown", key);
    return () => document.removeEventListener("keydown", key);
  }, [open]);
  const cls = ({ isActive }) =>
    "forge-nav-link" + (isActive ? " is-active" : "");
  return (
    <div className={"forge-nav-wrap" + (scrolled ? " is-scrolled" : "")}>
      <a className="forge-skip" href="#public-content">
        Skip to content
      </a>
      <header className="forge-nav">
        <Link className="forge-brand" to="/" aria-label="TitanForge home">
          <BrandWordmark />
        </Link>
        <button
          ref={toggle}
          className="forge-menu-toggle"
          aria-label={open ? "Close navigation" : "Open navigation"}
          aria-expanded={open}
          aria-controls="forge-navigation"
          onClick={() => setOpen(!open)}
        >
          <ForgeIcon name={open ? "close" : "menu"} />
        </button>
        <div
          ref={panel}
          id="forge-navigation"
          className={"forge-nav-panel" + (open ? " is-open" : "")}
        >
          <nav aria-label="Main navigation">
            <NavLink to="/" end className={cls}>
              Home
            </NavLink>
            <NavLink to="/gyms" className={cls}>
              Find a gym
            </NavLink>
            <NavLink to="/plans" className={cls}>
              Memberships
            </NavLink>
            <Link to={user ? "/admin" : "/login"} className="forge-nav-link">
              {user ? "Dashboard" : "Staff portal"}
            </Link>
          </nav>
          <div className="forge-nav-actions">
            {member ? (
              <Link
                className="forge-button forge-button-primary forge-button-small"
                to="/account"
              >
                My account <ForgeIcon size={16} />
              </Link>
            ) : (
              <>
                <Link to="/member-login" className="forge-nav-login">
                  Log in
                </Link>
                <Link
                  to="/signup"
                  className="forge-button forge-button-primary forge-button-small"
                >
                  Join the forge <ForgeIcon size={16} />
                </Link>
              </>
            )}
          </div>
        </div>
      </header>
    </div>
  );
}
