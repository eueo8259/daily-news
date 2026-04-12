import { expect, test } from "@playwright/test";

const articles = [
  {
    provider: "OpenAI",
    contentType: "Research",
    title: "How we monitor internal coding agents for misalignment",
    source: "OpenAI Research",
    summary: "A research article about monitoring AI agents in internal deployments.",
    url: "https://openai.com/index/how-we-monitor-internal-coding-agents-misalignment/",
    publishedAt: "2026-04-09T10:15:30+09:00",
  },
  {
    provider: "Anthropic",
    contentType: "News",
    title: "How AI is transforming work at Anthropic",
    source: "Anthropic News",
    summary: "A news-style article about how teams use AI more effectively at Anthropic.",
    url: "https://www.anthropic.com/news/how-ai-is-transforming-work-at-anthropic",
    publishedAt: "2026-04-08T11:15:30+09:00",
  },
];

test("shows the collected official article list", async ({ page }) => {
  await page.route("**/api/articles", async (route) => {
    await route.fulfill({
      status: 200,
      contentType: "application/json",
      body: JSON.stringify(articles),
    });
  });

  await page.goto("/");

  await expect(page.getByRole("heading", { name: "Official AI articles, collected in one place." })).toBeVisible();
  await expect(page.getByRole("heading", { name: "Latest official articles" })).toBeVisible();
  await expect(page.getByText("OpenAI Research")).toBeVisible();
  await expect(page.getByText("Anthropic News")).toBeVisible();
});

test("filters the list by provider", async ({ page }) => {
  await page.route("**/api/articles", async (route) => {
    await route.fulfill({
      status: 200,
      contentType: "application/json",
      body: JSON.stringify(articles),
    });
  });

  await page.goto("/");
  await page.getByRole("button", { name: "Anthropic (1)" }).click();

  await expect(page.getByText("How AI is transforming work at Anthropic")).toBeVisible();
  await expect(page.getByText("How we monitor internal coding agents for misalignment")).toHaveCount(0);
});

test("filters the list by content type", async ({ page }) => {
  await page.route("**/api/articles", async (route) => {
    await route.fulfill({
      status: 200,
      contentType: "application/json",
      body: JSON.stringify(articles),
    });
  });

  await page.goto("/");
  await page.getByRole("button", { name: "News (1)" }).click();

  await expect(page.getByText("How AI is transforming work at Anthropic")).toBeVisible();
  await expect(page.getByText("How we monitor internal coding agents for misalignment")).toHaveCount(0);
});

test("updates filter counts based on the other active filter", async ({ page }) => {
  await page.route("**/api/articles", async (route) => {
    await route.fulfill({
      status: 200,
      contentType: "application/json",
      body: JSON.stringify(articles),
    });
  });

  await page.goto("/");
  await page.getByRole("button", { name: "Anthropic (1)" }).click();

  await expect(page.getByRole("button", { name: "Research (0)" })).toBeVisible();
  await expect(page.getByRole("button", { name: "News (1)" })).toBeVisible();
});

test("shows an error message when article loading fails", async ({ page }) => {
  await page.route("**/api/articles", async (route) => {
    await route.fulfill({
      status: 500,
      contentType: "application/json",
      body: JSON.stringify({ message: "failed" }),
    });
  });

  await page.goto("/");

  await expect(page.getByText("Failed to load articles: 500")).toBeVisible();
});

test("shows an empty state when no articles exist", async ({ page }) => {
  await page.route("**/api/articles", async (route) => {
    await route.fulfill({
      status: 200,
      contentType: "application/json",
      body: JSON.stringify([]),
    });
  });

  await page.goto("/");

  await expect(page.getByText("No articles collected yet.")).toBeVisible();
});
