import { useEffect, useState } from "react";

import {
  createJobDescription,
  getMatchHistory,
  matchResume,
  rankResumes,
  uploadResume,
} from "./api";
import Panel from "./components/Panel";
import RankingTable from "./components/RankingTable";
import ScoreCard from "./components/ScoreCard";
import SkillLists from "./components/SkillLists";

export default function App() {
  const [resumes, setResumes] = useState([]);
  const [jobDescription, setJobDescription] = useState(null);
  const [selectedResumeId, setSelectedResumeId] = useState("");
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [matchResult, setMatchResult] = useState(null);
  const [ranking, setRanking] = useState([]);
  const [history, setHistory] = useState([]);
  const [busy, setBusy] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    getMatchHistory()
      .then(setHistory)
      .catch(() => setHistory([]));
  }, []);

  async function handleUpload(event) {
    event.preventDefault();
    const files = Array.from(event.currentTarget.elements.files.files);
    if (!files.length) {
      setError("Choose one or more PDF or DOCX resumes.");
      return;
    }
    setBusy("Uploading resumes...");
    setError("");
    try {
      const uploaded = [];
      for (const file of files) {
        uploaded.push(await uploadResume(file));
      }
      setResumes((current) => [...current, ...uploaded]);
      setSelectedResumeId(uploaded[0].id);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setBusy("");
      event.currentTarget.reset();
    }
  }

  async function handleJobDescription(event) {
    event.preventDefault();
    setBusy("Creating job description...");
    setError("");
    try {
      const created = await createJobDescription(title, description);
      setJobDescription(created);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setBusy("");
    }
  }

  async function handleMatch() {
    if (!selectedResumeId || !jobDescription) {
      setError("Upload a resume and create a job description first.");
      return;
    }
    setBusy("Analyzing match...");
    setError("");
    try {
      const result = await matchResume(
        selectedResumeId,
        jobDescription.id,
      );
      setMatchResult(result);
      setHistory(await getMatchHistory());
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setBusy("");
    }
  }

  async function handleRank() {
    if (!jobDescription || !resumes.length) {
      setError("Upload resumes and create a job description first.");
      return;
    }
    setBusy("Ranking candidates...");
    setError("");
    try {
      const results = await rankResumes(
        jobDescription.id,
        resumes.map((resume) => resume.id),
      );
      setRanking(results);
      setHistory(await getMatchHistory());
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setBusy("");
    }
  }

  return (
    <div className="app-shell">
      <header className="hero">
        <div>
          <span className="brand">ResumeIQ</span>
          <h1>Turning resumes into intelligent hiring insights.</h1>
          <p>
            Advisory resume analysis based on technical evidence, transparent
            scoring, and explainable skill gaps.
          </p>
        </div>
        <div className="hero-stats">
          <div><strong>{resumes.length}</strong><span>Resumes</span></div>
          <div><strong>{history.length}</strong><span>Analyses</span></div>
        </div>
      </header>

      {error && <div className="alert" role="alert">{error}</div>}
      {busy && <div className="busy" role="status">{busy}</div>}

      <main>
        <div className="two-column">
          <Panel title="Upload resumes" eyebrow="Step 1">
            <form onSubmit={handleUpload}>
              <label htmlFor="resume-files">PDF or DOCX files</label>
              <input
                id="resume-files"
                name="files"
                type="file"
                accept=".pdf,.docx"
                multiple
              />
              <button type="submit" disabled={Boolean(busy)}>
                Upload resumes
              </button>
            </form>
            {resumes.length ? (
              <ul className="resume-list">
                {resumes.map((resume) => (
                  <li key={resume.id}>
                    <span>{resume.originalFilename}</span>
                    <small>{resume.characterCount} characters</small>
                  </li>
                ))}
              </ul>
            ) : (
              <p className="muted">No resumes uploaded yet.</p>
            )}
          </Panel>

          <Panel title="Create job description" eyebrow="Step 2">
            <form onSubmit={handleJobDescription}>
              <label htmlFor="job-title">Role title</label>
              <input
                id="job-title"
                value={title}
                onChange={(event) => setTitle(event.target.value)}
                required
              />
              <label htmlFor="job-description">Required skills and context</label>
              <textarea
                id="job-description"
                value={description}
                onChange={(event) => setDescription(event.target.value)}
                rows="6"
                required
              />
              <button type="submit" disabled={Boolean(busy)}>
                Save job description
              </button>
            </form>
          </Panel>
        </div>

        <Panel title="Analyze one resume" eyebrow="Step 3">
          <div className="analysis-controls">
            <label>
              Resume
              <select
                value={selectedResumeId}
                onChange={(event) => setSelectedResumeId(event.target.value)}
              >
                <option value="">Choose a resume</option>
                {resumes.map((resume) => (
                  <option value={resume.id} key={resume.id}>
                    {resume.originalFilename}
                  </option>
                ))}
              </select>
            </label>
            <div className="job-status">
              <span>Job description</span>
              <strong>
                {jobDescription?.title || "Create one in step 2"}
              </strong>
            </div>
            <button
              type="button"
              onClick={handleMatch}
              disabled={Boolean(busy)}
            >
              Analyze match
            </button>
          </div>
          <ScoreCard result={matchResult} />
          <SkillLists result={matchResult} />
        </Panel>

        <Panel title="Candidate ranking" eyebrow="Multi-resume view">
          <div className="ranking-actions">
            <p>
              Rank all uploaded resumes against the current job description.
            </p>
            <button
              type="button"
              onClick={handleRank}
              disabled={Boolean(busy)}
            >
              Rank candidates
            </button>
          </div>
          <RankingTable ranking={ranking} />
        </Panel>

        <Panel title="Previous match results" eyebrow="History">
          {history.length ? (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Overall</th>
                    <th>Skills matched</th>
                    <th>Skills missing</th>
                  </tr>
                </thead>
                <tbody>
                  {history.map((item) => (
                    <tr key={item.id}>
                      <td>{new Date(item.createdAt).toLocaleString()}</td>
                      <td>{item.overallMatchScore.toFixed(1)}</td>
                      <td>{item.matchedSkills.join(", ") || "None"}</td>
                      <td>{item.missingSkills.join(", ") || "None"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <div className="empty-state">No previous match results.</div>
          )}
        </Panel>
      </main>

      <footer>
        ResumeIQ is decision-support software and does not make hiring decisions.
      </footer>
    </div>
  );
}
