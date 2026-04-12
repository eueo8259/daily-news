import { useEffect, useState } from "react";

type Article = {
  provider: "OpenAI" | "Anthropic";
  contentType: "Research" | "News";
  title: string;
  source: string;
  summary: string;
  url: string;
  publishedAt: string | null;
};

type ProviderFilter = "All" | "OpenAI" | "Anthropic";
type ContentFilter = "All" | "Research" | "News";

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL ?? "";

function App() {
  const [articles, setArticles] = useState<Article[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [providerFilter, setProviderFilter] = useState<ProviderFilter>("All");
  const [contentFilter, setContentFilter] = useState<ContentFilter>("All");

  useEffect(() => {
    async function loadArticles() {
      try {
        setLoading(true);
        setError(null);

        const response = await fetch(`${apiBaseUrl}/api/articles`);
        if (!response.ok) {
          throw new Error(`Failed to load articles: ${response.status}`);
        }

        const articleData = (await response.json()) as Article[];
        setArticles(articleData);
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

  const visibleArticles =
    articles.filter((article) => {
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

  return (
    <main className="app-shell">
      <header className="page-header">
        <div>
          <p className="eyebrow">AI Daily News</p>
          <h1>Official AI articles, collected in one place.</h1>
          <p className="deck">
            OpenAI and Anthropic research and news articles are collected by the backend and shown
            here as a single reading list.
          </p>
        </div>

        <div className="stats-card">
          <p className="stats-label">Collected</p>
          <strong>{visibleArticles.length}</strong>
          <span>articles</span>
          <p className="stats-meta">Updated {formatIssueDate()}</p>
        </div>
      </header>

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
            The backend has not returned any official OpenAI or Anthropic documents yet.
          </p>
        </section>
      ) : null}

      {!loading && !error && articles.length > 0 ? (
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

          <div className="article-list">
            {visibleArticles.map((article) => (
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
                  <a href={article.url} target="_blank" rel="noreferrer">
                    Read official document
                  </a>
                </div>
              </article>
            ))}
          </div>

          {visibleArticles.length === 0 ? (
            <div className="state-box inline-state">
              <p className="state-title">No articles in this filter.</p>
              <p className="state-copy">Try switching between OpenAI, Anthropic, or the full list.</p>
            </div>
          ) : null}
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
