import { useState } from "react";
import ForgeIcon from "./ForgeIcon";

export default function PasswordField({ id, label = "Password", ...props }) {
  const [visible, setVisible] = useState(false);
  return (
    <div className="field forge-password-field">
      <label htmlFor={id}>{label}</label>
      <div className="forge-password-control">
        <input {...props} id={id} type={visible ? "text" : "password"} />
        <button
          type="button"
          onClick={() => setVisible((v) => !v)}
          aria-label={visible ? "Hide password" : "Show password"}
          aria-pressed={visible}
          aria-controls={id}
        >
          <ForgeIcon name={visible ? "eye-off" : "eye"} size={19} />
        </button>
      </div>
    </div>
  );
}
