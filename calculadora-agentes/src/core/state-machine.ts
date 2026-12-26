import type { TaskStatus } from "../domain/schemas";

const transitions: Record<TaskStatus, TaskStatus[]> = {
  pending: ["planned", "cancelled"],
  planned: ["in_progress", "blocked", "cancelled"],
  in_progress: ["testing", "rework", "blocked", "cancelled"],
  testing: ["review", "rework", "blocked", "cancelled"],
  review: ["judge", "rework", "blocked", "cancelled"],
  judge: ["approved", "rework", "blocked", "cancelled"],
  rework: ["in_progress", "blocked", "cancelled"],
  approved: [],
  blocked: ["planned", "cancelled"],
  cancelled: [],
};

export class InvalidTaskTransitionError extends Error {
  constructor(from: TaskStatus, to: TaskStatus) {
    super(`Transição de tarefa não permitida: ${from} -> ${to}`);
    this.name = "InvalidTaskTransitionError";
  }
}

export function canTransition(from: TaskStatus, to: TaskStatus): boolean {
  return transitions[from].includes(to);
}

export function transitionTask(from: TaskStatus, to: TaskStatus): TaskStatus {
  if (!canTransition(from, to)) throw new InvalidTaskTransitionError(from, to);
  return to;
}
