import type { Task, TaskStatus } from '../types';

const ORDER: TaskStatus[] = ['TODO', 'IN_PROGRESS', 'DONE'];

interface Props {
  task: Task;
  onMove: (task: Task, status: TaskStatus) => void;
  onRemove: (task: Task) => void;
}

export default function TaskCard({ task, onMove, onRemove }: Props) {
  const index = ORDER.indexOf(task.status);
  const previous = index > 0 ? ORDER[index - 1] : null;
  const next = index < ORDER.length - 1 ? ORDER[index + 1] : null;

  return (
    <article className={`card priority-${task.priority.toLowerCase()}`}>
      <h3>{task.title}</h3>
      <div className="card-meta">
        <span className={`chip ${task.priority.toLowerCase()}`}>{task.priority.toLowerCase()}</span>
        {task.dueDate && <span className="muted small">due {task.dueDate}</span>}
      </div>
      <div className="card-actions">
        {previous && (
          <button type="button" onClick={() => onMove(task, previous)} title="Move left">
            ←
          </button>
        )}
        {next && (
          <button type="button" onClick={() => onMove(task, next)} title="Move right">
            →
          </button>
        )}
        <button type="button" className="danger" onClick={() => onRemove(task)} title="Delete">
          Delete
        </button>
      </div>
    </article>
  );
}
