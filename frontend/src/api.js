const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE_URL}${path}`, options);
  const contentType = response.headers.get("content-type") || "";
  const body = contentType.includes("application/json")
    ? await response.json()
    : null;

  if (!response.ok) {
    const message =
      body?.message || body?.detail || `Request failed (${response.status})`;
    throw new Error(message);
  }
  return body;
}

export async function uploadResume(file) {
  const formData = new FormData();
  formData.append("file", file);
  return request("/api/resumes/upload", {
    method: "POST",
    body: formData,
  });
}

export async function createJobDescription(title, description) {
  return request("/api/job-descriptions", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ title, description }),
  });
}

export async function matchResume(resumeId, jobDescriptionId) {
  return request("/api/matches", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ resumeId, jobDescriptionId }),
  });
}

export async function rankResumes(jobDescriptionId, resumeIds) {
  return request("/api/matches/rank", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ jobDescriptionId, resumeIds }),
  });
}

export async function getMatchHistory() {
  return request("/api/matches");
}
