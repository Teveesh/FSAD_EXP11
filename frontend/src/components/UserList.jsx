import React from "react";

export default function UserList({ users }) {
  if (!users?.length) return <p className="muted">No users yet.</p>;
  return (
    <div className="list">
      {users.map((user) => (
        <div className="item" key={user.id}>
          <div className="item-title">{user.name}</div>
          <div className="item-sub">{user.email}</div>
        </div>
      ))}
    </div>
  );
}
