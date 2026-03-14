import React, { useState } from "react";

export default function UserActions({ onCreate, onDelete, busy }) {
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [deleteId, setDeleteId] = useState("");

  return (
    <div className="actions">
      <form
        className="form"
        onSubmit={(e) => {
          e.preventDefault();
          onCreate(name, email);
        }}
      >
        <div className="form-title">Create User (fetch)</div>
        <div className="field">
          <label>Name</label>
          <input
            value={name}
            onChange={(e) => setName(e.target.value)}
            placeholder="Aarav"
            disabled={busy}
          />
        </div>
        <div className="field">
          <label>Email</label>
          <input
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="aarav@example.com"
            disabled={busy}
          />
        </div>
        <button type="submit" disabled={busy}>
          Add User
        </button>
      </form>

      <form
        className="form"
        onSubmit={(e) => {
          e.preventDefault();
          onDelete(deleteId);
        }}
      >
        <div className="form-title">Delete User (axios)</div>
        <div className="field">
          <label>User ID</label>
          <input
            value={deleteId}
            onChange={(e) => setDeleteId(e.target.value)}
            placeholder="1"
            disabled={busy}
          />
        </div>
        <button type="submit" disabled={busy}>
          Delete User
        </button>
      </form>
    </div>
  );
}
