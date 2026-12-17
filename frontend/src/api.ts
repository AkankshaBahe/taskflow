import type { AuthResponse, Project, Task, TaskPriority, TaskStatus, User } from './types';

const API_BASE = (import.meta.env.VITE_API_BASE as string | undefined) ?? 'http://localhost:8080';
const TOKEN_KEY = 'taskflow.token';

export function storedToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function storeToken(token: string | null) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
  }
}

/** Thrown for any non-2xx response, with the message the API sent back. */
export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
  ) {
    super(message);
  }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = storedToken();
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> | undefined),
  };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE}${path}`, { ...options, headers });

  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  const body = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const detail = body?.detail ?? body?.message ?? response.statusText;
    throw new ApiError(response.status, detail);
  }
  return body as T;
}

export const api = {
  register: (email: string, displayName: string, password: string) =>
    request<AuthResponse>('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({ email, displayName, password }),
    }),

  login: (email: string, password: string) =>
    request<AuthResponse>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),

  me: () => request<User>('/api/me'),

  listProjects: () => request<Project[]>('/api/projects'),

  createProject: (name: string, description: string) =>
    request<Project>('/api/projects', {
      method: 'POST',
      body: JSON.stringify({ name, description }),
    }),

  deleteProject: (projectId: number) =>
    request<void>(`/api/projects/${projectId}`, { method: 'DELETE' }),

  listTasks: (projectId: number) => request<Task[]>(`/api/projects/${projectId}/tasks`),

  createTask: (
    projectId: number,
    input: { title: string; priority: TaskPriority; dueDate?: string | null },
  ) =>
    request<Task>(`/api/projects/${projectId}/tasks`, {
      method: 'POST',
      body: JSON.stringify(input),
    }),

  updateTask: (taskId: number, patch: Partial<Pick<Task, 'status' | 'title' | 'priority' | 'dueDate'>>) =>
    request<Task>(`/api/tasks/${taskId}`, {
      method: 'PATCH',
      body: JSON.stringify(patch),
    }),

  deleteTask: (taskId: number) => request<void>(`/api/tasks/${taskId}`, { method: 'DELETE' }),
};

export type { TaskStatus };
