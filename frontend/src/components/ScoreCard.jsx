export default function ScoreCard({ result }) {
  if (!result) {
    return (
      <div className="empty-state">
        Run a match analysis to see the advisory score and explanation.
      </div>
    );
  }

  const score = Math.round(result.overallMatchScore);
  return (
    <div className="score-layout">
      <div
        className="score-ring"
        style={{ "--score-angle": `${score * 3.6}deg` }}
        aria-label={`Overall match score ${score} out of 100`}
      >
        <div>
          <strong>{score}</strong>
          <span>/ 100</span>
        </div>
      </div>
      <div className="score-details">
        <div className="score-row">
          <span>Skill coverage</span>
          <strong>{result.skillCoveragePercentage.toFixed(1)}%</strong>
        </div>
        <div className="meter">
          <span
            style={{ width: `${result.skillCoveragePercentage}%` }}
          />
        </div>
        <div className="score-row">
          <span>TF-IDF similarity</span>
          <strong>{result.textSimilarityScore.toFixed(1)}%</strong>
        </div>
        <div className="meter">
          <span style={{ width: `${result.textSimilarityScore}%` }} />
        </div>
        <p className="explanation">{result.explanation}</p>
      </div>
    </div>
  );
}
