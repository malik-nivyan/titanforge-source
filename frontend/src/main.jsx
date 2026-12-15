import React from "react";
import ReactDOM from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import App from "./App";
import "./styles/local-fonts.css";
import "./styles/index.css";
import "./styles/fusion.css";
import "./styles/public-pages.css";
import "./styles/editorial.css";
import "./styles/live-background.css";
import './styles/refinements.css';

ReactDOM.createRoot(document.getElementById("root")).render(
  <React.StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </React.StrictMode>,
);
