import { expect, test } from "@playwright/test";

test.beforeEach(async ({ page }) => {
  await page.goto("/");
});

test("calcula operações básicas pela tela", async ({ page }) => {
  await page.getByRole("button", { name: "7", exact: true }).click();
  await page.getByRole("button", { name: "Multiplicar" }).click();
  await page.getByRole("button", { name: "8", exact: true }).click();
  await page.getByRole("button", { name: "Calcular resultado" }).click();
  await expect(page.locator("#result")).toHaveText("56");
});

test("aceita decimal com vírgula", async ({ page }) => {
  await page.getByRole("button", { name: "1", exact: true }).click();
  await page.getByRole("button", { name: ",", exact: true }).click();
  await page.getByRole("button", { name: "5", exact: true }).click();
  await page.getByRole("button", { name: "Somar" }).click();
  await page.getByRole("button", { name: "2", exact: true }).click();
  await page.getByRole("button", { name: ",", exact: true }).click();
  await page.getByRole("button", { name: "5", exact: true }).click();
  await page.getByRole("button", { name: "Calcular resultado" }).click();
  await expect(page.locator("#result")).toHaveText("4");
});


test("divide números corretamente", async ({ page }) => {
  await page.getByRole("button", { name: "9", exact: true }).click();
  await page.getByRole("button", { name: "Dividir" }).click();
  await page.getByRole("button", { name: "2", exact: true }).click();
  await page.getByRole("button", { name: "Calcular resultado" }).click();
  await expect(page.locator("#result")).toHaveText("4,5");
});

test("realiza subtração", async ({ page }) => {
  await page.getByRole("button", { name: "9", exact: true }).click();
  await page.getByRole("button", { name: "Subtrair" }).click();
  await page.getByRole("button", { name: "1", exact: true }).click();
  await page.getByRole("button", { name: "2", exact: true }).click();
  await page.getByRole("button", { name: "Calcular resultado" }).click();
  await expect(page.locator("#result")).toHaveText("-3");
});

test("mostra mensagem ao tentar dividir por zero", async ({ page }) => {
  await page.getByRole("button", { name: "8", exact: true }).click();
  await page.getByRole("button", { name: "Dividir" }).click();
  await page.getByRole("button", { name: "0", exact: true }).click();
  await page.getByRole("button", { name: "Calcular resultado" }).click();
  await expect(page.locator("#result")).toHaveText("Erro");
  await expect(page.locator("#expression")).toContainText("zero");
});

test("limpa, apaga e continua a partir do resultado", async ({ page }) => {
  await page.getByRole("button", { name: "9", exact: true }).click();
  await page.getByRole("button", { name: "Apagar último dígito" }).click();
  await expect(page.locator("#result")).toHaveText("0");
  await page.getByRole("button", { name: "6", exact: true }).click();
  await page.getByRole("button", { name: "Calcular resultado" }).click();
  await page.getByRole("button", { name: "Somar" }).click();
  await page.getByRole("button", { name: "4", exact: true }).click();
  await page.getByRole("button", { name: "Calcular resultado" }).click();
  await expect(page.locator("#result")).toHaveText("10");
  await page.getByRole("button", { name: "AC" }).click();
  await expect(page.locator("#result")).toHaveText("0");
});

test("responde ao teclado físico", async ({ page }) => {
  await page.keyboard.type("12*3");
  await page.keyboard.press("Enter");
  await expect(page.locator("#result")).toHaveText("36");
  await page.keyboard.press("Escape");
  await expect(page.locator("#result")).toHaveText("0");
});

test("não cria rolagem horizontal em uma tela estreita", async ({ page }) => {
  await page.setViewportSize({ width: 320, height: 700 });
  const dimensions = await page.evaluate(() => ({
    viewport: document.documentElement.clientWidth,
    content: document.documentElement.scrollWidth
  }));
  expect(dimensions.content).toBeLessThanOrEqual(dimensions.viewport);
  await page.getByRole("button", { name: "2", exact: true }).click();
  await page.getByRole("button", { name: "Somar" }).click();
  await page.getByRole("button", { name: "3", exact: true }).click();
  await page.getByRole("button", { name: "Calcular resultado" }).click();
  await expect(page.locator("#result")).toHaveText("5");
});

test("permite resultado negativo", async ({ page }) => {
  await page.getByRole("button", { name: "5", exact: true }).click();
  await page.getByRole("button", { name: "Trocar sinal" }).click();
  await page.getByRole("button", { name: "Calcular resultado" }).click();
  await expect(page.locator("#result")).toHaveText("-5");
});
