import { expect, test } from "@playwright/test";

test("@real shows collected articles from the real backend and syncs save state", async ({
  page,
}) => {
  await page.goto("/");

  await expect(page.getByRole("heading", { name: "Latest articles" })).toBeVisible();
  await expect(page.getByRole("heading", { name: "Saved" })).toBeVisible();

  const featuredCard = page.locator(".article-feature");
  await expect(featuredCard).toBeVisible();

  const firstTitle = (await featuredCard.getByRole("heading").textContent()) ?? "";
  const saveButton = featuredCard.locator(".save-button");

  async function waitForSaveMutation(method: "POST" | "DELETE") {
    return page.waitForResponse((response) => {
      return (
        response.request().method() === method &&
        /\/api\/articles\/\d+\/save$/.test(response.url())
      );
    });
  }

  const initialLabel = (await saveButton.textContent())?.trim();

  if (initialLabel === "Saved") {
    const removeResponsePromise = waitForSaveMutation("DELETE");
    await saveButton.click();
    const removeResponse = await removeResponsePromise;
    expect(removeResponse.ok()).toBeTruthy();
    await expect(saveButton).toHaveText("Save");
  }

  const saveResponsePromise = waitForSaveMutation("POST");
  await saveButton.click();
  const saveResponse = await saveResponsePromise;
  expect(saveResponse.ok()).toBeTruthy();

  await expect(saveButton).toHaveText("Saved");
  await expect(page.locator(".saved-list")).toContainText(firstTitle);

  const cleanupResponsePromise = waitForSaveMutation("DELETE");
  await saveButton.click();
  const cleanupResponse = await cleanupResponsePromise;
  expect(cleanupResponse.ok()).toBeTruthy();

  await expect(saveButton).toHaveText("Save");
});
