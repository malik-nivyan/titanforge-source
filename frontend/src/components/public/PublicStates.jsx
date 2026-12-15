import ForgeIcon from "./ForgeIcon";
export function PageState({ title, children, onRetry, action }) {
  return (
    <div className="forge-page-state" role={onRetry ? "alert" : "status"}>
      <span className="forge-state-icon">
        <ForgeIcon name={onRetry ? "shield" : "pin"} size={26} />
      </span>
      <h2>{title}</h2>
      {children && <p>{children}</p>}
      <div className="forge-state-actions">
        {onRetry && (
          <button
            type="button"
            className="forge-button forge-button-primary"
            onClick={onRetry}
          >
            Try again <ForgeIcon size={16} />
          </button>
        )}
        {action}
      </div>
    </div>
  );
}
export function CardSkeletons({ count = 3, label = "Loading gyms" }) {
  return (
    <div className="forge-gym-grid" role="status" aria-label={label}>
      {Array.from({ length: count }, (_, i) => (
        <div key={i} className="forge-skeleton" aria-hidden="true">
          <div />
          <span />
          <span />
        </div>
      ))}
    </div>
  );
}
