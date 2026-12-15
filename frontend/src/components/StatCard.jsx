import ForgeIcon from "./public/ForgeIcon";
export default function StatCard({
  label,
  value,
  icon = "grid",
  note,
  color = "#ff875e",
}) {
  return (
    <article className="plate stat-card" style={{ "--accent-color": color }}>
      <div className="admin-stat-top">
        <h2 className="stat-label">{label}</h2>
        <span>
          <ForgeIcon name={icon} size={19} />
        </span>
      </div>
      <strong className="stat-value">{value}</strong>
      {note && <p className="admin-stat-note">{note}</p>}
    </article>
  );
}
