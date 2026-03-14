import React, { useCallback, useEffect, useState } from "react";
import { fetchUsers, fetchPosts, createUserFetch } from "./api/fetchApi.js";
import { axiosUsers, axiosPosts, deleteUserAxios } from "./api/axiosApi.js";
import localUsers from "./data/localUsers.json";
import Section from "./components/Section.jsx";
import UserList from "./components/UserList.jsx";
import PostList from "./components/PostList.jsx";
import UserActions from "./components/UserActions.jsx";

export default function App() {
  const [fetchUsersData, setFetchUsersData] = useState([]);
  const [fetchPostsData, setFetchPostsData] = useState([]);
  const [axiosUsersData, setAxiosUsersData] = useState([]);
  const [axiosPostsData, setAxiosPostsData] = useState([]);
  const [error, setError] = useState("");
  const [status, setStatus] = useState("");
  const [busy, setBusy] = useState(false);

  const loadFetchData = useCallback(async () => {
    const [users, posts] = await Promise.all([fetchUsers(), fetchPosts()]);
    setFetchUsersData(users);
    setFetchPostsData(posts);
  }, []);

  const loadAxiosData = useCallback(async () => {
    const [users, posts] = await Promise.all([axiosUsers(), axiosPosts()]);
    setAxiosUsersData(users);
    setAxiosPostsData(posts);
  }, []);

  const refreshAll = useCallback(async () => {
    await Promise.all([loadFetchData(), loadAxiosData()]);
  }, [loadFetchData, loadAxiosData]);

  useEffect(() => {
    let ignore = false;
    async function init() {
      try {
        await refreshAll();
      } catch (err) {
        if (!ignore) setError(String(err));
      }
    }
    init();
    return () => {
      ignore = true;
    };
  }, [refreshAll]);

  async function handleCreateUser(name, email) {
    if (!name || !email) {
      setError("Please enter name and email.");
      return;
    }
    setError("");
    setBusy(true);
    setStatus("Creating user via fetch...");
    try {
      await createUserFetch(name, email);
      await refreshAll();
      setStatus("User created.");
    } catch (err) {
      setError(String(err));
    } finally {
      setBusy(false);
    }
  }

  async function handleDeleteUser(id) {
    if (!id) {
      setError("Please enter a user id to delete.");
      return;
    }
    setError("");
    setBusy(true);
    setStatus("Deleting user via axios...");
    try {
      await deleteUserAxios(id);
      await refreshAll();
      setStatus("User deleted.");
    } catch (err) {
      setError(String(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="page">
      <header className="hero">
        <p className="eyebrow">React API Integration</p>
        <h1>Fetch API, Axios, and Local JSON</h1>
        <p className="subtitle">
          Three approaches to load and render data in React, powered by a tiny Java
          backend.
        </p>
      </header>

      {error && (
        <div className="error">
          <strong>Error:</strong> {error}
        </div>
      )}

      {status && !error && <div className="status">{status}</div>}

      <Section
        title="Fetch API"
        note="Calls the Java backend via native fetch."
      >
        <UserActions onCreate={handleCreateUser} onDelete={handleDeleteUser} busy={busy} />
        <UserList users={fetchUsersData} />
        <PostList posts={fetchPostsData} />
      </Section>

      <Section title="Axios" note="Calls the same backend via axios.">
        <UserList users={axiosUsersData} />
        <PostList posts={axiosPostsData} />
      </Section>

      <Section title="Local JSON" note="Imported directly from a local file.">
        <UserList users={localUsers} />
      </Section>
    </div>
  );
}
