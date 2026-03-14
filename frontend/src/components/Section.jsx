import React from "react";

export default function Section({ title, note, children }) {
  return (
    <section className="card">
      <div className="card-head">
        <h2>{title}</h2>
        <p className="note">{note}</p>
      </div>
      <div className="card-body">{children}</div>
    </section>
  );
}
