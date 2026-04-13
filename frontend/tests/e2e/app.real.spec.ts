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

  const loadingState = page.getByText("아티클을 불러오는 중입니다.");
  await loadingState.waitFor({ state: "hidden" }).catch(() => undefined);

  await expect(page.getByRole("heading", { name: "최신 공식 아티클" })).toBeVisible();
  await expect(page.getByRole("button", { name: /OpenAI \(/ })).toBeVisible();
  await expect(page.getByRole("button", { name: /Anthropic \(/ })).toBeVisible();
  await expect(page.getByRole("button", { name: /리서치 \(/ })).toBeVisible();
  await expect(page.getByRole("button", { name: /뉴스 \(/ })).toBeVisible();

  const articles = page.locator(".article-card");
  const articleCount = await articles.count();

  if (articleCount > 0) {
    await expect(articles.first()).toBeVisible();
    await expect(articles.first().getByRole("link", { name: "원문 보기" })).toBeVisible();
    return;
  }

  await expect(page.getByText("아직 수집된 아티클이 없습니다.")).toBeVisible();
});
