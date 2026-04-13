import { useEffect, useState } from "react";

type Article = {
  provider: "OpenAI" | "Anthropic";
  contentType: "Research" | "News";
  title: string;
  source: string;
  summary: string;
  url: string;
  publishedAt: string | null;
  liked: boolean;
};

type ProviderFilter = "All" | "OpenAI" | "Anthropic";
type ContentFilter = "All" | "Research" | "News";
type PageView = "articles" | "liked";

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL ?? "";

function App() {
  const [articles, setArticles] = useState<Article[]>([]);
  const [likedArticles, setLikedArticles] = useState<Article[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [likeBusyUrl, setLikeBusyUrl] = useState<string | null>(null);
  const [pageView, setPageView] = useState<PageView>("articles");
  const [providerFilter, setProviderFilter] = useState<ProviderFilter>("All");
  const [contentFilter, setContentFilter] = useState<ContentFilter>("All");

  useEffect(() => {
    async function loadArticles() {
      try {
        setLoading(true);
        setError(null);

        const [articlesResponse, likedResponse] = await Promise.all([
          fetch(`${apiBaseUrl}/api/articles`),
          fetch(`${apiBaseUrl}/api/articles/liked`),
        ]);

        if (!articlesResponse.ok) {
          throw new Error(`Failed to load articles: ${articlesResponse.status}`);
        }
        if (!likedResponse.ok) {
          throw new Error(`Failed to load liked articles: ${likedResponse.status}`);
        }

        const articleData = (await articlesResponse.json()) as Article[];
        const likedArticleData = (await likedResponse.json()) as Article[];
        setArticles(articleData);
        setLikedArticles(likedArticleData.map((article) => ({ ...article, liked: true })));
      } catch (caughtError) {
        const message =
          caughtError instanceof Error
            ? caughtError.message
            : "We could not load the article list.";
        setError(message);
      } finally {
        setLoading(false);
      }
    }

    void loadArticles();
  }, []);

  const visibleArticles = articles.filter((article) => {
    const matchesProvider =
      providerFilter === "All" ? true : article.provider === providerFilter;
    const matchesContent =
      contentFilter === "All" ? true : article.contentType === contentFilter;
    return matchesProvider && matchesContent;
  });

  const providerScopedArticles = articles.filter((article) =>
    contentFilter === "All" ? true : article.contentType === contentFilter,
  );
  const contentScopedArticles = articles.filter((article) =>
    providerFilter === "All" ? true : article.provider === providerFilter,
  );

  const openAiCount = providerScopedArticles.filter((article) => article.provider === "OpenAI").length;
  const anthropicCount = providerScopedArticles.filter((article) => article.provider === "Anthropic").length;
  const researchCount = contentScopedArticles.filter((article) => article.contentType === "Research").length;
  const newsCount = contentScopedArticles.filter((article) => article.contentType === "News").length;
  const featuredArticle = visibleArticles[0] ?? null;
  const secondaryArticles = visibleArticles.slice(1);

  async function toggleLike(article: Article) {
    try {
      setLikeBusyUrl(article.url);

      if (article.liked) {
        const response = await fetch(
          `${apiBaseUrl}/api/articles/liked?url=${encodeURIComponent(article.url)}`,
          { method: "DELETE" },
        );
        if (!response.ok) {
          throw new Error(`Failed to remove like: ${response.status}`);
        }

        setArticles((current) =>
          current.map((currentArticle) =>
            currentArticle.url === article.url ? { ...currentArticle, liked: false } : currentArticle,
          ),
        );
        setLikedArticles((current) => current.filter((currentArticle) => currentArticle.url !== article.url));
        return;
      }

      const response = await fetch(`${apiBaseUrl}/api/articles/liked`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          provider: article.provider,
          contentType: article.contentType,
          title: article.title,
          source: article.source,
          summary: article.summary,
          url: article.url,
          publishedAt: article.publishedAt,
        }),
      });

      if (!response.ok) {
        throw new Error(`Failed to save like: ${response.status}`);
      }

      const likedArticle = (await response.json()) as Article;
      const normalizedLikedArticle = { ...likedArticle, liked: true };

      setArticles((current) =>
        current.map((currentArticle) =>
          currentArticle.url === article.url ? { ...currentArticle, liked: true } : currentArticle,
        ),
      );
      setLikedArticles((current) => {
        const withoutDuplicate = current.filter((currentArticle) => currentArticle.url !== article.url);
        return [normalizedLikedArticle, ...withoutDuplicate];
      });
    } catch (caughtError) {
      const message =
        caughtError instanceof Error ? caughtError.message : "We could not update the liked articles.";
      setError(message);
    } finally {
      setLikeBusyUrl(null);
    }
  }

  return (
    <main className="app-shell">
      <header className="page-header">
        <div className="hero-panel">
          <div className="hero-copy">
            <p className="eyebrow">AI Daily News</p>
            <h1>Official AI articles, collected in one place.</h1>
            <p className="deck">
              A reading desk for recent OpenAI and Anthropic research and news, with a saved list
              you can keep and revisit later.
            </p>
          </div>

          <div className="hero-aside">
            <div className="stats-card">
              <p className="stats-label">Today&apos;s board</p>
              <div className="stats-grid">
                <div>
                  <strong>{visibleArticles.length}</strong>
                  <span>in view</span>
                </div>
                <div>
                  <strong>{likedArticles.length}</strong>
                  <span>liked</span>
                </div>
                <div>
                  <strong>{researchCount}</strong>
                  <span>research</span>
                </div>
              </div>
              <p className="stats-meta">Updated {formatIssueDate()} · News {newsCount}</p>
            </div>

            <div className="edition-card">
              <p className="section-label">Source split</p>
              <div className="edition-row">
                <span>OpenAI</span>
                <strong>{openAiCount}</strong>
              </div>
              <div className="edition-row">
                <span>Anthropic</span>
                <strong>{anthropicCount}</strong>
              </div>
            </div>
          </div>
        </div>
      </header>

      <nav className="page-tabs" aria-label="Article views">
        <button
          type="button"
          className={pageView === "articles" ? "page-tab is-active" : "page-tab"}
          onClick={() => setPageView("articles")}
        >
          All articles
        </button>
        <button
          type="button"
          className={pageView === "liked" ? "page-tab is-active" : "page-tab"}
          onClick={() => setPageView("liked")}
        >
          Liked articles ({likedArticles.length})
        </button>
      </nav>

      {loading ? (
        <section className="state-box">
          <p className="state-title">Loading articles.</p>
          <p className="state-copy">The latest official articles are being prepared.</p>
        </section>
      ) : null}

      {error ? (
        <section className="state-box state-box-error">
          <p className="state-title">The list could not be loaded.</p>
          <p className="state-copy">{error}</p>
        </section>
      ) : null}

      {!loading && !error && articles.length === 0 ? (
        <section className="state-box">
          <p className="state-title">No articles collected yet.</p>
          <p className="state-copy">
            The backend has not returned any official OpenAI or Anthropic articles yet.
          </p>
        </section>
      ) : null}

      {!loading && !error && articles.length > 0 && pageView === "articles" ? (
        <section className="article-section">
          <div className="section-head">
            <div>
              <p className="section-label">Collected list</p>
              <h2>Latest official articles</h2>
            </div>
            <div className="filters">
              <div className="filter-row" role="tablist" aria-label="Provider filter">
                <button
                  type="button"
                  className={providerFilter === "All" ? "filter-chip is-active" : "filter-chip"}
                  onClick={() => setProviderFilter("All")}
                >
                  All ({articles.length})
                </button>
                <button
                  type="button"
                  className={providerFilter === "OpenAI" ? "filter-chip is-active" : "filter-chip"}
                  onClick={() => setProviderFilter("OpenAI")}
                >
                  OpenAI ({openAiCount})
                </button>
                <button
                  type="button"
                  className={providerFilter === "Anthropic" ? "filter-chip is-active" : "filter-chip"}
                  onClick={() => setProviderFilter("Anthropic")}
                >
                  Anthropic ({anthropicCount})
                </button>
              </div>
              <div className="filter-row" role="tablist" aria-label="Content type filter">
                <button
                  type="button"
                  className={contentFilter === "All" ? "filter-chip is-active" : "filter-chip"}
                  onClick={() => setContentFilter("All")}
                >
                  All types ({articles.length})
                </button>
                <button
                  type="button"
                  className={contentFilter === "Research" ? "filter-chip is-active" : "filter-chip"}
                  onClick={() => setContentFilter("Research")}
                >
                  Research ({researchCount})
                </button>
                <button
                  type="button"
                  className={contentFilter === "News" ? "filter-chip is-active" : "filter-chip"}
                  onClick={() => setContentFilter("News")}
                >
                  News ({newsCount})
                </button>
              </div>
            </div>
          </div>

          {featuredArticle ? (
            <article className="article-card article-card-featured" key={featuredArticle.url}>
              <div className="meta-row">
                <span className="provider-tag">{featuredArticle.provider}</span>
                <span className="content-tag">{featuredArticle.contentType}</span>
                <span className="source-badge">{featuredArticle.source}</span>
                <span>{formatPublishedAt(featuredArticle.publishedAt)}</span>
              </div>

              <div className="feature-layout">
                <div>
                  <p className="feature-label">Lead article</p>
                  <h3>{featuredArticle.title}</h3>
                </div>

                <div className="feature-side">
                  <p className="summary">{featuredArticle.summary}</p>
                  <div className="card-actions">
                    <button
                      type="button"
                      className={featuredArticle.liked ? "like-button is-active" : "like-button"}
                      onClick={() => void toggleLike(featuredArticle)}
                      disabled={likeBusyUrl === featuredArticle.url}
                    >
                      {featuredArticle.liked ? "Unlike" : "Like"}
                    </button>
                    <a href={featuredArticle.url} target="_blank" rel="noreferrer">
                      Read official document
                    </a>
                  </div>
                </div>
              </div>
            </article>
          ) : null}

          {secondaryArticles.length > 0 ? (
            <div className="article-list article-list-grid">
              {secondaryArticles.map((article) => (
                <article className="article-card" key={article.url}>
                  <div className="meta-row">
                    <span className="provider-tag">{article.provider}</span>
                    <span className="content-tag">{article.contentType}</span>
                    <span className="source-badge">{article.source}</span>
                    <span>{formatPublishedAt(article.publishedAt)}</span>
                  </div>

                  <h3>{article.title}</h3>
                  <p className="summary">{article.summary}</p>

                  <div className="card-actions">
                    <button
                      type="button"
                      className={article.liked ? "like-button is-active" : "like-button"}
                      onClick={() => void toggleLike(article)}
                      disabled={likeBusyUrl === article.url}
                    >
                      {article.liked ? "Unlike" : "Like"}
                    </button>
                    <a href={article.url} target="_blank" rel="noreferrer">
                      Read official document
                    </a>
                  </div>
                </article>
              ))}
            </div>
          ) : null}

          {visibleArticles.length === 0 ? (
            <div className="state-box inline-state">
              <p className="state-title">No articles in this filter.</p>
              <p className="state-copy">Try switching between OpenAI, Anthropic, or the full list.</p>
            </div>
          ) : null}
        </section>
      ) : null}

      {!loading && !error && pageView === "liked" ? (
        <section className="article-section liked-section">
          <div className="section-head">
            <div>
              <p className="section-label">Saved list</p>
              <h2>Liked articles</h2>
            </div>
          </div>

          {likedArticles.length === 0 ? (
            <div className="state-box inline-state">
              <p className="state-title">No liked articles yet.</p>
              <p className="state-copy">Use the like button on any article you want to keep.</p>
            </div>
          ) : (
            <div className="article-list article-list-grid">
              {likedArticles.map((article) => (
                <article className="article-card" key={`liked-${article.url}`}>
                  <div className="meta-row">
                    <span className="provider-tag">{article.provider}</span>
                    <span className="content-tag">{article.contentType}</span>
                    <span className="source-badge">{article.source}</span>
                    <span>{formatPublishedAt(article.publishedAt)}</span>
                  </div>

                  <h3>{article.title}</h3>
                  <p className="summary">{article.summary}</p>

                  <div className="card-actions">
                    <button
                      type="button"
                      className="like-button is-active"
                      onClick={() => void toggleLike(article)}
                      disabled={likeBusyUrl === article.url}
                    >
                      Unlike
                    </button>
                    <a href={article.url} target="_blank" rel="noreferrer">
                      Read official document
                    </a>
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>
      ) : null}
    </main>
  );
}

function formatPublishedAt(value: string | null) {
  if (!value) {
    return "No date";
  }

  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return "No date";
  }

  return new Intl.DateTimeFormat("en-US", {
    month: "short",
    day: "numeric",
  }).format(date);
}

function formatIssueDate() {
  return new Intl.DateTimeFormat("en-US", {
    weekday: "short",
    month: "short",
    day: "numeric",
  }).format(new Date());
}

export default App;
