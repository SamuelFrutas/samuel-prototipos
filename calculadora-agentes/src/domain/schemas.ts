import { z } from "zod";

export const agentIds = [
  "project-manager", "architect", "frontend-developer", "backend-developer",
  "tester", "code-reviewer", "judge",
] as const;

export const AgentIdSchema = z.enum(agentIds);
export type AgentId = z.infer<typeof AgentIdSchema>;

export const TaskStatusSchema = z.enum([
  "pending", "planned", "in_progress", "testing", "review",
  "judge", "rework", "approved", "blocked", "cancelled",
]);
export type TaskStatus = z.infer<typeof TaskStatusSchema>;

export const AgentFindingSchema = z.object({
  severity: z.enum(["info", "warning", "blocking"]),
  message: z.string().min(1),
  file: z.string().optional(),
});

export const AgentResponseSchema = z.object({
  summary: z.string().min(1),
  decisions: z.array(z.string()).default([]),
  filesChanged: z.array(z.string()).default([]),
  tests: z.array(z.object({
    name: z.string(),
    passed: z.boolean(),
    details: z.string().optional(),
  })).default([]),
  findings: z.array(AgentFindingSchema).default([]),
  approved: z.boolean().optional(),
  nextAction: z.string().optional(),
});
export type AgentResponse = z.infer<typeof AgentResponseSchema>;

export const TaskSchema = z.object({
  id: z.string().min(1),
  title: z.string().min(1),
  objective: z.string().min(1),
  acceptanceCriteria: z.array(z.string()).min(1),
  status: TaskStatusSchema.default("pending"),
  attempts: z.number().int().nonnegative().default(0),
});
export type Task = z.infer<typeof TaskSchema>;

export const RunConfigSchema = z.object({
  maxCorrectionCycles: z.number().int().min(0).max(3).default(3),
  // 3 preparatory calls + 4 calls for each of up to 4 implementation attempts.
  maxAgentCalls: z.number().int().positive().max(30).default(20),
  dryRun: z.boolean().default(true),
});
export type RunConfig = z.infer<typeof RunConfigSchema>;
