import { useState, type FormEvent } from 'react';
import type { Project, Task, TaskPriority, TaskStatus } from '../types';
import TaskCard from './TaskCard';

const COLUMNS: { status: TaskStatus; label: string }[] = [
  { status: 'TODO', label: 'To do' },
  { status: 'IN_PROGRESS', label: 'In progress' },
  { status: 'DONE', label: 'Done' },
];

interface Props {
  project: Project;
  tasks: Task[];
  onAddTask: (title: string, priority: TaskPriority) => void;
  onMoveTask: (task: Task, status: TaskStatus) => void;
  onRemoveTask: (task: Task) => void;
}

export default function Board({ project, tasks, onAddTask, onMoveTask, onRemoveTask }: Props) {
  const [title, setTitle] = useState('');
  const [priority, setPriority] = useState<TaskPriority>('MEDIUM');

  function submit(event: FormEvent) {
    event.preventDefault();
    const trimmed = title.trim();
    if (!trimmed) return;
    onAddTask(trimmed, priority);
    setTitle('');
    setPriority('MEDIUM');
  }

  return (
    <div className="board-page">
      <header className="board-header">
        <div>
          <h1>{project.name}</h1>
          {project.description && <p className="muted">{project.description}</p>}
        </div>
        <span className="muted small">
          {project.doneTasks} of {project.doneTasks + project.openTasks} done
        </span>
      </header>

      <form className="composer" onSubmit={submit}>
        <input
          value={title}
          onChange={(event) => setTitle(event.target.value)}
          placeholder="What needs doing?"
          aria-label="New task title"
        />
        <select
          value={priority}
          onChange={(event) => setPriority(event.target.value as TaskPriority)}
          aria-label="Priority"
        >
          <option value="LOW">Low</option>
          <option value="MEDIUM">Medium</option>
          <option value="HIGH">High</option>
        </select>
        <button type="submit" className="primary">
          Add task
        </button>
      </form>

      <div className="columns">
        {COLUMNS.map((column) => {
          const items = tasks.filter((task) => task.status === column.status);
          return (
            <section key={column.status} className="column">
              <h2>
                {column.label} <span className="count">{items.length}</span>
              </h2>
              <div className="cards">
                {items.map((task) => (
                  <TaskCard
                    key={task.id}
                    task={task}
                    onMove={onMoveTask}
                    onRemove={onRemoveTask}
                  />
                ))}
                {items.length === 0 && <p className="muted small">Nothing here.</p>}
              </div>
            </section>
          );
        })}
      </div>
    </div>
  );
}
