import { useEffect, useState } from "react";

type Article = {
  id: number;
  title: string;
  source: string;
  topic: string;
  level: string;
  summary: string;
  url: string;
  publishedAt: string | null;
  saved: boolean;
};

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL ?? "";

function App() {
  const [articles, setArticles] = useState<Article[]>([]);
  const [savedArticles, setSavedArticles] = useState<Article[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    async function loadArticles() {
      try {
        setLoading(true);
        setError(null);

        const [articlesResponse, savedResponse] = await Promise.all([
          fetch(`${apiBaseUrl}/api/articles`),
          fetch(`${apiBaseUrl}/api/articles/saved`),
        ]);

        if (!articlesResponse.ok) {
          throw new Error(`Failed to load articles: ${articlesResponse.status}`);
        }

        if (!savedResponse.ok) {
          throw new Error(`Failed to load saved articles: ${savedResponse.status}`);
        }

        const [articleData, savedData] = (await Promise.all([
          articlesResponse.json(),
          savedResponse.json(),
        ])) as [Article[], Article[]];

        setArticles(articleData);
        setSavedArticles(savedData);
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

  async function toggleSavedArticle(article: Article) {
    try {
      setError(null);

      const method = article.saved ? "DELETE" : "POST";
      const response = await fetch(`${apiBaseUrl}/api/articles/${article.id}/save`, {
        method,
      });

      if (!response.ok) {
        throw new Error("We could not update the saved list.");
      }

      const updatedArticle = (await response.json()) as Article;

      setArticles((current) =>
        current.map((item) => (item.id === updatedArticle.id ? updatedArticle : item)),
      );
      setSavedArticles((current) => {
        if (updatedArticle.saved) {
          const withoutPrevious = current.filter((item) => item.id !== updatedArticle.id);
          return [updatedArticle, ...withoutPrevious];
        }

        return current.filter((item) => item.id !== updatedArticle.id);
      });
    } catch (caughtError) {
      const message =
        caughtError instanceof Error
          ? caughtError.message
          : "We could not update the saved list.";
      setError(message);
    }
  }

  const leadArticle = articles[0] ?? null;
  const restArticles = articles.slice(1);

  return (
    <main className="app-shell">
      <header className="topbar">
        <div className="masthead">
          <p className="eyebrow">AI Daily News</p>
          <p className="topbar-title">Daily reading desk</p>
        </div>
        <p className="issue-line">{formatIssueDate()}</p>
      </header>

      <section className="hero-panel">
        <div className="hero-copy">
          <p className="hero-kicker">Today&apos;s briefing</p>
          <h1>Collected articles for today.</h1>
          <p className="deck">
            A focused reading board for the latest AI articles, with a short saved list for
            anything worth reopening later.
          </p>
        </div>

        <div className="hero-stats">
          <div className="hero-stat">
            <span className="hero-stat-value">{articles.length}</span>
            <span className="hero-stat-label">articles</span>
          </div>
          <div className="hero-stat">
            <span className="hero-stat-value">{savedArticles.length}</span>
            <span className="hero-stat-label">saved</span>
          </div>
        </div>

        <p className="hero-note">
          Start with the lead story, skim the rest, and save only the pieces you want to revisit.
        </p>
      </section>

      <section className="board">
        <div className="content-column">
          <section className="section-head">
            <div>
              <p className="section-label">Reading list</p>
              <h2>Latest articles</h2>
            </div>
            <span className="count-pill">{articles.length}</span>
          </section>

          {loading ? (
            <div className="state-box">
              <p className="state-title">Loading the article list.</p>
              <p className="state-copy">The reading list and saved items are on their way.</p>
            </div>
          ) : null}

          {error ? (
            <div className="state-box state-box-error">
              <p className="state-title">The list could not be loaded.</p>
              <p className="state-copy state-error">{error}</p>
            </div>
          ) : null}

          {!loading && !error && articles.length === 0 ? (
            <div className="state-box">
              <p className="state-title">No articles yet.</p>
              <p className="state-copy">
                The collection run has not produced anything readable yet. Try again once new
                sources have been gathered.
              </p>
            </div>
          ) : null}

          {leadArticle ? (
            <article className="article-feature" key={leadArticle.id}>
              <div className="feature-head">
                <div className="meta-row">
                  <span className="lead-mark">Lead story</span>
                  <span>{leadArticle.source}</span>
                  <span>{formatPublishedAt(leadArticle.publishedAt)}</span>
                </div>

                <h3>{leadArticle.title}</h3>
                <p className="summary">{leadArticle.summary}</p>
              </div>

              <div className="feature-footer">
                <div className="feature-tags">
                  <p className="feature-side-label">Filed under</p>
                  <div className="tag-row">
                    <span className="tag">{leadArticle.topic}</span>
                    <span className="tag tag-muted">{leadArticle.level}</span>
                  </div>
                </div>
                <div className="feature-actions">
                  <button
                    type="button"
                    className={leadArticle.saved ? "save-button is-saved" : "save-button"}
                    onClick={() => {
                      void toggleSavedArticle(leadArticle);
                    }}
                  >
                    {leadArticle.saved ? "Saved" : "Save"}
                  </button>
                  <a href={leadArticle.url} target="_blank" rel="noreferrer">
                    Read article
                  </a>
                </div>
              </div>
            </article>
          ) : null}

          <div className="article-grid">
            {restArticles.map((article, index) => (
              <article className="article-card" key={article.id}>
                <div className="meta-row">
                  <span className="article-index">{String(index + 2).padStart(2, "0")}</span>
                  <span>{article.source}</span>
                  <span>{formatPublishedAt(article.publishedAt)}</span>
                </div>
                <h3>{article.title}</h3>
                <p className="summary">{article.summary}</p>
                <div className="card-footer">
                  <div className="tag-row">
                    <span className="tag">{article.topic}</span>
                    <span className="tag tag-muted">{article.level}</span>
                  </div>
                  <div className="card-actions">
                    <button
                      type="button"
                      className={article.saved ? "save-button is-saved" : "save-button"}
                      onClick={() => {
                        void toggleSavedArticle(article);
                      }}
                    >
                      {article.saved ? "Saved" : "Save"}
                    </button>
                    <a href={article.url} target="_blank" rel="noreferrer">
                      Read article
                    </a>
                  </div>
                </div>
              </article>
            ))}
          </div>
        </div>

        <aside className="saved-panel">
          <section className="section-head section-head-compact">
            <div>
              <p className="section-label">Revisit later</p>
              <h2>Saved</h2>
              <p className="saved-note">Your own short stack of articles worth reopening.</p>
            </div>
            <span className="count-pill count-pill-muted">{savedArticles.length}</span>
          </section>

          {savedArticles.length === 0 ? (
            <div className="state-box state-box-secondary">
              <p className="state-title">Nothing saved yet.</p>
              <p className="state-copy">Save anything you want to come back to after skimming.</p>
            </div>
          ) : (
            <ul className="saved-list">
              {savedArticles.map((article) => (
                <li className="saved-item" key={article.id}>
                  <div>
                    <strong>{article.title}</strong>
                    <p>
                      {article.source} · {article.topic} · {article.level}
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => {
                      void toggleSavedArticle(article);
                    }}
                  >
                    Remove
                  </button>
                </li>
              ))}
            </ul>
          )}
        </aside>
      </section>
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
