import { expect, test } from "@playwright/test";

const articles = [
  {
    id: 1,
    title: "Getting started with GPT agent workflows",
    source: "openai.com",
    topic: "Agents & Workflow",
    level: "Beginner",
    summary: "Introduction to agent workflows for developers.",
    url: "https://openai.com/blog/agents-guide",
    publishedAt: "2026-04-09T10:15:30+09:00",
    saved: false,
  },
  {
    id: 2,
    title: "Advanced reasoning benchmark",
    source: "example.com",
    topic: "Models",
    level: "Advanced",
    summary: "Advanced evaluation benchmark for reasoning models.",
    url: "https://example.com/reasoning",
    publishedAt: "2026-04-09T11:15:30+09:00",
    saved: true,
  },
];

function setupApiRoutes() {
  let savedIds = new Set<number>(articles.filter((article) => article.saved).map((article) => article.id));

  return async ({ page }: { page: import("@playwright/test").Page }) => {
    await page.route("**/api/articles", async (route) => {
      if (route.request().method() !== "GET") {
        await route.fallback();
        return;
      }

      await route.fulfill({
        status: 200,
        contentType: "application/json",
        body: JSON.stringify(
          articles.map((article) => ({
            ...article,
            saved: savedIds.has(article.id),
          }))
        ),
      });
    });

    await page.route("**/api/articles/saved", async (route) => {
      await route.fulfill({
        status: 200,
        contentType: "application/json",
        body: JSON.stringify(
          articles
            .filter((article) => savedIds.has(article.id))
            .map((article) => ({ ...article, saved: true }))
        ),
      });
    });

    await page.route(/.*\/api\/articles\/(\d+)\/save$/, async (route) => {
      const match = route.request().url().match(/\/api\/articles\/(\d+)\/save$/);
      const articleId = Number(match?.[1]);
      const article = articles.find((item) => item.id === articleId);

      if (!article) {
        await route.fulfill({
          status: 404,
          contentType: "application/json",
          body: JSON.stringify({ message: "Article not found" }),
        });
        return;
      }

      if (route.request().method() === "POST") {
        savedIds.add(articleId);
      } else if (route.request().method() === "DELETE") {
        savedIds.delete(articleId);
      }

      await route.fulfill({
        status: 200,
        contentType: "application/json",
        body: JSON.stringify({
          ...article,
          saved: savedIds.has(articleId),
        }),
      });
    });
  };
}

test("shows curated and saved lists on first load", async ({ page }) => {
  await setupApiRoutes()({ page });

  await page.goto("/");

  await expect(page.getByRole("heading", { name: "선별된 아티클" })).toBeVisible();
  await expect(page.getByRole("heading", { name: "저장 목록" })).toBeVisible();
  await expect(
    page.getByRole("heading", { name: "Getting started with GPT agent workflows" })
  ).toBeVisible();
  await expect(
    page.locator(".saved-list").getByText("Advanced reasoning benchmark")
  ).toBeVisible();
});

test("adds an article to the saved list when save is clicked", async ({ page }) => {
  await setupApiRoutes()({ page });

  await page.goto("/");
  await page.getByRole("button", { name: "저장하기" }).first().click();

  await expect(page.getByRole("button", { name: "저장됨" }).first()).toBeVisible();
  await expect(page.locator(".saved-list")).toContainText("Getting started with GPT agent workflows");
});

test("removes a saved article from the saved list", async ({ page }) => {
  await setupApiRoutes()({ page });

  await page.goto("/");
  await page.locator(".saved-list").getByRole("button", { name: "제거" }).first().click();

  await expect(
    page.getByText("저장한 아티클이 아직 없습니다. 오른쪽 목록에서 필요한 글을 담아보세요.")
  ).toBeVisible();
});

test("shows an error message when article loading fails", async ({ page }) => {
  await page.route("**/api/articles", async (route) => {
    await route.fulfill({
      status: 500,
      contentType: "application/json",
      body: JSON.stringify({ message: "failed" }),
    });
  });

  await page.route("**/api/articles/saved", async (route) => {
    await route.fulfill({
      status: 200,
      contentType: "application/json",
      body: JSON.stringify([]),
    });
  });

  await page.goto("/");

  await expect(page.getByText("Failed to load curated articles: 500")).toBeVisible();
});

test("keeps both panels reachable on mobile width", async ({ page }) => {
  await setupApiRoutes()({ page });

  await page.goto("/");

  await expect(page.getByRole("heading", { name: "선별된 아티클" })).toBeVisible();
  await expect(page.getByRole("heading", { name: "저장 목록" })).toBeVisible();
  await expect(page.locator(".saved-panel")).toBeVisible();
});
