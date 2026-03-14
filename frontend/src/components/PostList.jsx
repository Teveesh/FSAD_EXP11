import React from "react";

export default function PostList({ posts }) {
  if (!posts?.length) return <p className="muted">No posts yet.</p>;
  return (
    <div className="list">
      {posts.map((post) => (
        <div className="item" key={post.id}>
          <div className="item-title">{post.title}</div>
          <div className="item-sub">{post.body}</div>
        </div>
      ))}
    </div>
  );
}
