import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer } from "recharts";

const money = (n) =>
  "PKR " + Number(n || 0).toLocaleString("en-PK", { maximumFractionDigits: 0 });
export default function RevenueChart({ paid, pending }) {
  const data = [
    { name: "Paid", value: paid, color: "#FF5722" },
    { name: "Pending", value: pending, color: "#FFB14A" },
  ];
  const chartable =
    data.every((d) => Number.isFinite(d.value) && d.value >= 0) &&
    data.some((d) => d.value > 0);
  return (
    <div className="admin-revenue-visual">
      <div
        className="admin-chart-canvas"
        role="img"
        aria-label={
          "Payment totals: " +
          money(paid) +
          " paid; " +
          money(pending) +
          " pending."
        }
      >
        {chartable ? (
          <ResponsiveContainer width="100%" height={250}>
            <PieChart>
              <Pie
                data={data.filter((d) => d.value > 0)}
                dataKey="value"
                nameKey="name"
                innerRadius={73}
                outerRadius={103}
                paddingAngle={2}
                stroke="#14161C"
                strokeWidth={4}
                isAnimationActive={false}
              >
                {data
                  .filter((d) => d.value > 0)
                  .map((d) => (
                    <Cell key={d.name} fill={d.color} />
                  ))}
              </Pie>
              <Tooltip
                formatter={(value) => money(value)}
                contentStyle={{
                  background: "#1b1e26",
                  border: "1px solid #424752",
                  borderRadius: 8,
                  color: "#f5f5f5",
                  fontSize: 12,
                }}
                itemStyle={{ color: "#f5f5f5" }}
              />
            </PieChart>
          </ResponsiveContainer>
        ) : (
          <div className="admin-chart-empty">
            <span>No payment distribution</span>
            <p>
              {paid === 0 && pending === 0
                ? "Recorded paid and pending totals are zero."
                : "A proportional chart is not available for these totals."}
            </p>
          </div>
        )}
      </div>
      <dl className="admin-chart-legend">
        {data.map((d) => (
          <div key={d.name}>
            <dt>
              <span style={{ background: d.color }} />
              {d.name}
            </dt>
            <dd>{money(d.value)}</dd>
          </div>
        ))}
      </dl>
    </div>
  );
}
