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

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";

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
          throw new Error(
            `Failed to load curated articles: ${articlesResponse.status}`
          );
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
            : "선별된 아티클을 불러오지 못했습니다.";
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
        throw new Error("저장 상태를 변경하지 못했습니다.");
      }

      const updatedArticle = (await response.json()) as Article;

      setArticles((current) =>
        current.map((item) => (item.id === updatedArticle.id ? updatedArticle : item))
      );
      setSavedArticles((current) => {
        if (updatedArticle.saved) {
          const withoutPrevious = current.filter(
            (item) => item.id !== updatedArticle.id
          );
          return [updatedArticle, ...withoutPrevious];
        }
        return current.filter((item) => item.id !== updatedArticle.id);
      });
    } catch (caughtError) {
      const message =
        caughtError instanceof Error
          ? caughtError.message
          : "저장 상태를 변경하지 못했습니다.";
      setError(message);
    }
  }

  return (
    <main className="app-shell">
      <section className="hero">
        <p className="eyebrow">AI Daily News</p>
        <h1>필요한 AI 아티클만 골라서 학습 목록으로 쌓아두세요.</h1>
        <p className="hero-copy">
          운영자가 선별한 아티클을 훑어보고, 지금 읽을 글만 저장해 개인 학습 큐를
          만드는 가장 작은 버전입니다.
        </p>
      </section>

      <section className="dashboard">
        <div className="panel">
          <div className="panel-header">
            <div>
              <p className="panel-kicker">Curated</p>
              <h2>선별된 아티클</h2>
            </div>
            <span className="count-pill">{articles.length}</span>
          </div>

          {loading ? <p className="state-copy">아티클을 불러오는 중입니다.</p> : null}
          {error ? <p className="state-copy state-error">{error}</p> : null}
          {!loading && !error && articles.length === 0 ? (
            <p className="state-copy">
              아직 선별된 아티클이 없습니다. 백엔드에서 다이제스트를 한 번 실행한 뒤
              다시 확인해보세요.
            </p>
          ) : null}

          <div className="article-grid">
            {articles.map((article) => {
              return (
                <article className="article-card" key={article.id}>
                  <div className="meta-row">
                    <span>{article.source}</span>
                    <span>{formatPublishedAt(article.publishedAt)}</span>
                  </div>
                  <h3>{article.title}</h3>
                  <p className="summary">{article.summary}</p>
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
                      {article.saved ? "저장됨" : "저장하기"}
                    </button>
                    <a href={article.url} target="_blank" rel="noreferrer">
                      원문 보기
                    </a>
                  </div>
                </article>
              );
            })}
          </div>
        </div>

        <aside className="panel saved-panel">
          <div className="panel-header">
            <div>
              <p className="panel-kicker">Reading List</p>
              <h2>저장 목록</h2>
            </div>
            <span className="count-pill">{savedArticles.length}</span>
          </div>

          {savedArticles.length === 0 ? (
            <p className="state-copy">
              저장한 아티클이 아직 없습니다. 오른쪽 목록에서 필요한 글을 담아보세요.
            </p>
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
                    제거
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
    return "발행일 없음";
  }

  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return "발행일 없음";
  }

  return new Intl.DateTimeFormat("ko-KR", {
    month: "short",
    day: "numeric",
  }).format(date);
}

export default App;
