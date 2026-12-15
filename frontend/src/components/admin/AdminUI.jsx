import { useEffect, useRef, useState } from "react";
import ForgeIcon from "../public/ForgeIcon";

export function AdminHeader({
  title,
  description,
  action,
  eyebrow = "TITANFORGE / WORKSPACE",
}) {
  return (
    <header className="admin-page-header">
      <div>
        <span className="admin-eyebrow">{eyebrow}</span>
        <h1 className="panel-title">{title}</h1>
        <p className="panel-desc">{description}</p>
      </div>
      {action && <div className="admin-header-actions">{action}</div>}
    </header>
  );
}
export function TableTools({
  label,
  value,
  onChange,
  count,
  onRefresh,
  children,
}) {
  return (
    <div className="admin-table-tools">
      <div className="admin-filter">
        <ForgeIcon name="search" size={17} />
        <input
          aria-label={label}
          value={value}
          onChange={(e) => onChange(e.target.value)}
          placeholder={label}
          type="search"
        />
      </div>
      <div className="admin-table-options">
        {children}
        <span className="admin-result-count" role="status">
          {count} {count === 1 ? "record" : "records"}
        </span>
        <button
          className="btn btn-ghost btn-sm"
          onClick={onRefresh}
          aria-label="Refresh records"
        >
          <ForgeIcon name="refresh" size={15} />
        </button>
      </div>
    </div>
  );
}
export function TableLoading({ label = "Loading records" }) {
  return (
    <div className="admin-table-loading" role="status" aria-label={label}>
      <span className="tf-screen-reader">{label}</span>
      {[0, 1, 2, 3].map((n) => (
        <div key={n} aria-hidden="true">
          <span />
          <span />
          <span />
        </div>
      ))}
    </div>
  );
}
export function LoadError({ message, retry }) {
  return (
    <div className="admin-load-error" role="alert">
      <ForgeIcon name="shield" size={22} />
      <p>{message}</p>
      <button className="btn btn-ghost btn-sm" onClick={retry}>
        Retry
      </button>
    </div>
  );
}
export function FormHeading({ title, description }) {
  return (
    <div className="admin-form-heading">
      <span className="admin-form-icon">
        <ForgeIcon name="edit" size={18} />
      </span>
      <div>
        <h2>{title}</h2>
        <p>{description}</p>
      </div>
    </div>
  );
}

// Native modal supplies focus containment and Escape support. Cancellation is
// initially focused, and focus is returned to the triggering action on close.
function ConfirmDialog({ request, settle }) {
  const dialog = useRef(null);
  const cancel = useRef(null);
  useEffect(() => {
    const previous = document.activeElement;
    dialog.current.showModal();
    cancel.current?.focus();
    return () => {
      dialog.current?.close();
      if (previous?.isConnected) previous.focus();
    };
  }, []);
  return (
    <dialog
      ref={dialog}
      className="admin-confirm"
      aria-labelledby="admin-confirm-title"
      aria-describedby="admin-confirm-description"
      onCancel={(e) => {
        e.preventDefault();
        settle(false);
      }}
    >
      <span className="admin-confirm-icon">
        <ForgeIcon name="shield" size={24} />
      </span>
      <h2 id="admin-confirm-title">{request.title}</h2>
      <p id="admin-confirm-description">{request.description}</p>
      <div className="admin-confirm-actions">
        <button
          ref={cancel}
          className="btn btn-ghost"
          onClick={() => settle(false)}
        >
          Cancel
        </button>
        <button
          className={
            "btn " + (request.danger === false ? "btn-primary" : "btn-danger")
          }
          onClick={() => settle(true)}
        >
          {request.action || "Confirm"}
        </button>
      </div>
    </dialog>
  );
}
export function useConfirmation() {
  const [request, setRequest] = useState(null);
  const resolver = useRef(null);
  useEffect(
    () => () => {
      resolver.current?.(false);
      resolver.current = null;
    },
    [],
  );
  const settle = (accepted) => {
    const resolve = resolver.current;
    resolver.current = null;
    setRequest(null);
    resolve?.(accepted);
  };
  const confirm = (options) => {
    if (resolver.current) return Promise.resolve(false);
    return new Promise((resolve) => {
      resolver.current = resolve;
      setRequest(options);
    });
  };
  return {
    confirm,
    confirmation: request ? (
      <ConfirmDialog request={request} settle={settle} />
    ) : null,
  };
}
