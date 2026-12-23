export default function RankingTable({ ranking }) {
  if (!ranking?.length) {
    return (
      <div className="empty-state">
        Rank uploaded resumes after creating a job description.
      </div>
    );
  }

  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Rank</th>
            <th>Resume</th>
            <th>Overall</th>
            <th>Skill coverage</th>
            <th>Missing skills</th>
          </tr>
        </thead>
        <tbody>
          {ranking.map((item) => (
            <tr key={item.id}>
              <td><strong>#{item.rank}</strong></td>
              <td>{item.resumeId}</td>
              <td>{item.overallMatchScore.toFixed(1)}</td>
              <td>{item.skillCoveragePercentage.toFixed(1)}%</td>
              <td>{item.missingSkills.join(", ") || "None"}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
