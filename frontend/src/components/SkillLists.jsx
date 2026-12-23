function SkillChips({ skills, type }) {
  if (!skills?.length) {
    return <p className="muted">No skills in this category.</p>;
  }
  return (
    <div className="chip-list">
      {skills.map((skill) => (
        <span className={`chip ${type}`} key={skill}>
          {skill}
        </span>
      ))}
    </div>
  );
}

export default function SkillLists({ result }) {
  if (!result) {
    return null;
  }
  return (
    <div className="skill-grid">
      <div>
        <h3>Matched skills</h3>
        <SkillChips skills={result.matchedSkills} type="matched" />
      </div>
      <div>
        <h3>Missing skills</h3>
        <SkillChips skills={result.missingSkills} type="missing" />
      </div>
    </div>
  );
}
