import { useCallback, useEffect, useState } from 'react';
import { api, storedToken, storeToken } from './api';
import type { AuthResponse, Project, Task, TaskPriority, TaskStatus, User } from './types';
import AuthForm from './components/AuthForm';
import ProjectSidebar from './components/ProjectSidebar';
import Board from './components/Board';

export default function App() {
  const [user, setUser] = useState<User | null>(null);
  const [projects, setProjects] = useState<Project[]>([]);
  const [activeProjectId, setActiveProjectId] = useState<number | null>(null);
  const [tasks, setTasks] = useState<Task[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [booting, setBooting] = useState(true);

  const loadProjects = useCallback(async () => {
    const list = await api.listProjects();
    setProjects(list);
    setActiveProjectId((current) => current ?? list[0]?.id ?? null);
    return list;
  }, []);

  // On first load: if a token is stored, check it still works.
  useEffect(() => {
    if (!storedToken()) {
      setBooting(false);
      return;
    }
    (async () => {
      try {
        setUser(await api.me());
        await loadProjects();
      } catch {
        storeToken(null);
      } finally {
        setBooting(false);
      }
    })();
  }, [loadProjects]);

  // Reload the board whenever the selected project changes.
  useEffect(() => {
    if (activeProjectId == null) {
      setTasks([]);
      return;
    }
    let cancelled = false;
    api
      .listTasks(activeProjectId)
      .then((list) => {
        if (!cancelled) setTasks(list);
      })
      .catch((problem) => setError(problem.message));
    return () => {
      cancelled = true;
    };
  }, [activeProjectId]);

  async function handleAuthenticated(auth: AuthResponse) {
    storeToken(auth.token);
    setUser(auth.user);
    setError(null);
    try {
      await loadProjects();
    } catch (problem) {
      setError((problem as Error).message);
    }
  }

  function signOut() {
    storeToken(null);
    setUser(null);
    setProjects([]);
    setTasks([]);
    setActiveProjectId(null);
  }

  async function addProject(name: string) {
    try {
      const created = await api.createProject(name, '');
      await loadProjects();
      setActiveProjectId(created.id);
    } catch (problem) {
      setError((problem as Error).message);
    }
  }

  async function addTask(title: string, priority: TaskPriority) {
    if (activeProjectId == null) return;
    try {
      const created = await api.createTask(activeProjectId, { title, priority });
      setTasks((current) => [created, ...current]);
      await loadProjects();
    } catch (problem) {
      setError((problem as Error).message);
    }
  }

  async function moveTask(task: Task, status: TaskStatus) {
    // Optimistic: the card moves immediately, then the server confirms.
    setTasks((current) => current.map((item) => (item.id === task.id ? { ...item, status } : item)));
    try {
      const updated = await api.updateTask(task.id, { status });
      setTasks((current) => current.map((item) => (item.id === updated.id ? updated : item)));
      await loadProjects();
    } catch (problem) {
      setError((problem as Error).message);
      setTasks((current) => current.map((item) => (item.id === task.id ? task : item)));
    }
  }

  async function removeTask(task: Task) {
    try {
      await api.deleteTask(task.id);
      setTasks((current) => current.filter((item) => item.id !== task.id));
      await loadProjects();
    } catch (problem) {
      setError((problem as Error).message);
    }
  }

  if (booting) {
    return <div className="centered">Loading…</div>;
  }

  if (!user) {
    return <AuthForm onAuthenticated={handleAuthenticated} />;
  }

  const activeProject = projects.find((project) => project.id === activeProjectId) ?? null;

  return (
    <div className="app">
      <ProjectSidebar
        projects={projects}
        activeProjectId={activeProjectId}
        user={user}
        onSelect={setActiveProjectId}
        onCreate={addProject}
        onSignOut={signOut}
      />
      <main className="main">
        {error && (
          <div className="banner" role="alert">
            {error}
            <button type="button" onClick={() => setError(null)} aria-label="Dismiss">
              ×
            </button>
          </div>
        )}
        {activeProject ? (
          <Board
            project={activeProject}
            tasks={tasks}
            onAddTask={addTask}
            onMoveTask={moveTask}
            onRemoveTask={removeTask}
          />
        ) : (
          <div className="empty">
            <h2>No projects yet</h2>
            <p>Create a project on the left to start adding tasks.</p>
          </div>
        )}
      </main>
    </div>
  );
}
