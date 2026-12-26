function tokenize(source) {
  const compact = source.replace(/\s+/g, "").replace(/,/g, ".");
  const tokens = [];
  let index = 0;
  while (index < compact.length) {
    const char = compact[index];
    if ("+-*/()".includes(char)) {
      tokens.push(char);
      index += 1;
      continue;
    }
    if (/[0-9.]/.test(char)) {
      const start = index;
      let dots = 0;
      while (index < compact.length && /[0-9.]/.test(compact[index])) {
        if (compact[index] === ".") dots += 1;
        if (dots > 1) throw new Error("Número inválido");
        index += 1;
      }
      const raw = compact.slice(start, index);
      if (raw === ".") throw new Error("Número inválido");
      tokens.push(Number(raw));
      continue;
    }
    throw new Error("Expressão inválida");
  }
  return tokens;
}

export function evaluateExpression(source) {
  const tokens = tokenize(source);
  let position = 0;
  function parsePrimary() {
    const token = tokens[position];
    if (token === "+" || token === "-") {
      position += 1;
      const value = parsePrimary();
      return token === "-" ? -value : value;
    }
    if (token === "(") {
      position += 1;
      const value = parseSum();
      if (tokens[position] !== ")") throw new Error("Parênteses inválidos");
      position += 1;
      return value;
    }
    if (typeof token === "number") {
      position += 1;
      return token;
    }
    throw new Error("Expressão incompleta");
  }
  function parseProduct() {
    let value = parsePrimary();
    while (tokens[position] === "*" || tokens[position] === "/") {
      const operator = tokens[position++];
      const right = parsePrimary();
      if (operator === "/" && right === 0) throw new Error("Divisão por zero");
      value = operator === "*" ? value * right : value / right;
    }
    return value;
  }
  function parseSum() {
    let value = parseProduct();
    while (tokens[position] === "+" || tokens[position] === "-") {
      const operator = tokens[position++];
      const right = parseProduct();
      value = operator === "+" ? value + right : value - right;
    }
    return value;
  }
  if (tokens.length === 0) throw new Error("Digite uma conta");
  const value = parseSum();
  if (position !== tokens.length) throw new Error("Expressão inválida");
  if (!Number.isFinite(value)) throw new Error("Resultado inválido");
  return Number.parseFloat(value.toPrecision(12));
}

if (typeof document !== "undefined") {
  const resultView = document.querySelector("#result");
  const expressionView = document.querySelector("#expression");
  const keypad = document.querySelector(".keypad");
  let current = "0";
  let storedExpression = "";
  let justEvaluated = false;
  let errorState = false;
function format(value) {
  return new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 10 }).format(value);
}
function render() {
  resultView.textContent = errorState ? "Erro" : current;
  expressionView.textContent = storedExpression || "\u00a0";
}
function resetIfNeeded() {
  if (errorState || justEvaluated) {
    current = "0";
    storedExpression = "";
    errorState = false;
    justEvaluated = false;
  }
}
function appendNumber(number) {
  resetIfNeeded();
  current = current === "0" ? number : current.length < 24 ? current + number : current;
  render();
}
function appendDecimal() {
  resetIfNeeded();
  const lastNumber = current.split(/[+*/-]/).pop() ?? "";
  if (!lastNumber.includes(".")) current += lastNumber === "" ? "0." : ".";
  render();
}
function appendOperator(operator) {
  if (errorState) return;
  if (justEvaluated) storedExpression = "";
  justEvaluated = false;
  if (/[+*/-]$/.test(current)) current = current.slice(0, -1) + operator;
  else current += operator;
  render();
}
function calculate() {
  if (errorState) return;
  try {
    const answer = evaluateExpression(current);
    storedExpression = current.replace(/\*/g, " × ").replace(/\//g, " ÷ ").replace(/\+/g, " + ").replace(/-/g, " − ");
    current = String(answer);
    justEvaluated = true;
    render();
    resultView.textContent = format(answer);
  } catch (error) {
    errorState = true;
    storedExpression = error.message === "Divisão por zero" ? "Não é possível dividir por zero" : "Confira a expressão";
    render();
  }
}
function backspace() {
  if (errorState || justEvaluated) { current = "0"; storedExpression = ""; errorState = false; justEvaluated = false; }
  else current = current.length > 1 ? current.slice(0, -1) : "0";
  render();
}
function toggleSign() {
  resetIfNeeded();
  const match = current.match(/(\d*\.?\d+)$/);
  if (!match) {
    if (current === "0") current = "-0";
    else current += "-";
  } else {
    const start = match.index;
    const before = current.slice(0, start);
    const number = match[0];
    const unary = before.endsWith("-") && (before.length === 1 || "+-*/(".includes(before.at(-2)));
    current = unary ? before.slice(0, -1) + number : before + "-" + number;
  }
  render();
}
function clear() { current = "0"; storedExpression = ""; justEvaluated = false; errorState = false; render(); }
function handleAction(action) {
  if (action === "clear") clear();
  if (action === "decimal") appendDecimal();
  if (action === "equals") calculate();
  if (action === "backspace") backspace();
  if (action === "sign") toggleSign();
}
keypad.addEventListener("click", (event) => {
  const button = event.target.closest("button");
  if (!button) return;
  if (button.dataset.number !== undefined) appendNumber(button.dataset.number);
  else if (button.dataset.operator) appendOperator(button.dataset.operator);
  else if (button.dataset.action) handleAction(button.dataset.action);
});
document.addEventListener("keydown", (event) => {
  if (/^[0-9]$/.test(event.key)) appendNumber(event.key);
  else if (event.key === "." || event.key === ",") appendDecimal();
  else if (["+", "-", "*", "/"].includes(event.key)) appendOperator(event.key);
  else if (event.key === "Enter" || event.key === "=") { event.preventDefault(); calculate(); }
  else if (event.key === "Backspace") backspace();
  else if (event.key === "Escape" || event.key === "Delete") clear();
});
render();

}
