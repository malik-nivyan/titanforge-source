import { NavLink, Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import BrandWordmark from "./public/BrandWordmark";
import ForgeIcon from "./public/ForgeIcon";
import {MULTI_GYM_ENABLED} from "../utils/gymTenancy";

const LINKS = [
  { to: "/admin/gym-payments", label: "Gym payment methods", icon: "card", roles: ["Admin", "Staff"] },
  { to: "/admin", label: "Overview", icon: "grid", roles: ["Admin", "Staff"] },
  {
    to: "/admin/members",
    label: "Members",
    icon: "users",
    roles: ["Admin", "Staff"],
  },
  {
    to: "/admin/memberships",
    label: "Memberships",
    icon: "card",
    roles: ["Admin"],
  },
  {
    to: "/admin/trainers",
    label: "Trainers",
    icon: "trainer",
    roles: ["Admin"],
  },
  {
    to: "/admin/payments",
    label: "Payments",
    icon: "card",
    roles: ["Admin", "Staff"],
  },
  {
    to: "/admin/search",
    label: "Search",
    icon: "search",
    roles: ["Admin", "Staff"],
  },
];
export default function Sidebar({
  collapsed,
  onToggle,
  mobile,
  open,
  onClose,
}) {
  const { user } = useAuth();
  const visible = [...LINKS,...(MULTI_GYM_ENABLED?[{to:"/admin/gym-tenancy",label:"Gym access",icon:"users",roles:["Admin"]}]:[])].filter((l) => l.roles.includes(user?.role));
  return (
    <aside
      id="admin-navigation"
      className="sidebar admin-sidebar"
      aria-label="Workspace navigation"
      role={mobile && open ? "dialog" : undefined}
      aria-modal={mobile && open ? true : undefined}
      aria-hidden={mobile && !open ? true : undefined}
      inert={mobile && !open ? "" : undefined}
    >
      <div className="admin-brand-row">
        <Link
          to="/admin"
          className="forge-brand admin-brand"
          aria-label="TitanForge workspace"
        >
          <BrandWordmark tagline={false} />
        </Link>
        <button
          className="admin-drawer-close admin-icon-button"
          onClick={onClose}
          aria-label="Close navigation"
        >
          <ForgeIcon name="close" size={19} />
        </button>
      </div>
      <span className="admin-nav-caption">GYM MANAGEMENT</span>
      <nav aria-label="Administrative navigation">
        {visible.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            end={link.to === "/admin"}
            onClick={() => {
              if (mobile) onClose();
            }}
            className={({ isActive }) =>
              "nav-link" + (isActive ? " active" : "")
            }
            title={collapsed ? link.label : undefined}
            aria-label={link.label}
          >
            <ForgeIcon name={link.icon} size={19} />
            <span>{link.label}</span>
          </NavLink>
        ))}
      </nav>
      <div className="nav-spacer" />
      <div className="admin-sidebar-foot">
        <Link to="/" className="nav-link" aria-label="Public website">
          <ForgeIcon name="arrow" size={18} />
          <span>Public website</span>
        </Link>
        <button
          className="admin-collapse-button"
          onClick={onToggle}
          aria-label={collapsed ? "Expand sidebar" : "Collapse sidebar"}
          aria-expanded={!collapsed}
        >
          <ForgeIcon name="chevron" size={17} />
          <span>Collapse sidebar</span>
        </button>
      </div>
    </aside>
  );
}
