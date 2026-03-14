const BASE_URL = "http://localhost:8080";

export async function fetchUsers() {
  const res = await fetch(`${BASE_URL}/api/users`);
  if (!res.ok) throw new Error(`Fetch users failed: ${res.status}`);
  return res.json();
}

export async function fetchPosts() {
  const res = await fetch(`${BASE_URL}/api/posts`);
  if (!res.ok) throw new Error(`Fetch posts failed: ${res.status}`);
  return res.json();
}

export async function createUserFetch(name, email) {
  const res = await fetch(`${BASE_URL}/api/users`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ name, email })
  });
  if (!res.ok) throw new Error(`Create user failed: ${res.status}`);
  return res.json();
}

export async function deleteUserFetch(id) {
  const res = await fetch(`${BASE_URL}/api/users/${id}`, {
    method: "DELETE"
  });
  if (!res.ok && res.status !== 204) {
    throw new Error(`Delete user failed: ${res.status}`);
  }
  return true;
}
