import { useState, type FormEvent } from 'react';
import type { Project, User } from '../types';

interface Props {
  projects: Project[];
  activeProjectId: number | null;
  user: User;
  onSelect: (id: number) => void;
  onCreate: (name: string) => void;
  onSignOut: () => void;
}

export default function ProjectSidebar({
  projects,
  activeProjectId,
  user,
  onSelect,
  onCreate,
  onSignOut,
}: Props) {
  const [name, setName] = useState('');

  function submit(event: FormEvent) {
    event.preventDefault();
    const trimmed = name.trim();
    if (!trimmed) return;
    onCreate(trimmed);
    setName('');
  }

  return (
    <aside className="sidebar">
      <div className="brand">
        <span className="dot" />
        TaskFlow
      </div>

      <h2 className="section">Projects</h2>
      <ul className="project-list">
        {projects.map((project) => (
          <li key={project.id}>
            <button
              type="button"
              className={project.id === activeProjectId ? 'project active' : 'project'}
              onClick={() => onSelect(project.id)}
            >
              <span className="project-name">{project.name}</span>
              <span className="counts">
                {project.openTasks}/{project.openTasks + project.doneTasks}
              </span>
            </button>
          </li>
        ))}
        {projects.length === 0 && <li className="muted small">Nothing here yet.</li>}
      </ul>

      <form className="new-project" onSubmit={submit}>
        <input
          value={name}
          onChange={(event) => setName(event.target.value)}
          placeholder="New project"
          aria-label="New project name"
        />
        <button type="submit" className="primary small">
          Add
        </button>
      </form>

      <div className="account">
        <div>
          <div className="name">{user.displayName}</div>
          <div className="muted small">{user.email}</div>
        </div>
        <button type="button" className="link" onClick={onSignOut}>
          Sign out
        </button>
      </div>
    </aside>
  );
}
