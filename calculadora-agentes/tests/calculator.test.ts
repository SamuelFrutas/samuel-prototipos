import { describe, expect, it } from "vitest";
import { evaluateExpression } from "../web/app.js";

describe("evaluateExpression", () => {
  it("respeita a prioridade das operações", () => {
    expect(evaluateExpression("2+3*4")).toBe(14);
    expect(evaluateExpression("(2+3)*4")).toBe(20);
  });
  it("calcula operações e números decimais", () => {
    expect(evaluateExpression("10/4")).toBe(2.5);
    expect(evaluateExpression("1.5+2,5")).toBe(4);
    expect(evaluateExpression("9-12")).toBe(-3);
  });
  it("aceita sinal unário e parênteses", () => {
    expect(evaluateExpression("-5+2")).toBe(-3);
    expect(evaluateExpression("-(2+3)*2")).toBe(-10);
  });
  it("impede divisão por zero", () => {
    expect(() => evaluateExpression("10/0")).toThrow("Divisão por zero");
  });
  it("rejeita expressões incompletas ou inválidas", () => {
    expect(() => evaluateExpression("2+")).toThrow();
    expect(() => evaluateExpression("2+abc")).toThrow();
    expect(() => evaluateExpression("")).toThrow();
  });
});
