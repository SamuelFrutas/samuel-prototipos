import { describe, expect, it } from "vitest";
import { canTransition, transitionTask } from "../src/core/state-machine";

describe("task state machine", () => {
  it("permite o fluxo de implementação e aprovação", () => {
    expect(transitionTask("pending", "planned")).toBe("planned");
    expect(transitionTask("planned", "in_progress")).toBe("in_progress");
    expect(transitionTask("in_progress", "testing")).toBe("testing");
    expect(transitionTask("testing", "review")).toBe("review");
    expect(transitionTask("review", "judge")).toBe("judge");
    expect(transitionTask("judge", "approved")).toBe("approved");
  });

  it("bloqueia transições inválidas", () => {
    expect(canTransition("pending", "approved")).toBe(false);
    expect(() => transitionTask("pending", "approved")).toThrow();
  });
});
