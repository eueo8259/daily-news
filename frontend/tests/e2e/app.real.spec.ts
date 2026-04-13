import { expect, test } from "@playwright/test";

test("@real shows collected articles from the real backend", async ({ page }) => {
  const articlesResponse = page.waitForResponse((response) =>
    response.url().includes("/api/articles") && response.request().method() === "GET",
  );
  const likedResponse = page.waitForResponse((response) =>
    response.url().includes("/api/articles/liked") && response.request().method() === "GET",
  );

  await page.goto("/");
  await Promise.all([articlesResponse, likedResponse]);

  const loadingState = page.getByText("Loading articles.");
  await loadingState.waitFor({ state: "hidden" }).catch(() => undefined);

  await expect(page.getByRole("heading", { name: "Latest official articles" })).toBeVisible();
  await expect(page.getByRole("button", { name: /OpenAI \(/ })).toBeVisible();
  await expect(page.getByRole("button", { name: /Anthropic \(/ })).toBeVisible();
  await expect(page.getByRole("button", { name: /Research \(/ })).toBeVisible();
  await expect(page.getByRole("button", { name: /News \(/ })).toBeVisible();

  const articles = page.locator(".article-card");
  const articleCount = await articles.count();

  if (articleCount > 0) {
    await expect(articles.first()).toBeVisible();
    await expect(articles.first().getByRole("link", { name: "Read official document" })).toBeVisible();
    return;
  }

  await expect(page.getByText("No articles collected yet.")).toBeVisible();
});
