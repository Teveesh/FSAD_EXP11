import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080"
});

export async function axiosUsers() {
  const res = await api.get("/api/users");
  return res.data;
}

export async function axiosPosts() {
  const res = await api.get("/api/posts");
  return res.data;
}

export async function createUserAxios(name, email) {
  const res = await api.post("/api/users", { name, email });
  return res.data;
}

export async function deleteUserAxios(id) {
  await api.delete(`/api/users/${id}`);
  return true;
}
