const API_URL = "http://localhost:8080/api/tasks";
const AUTH_URL = "http://localhost:8080/api/auth";

// Get the JWT token
function getToken() {
  return sessionStorage.getItem("jwtToken");
}

// Add authorization header to requests
function getHeaders(includeJson = true) {
  const headers = {};

  if (includeJson) {
    headers["Content-Type"] = "application/json";
  }

  const token = getToken();

  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  return headers;
}

// =========================
// LOGIN
// =========================

export async function login(email, password) {
  const response = await fetch(`${AUTH_URL}/login`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ email, password })
  });

  const data = await response.json();

  console.log("Login response keys:", Object.keys(data));
  console.log("Backend login message:", data.message);
  console.log("Token received:", Boolean(data.token));

  if (!response.ok) {
    throw new Error(data.message || "Login failed");
  }

  if (!data.token) {
    throw new Error("Login succeeded, but no token was received");
  }

  sessionStorage.setItem("jwtToken", data.token);

  console.log(
    "Token stored successfully:",
    Boolean(sessionStorage.getItem("jwtToken"))
  );

  return data;
}

// =========================
// REGISTER
// =========================

export async function register(name, email, password) {
  const response = await fetch(`${AUTH_URL}/register`, {
    method: "POST",
    headers: getHeaders(),
    body: JSON.stringify({ name, email, password })
  });

  if (!response.ok) {
    throw new Error("Registration failed");
  }

  return response.json();
}

// =========================
// LOGOUT
// =========================

export function logout() {
  sessionStorage.removeItem("jwtToken");
}

// =========================
// GET ALL TASKS
// =========================

export async function getTasks() {
  const response = await fetch(API_URL, {
    headers: getHeaders(false)
  });

  if (!response.ok) {
    throw new Error("Failed to fetch tasks");
  }

  return response.json();
}

// =========================
// CREATE TASK
// =========================

export async function createTask(task) {
  const response = await fetch(API_URL, {
    method: "POST",
    headers: getHeaders(),
    body: JSON.stringify(task)
  });

  if (!response.ok) {
    throw new Error("Failed to create task");
  }

  return response.json();
}

// =========================
// UPDATE TASK
// =========================

export async function updateTask(id, task) {
  const response = await fetch(`${API_URL}/${id}`, {
    method: "PUT",
    headers: getHeaders(),
    body: JSON.stringify(task)
  });

  if (!response.ok) {
    throw new Error("Failed to update task");
  }

  return response.json();
}

// =========================
// DELETE TASK
// =========================

export async function deleteTask(id) {
  const response = await fetch(`${API_URL}/${id}`, {
    method: "DELETE",
    headers: getHeaders(false)
  });

  if (!response.ok) {
    throw new Error("Failed to delete task");
  }
}