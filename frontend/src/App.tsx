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
          throw new Error(`아티클 목록을 불러오지 못했습니다: ${articlesResponse.status}`);
        }

        if (!likedResponse.ok) {
          throw new Error(`좋아요한 아티클을 불러오지 못했습니다: ${likedResponse.status}`);
        }

        const articleData = (await articlesResponse.json()) as Article[];
        const likedArticleData = (await likedResponse.json()) as Article[];
        setArticles(articleData);
        setLikedArticles(likedArticleData.map((article) => ({ ...article, liked: true })));
      } catch (caughtError) {
        const message =
          caughtError instanceof Error ? caughtError.message : "아티클 목록을 불러오지 못했습니다.";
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
          throw new Error(`좋아요를 취소하지 못했습니다: ${response.status}`);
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
        throw new Error(`좋아요를 저장하지 못했습니다: ${response.status}`);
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
        caughtError instanceof Error ? caughtError.message : "좋아요 목록을 업데이트하지 못했습니다.";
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
            <div className="hero-body">
              <h1>공식 AI 아티클만 한곳에 모았습니다.</h1>
              <p className="deck">
                OpenAI와 Anthropic의 리서치와 뉴스를 모아 보고, 마음에 드는 글은 좋아요로
                저장해 다시 확인할 수 있는 읽기 보드입니다.
              </p>
            </div>
          </div>
        </div>
      </header>

      <nav className="page-tabs" aria-label="아티클 보기 방식">
        <button
          type="button"
          className={pageView === "articles" ? "page-tab is-active" : "page-tab"}
          onClick={() => setPageView("articles")}
        >
          전체 아티클
        </button>
        <button
          type="button"
          className={pageView === "liked" ? "page-tab is-active" : "page-tab"}
          onClick={() => setPageView("liked")}
        >
          좋아요한 아티클 ({likedArticles.length})
        </button>
      </nav>

      {loading ? (
        <section className="state-box">
          <p className="state-title">아티클을 불러오는 중입니다.</p>
          <p className="state-copy">최신 공식 아티클 목록을 준비하고 있습니다.</p>
        </section>
      ) : null}

      {error ? (
        <section className="state-box state-box-error">
          <p className="state-title">목록을 불러오지 못했습니다.</p>
          <p className="state-copy">{error}</p>
        </section>
      ) : null}

      {!loading && !error && articles.length === 0 ? (
        <section className="state-box">
          <p className="state-title">아직 수집된 아티클이 없습니다.</p>
          <p className="state-copy">
            백엔드에서 아직 OpenAI 또는 Anthropic 공식 아티클을 가져오지 못했습니다.
          </p>
        </section>
      ) : null}

      {!loading && !error && articles.length > 0 && pageView === "articles" ? (
        <section className="article-section">
          <div className="section-head">
            <div>
              <p className="section-label">수집 목록</p>
              <h2>최신 공식 아티클</h2>
            </div>
            <div className="filters">
              <div className="filter-row" role="tablist" aria-label="제공처 필터">
                <button
                  type="button"
                  className={providerFilter === "All" ? "filter-chip is-active" : "filter-chip"}
                  onClick={() => setProviderFilter("All")}
                >
                  전체 ({articles.length})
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
              <div className="filter-row" role="tablist" aria-label="콘텐츠 유형 필터">
                <button
                  type="button"
                  className={contentFilter === "All" ? "filter-chip is-active" : "filter-chip"}
                  onClick={() => setContentFilter("All")}
                >
                  전체 유형 ({articles.length})
                </button>
                <button
                  type="button"
                  className={contentFilter === "Research" ? "filter-chip is-active" : "filter-chip"}
                  onClick={() => setContentFilter("Research")}
                >
                  리서치 ({researchCount})
                </button>
                <button
                  type="button"
                  className={contentFilter === "News" ? "filter-chip is-active" : "filter-chip"}
                  onClick={() => setContentFilter("News")}
                >
                  뉴스 ({newsCount})
                </button>
              </div>
            </div>
          </div>

          {featuredArticle ? (
            <article className="article-card article-card-featured" key={featuredArticle.url}>
              <div className="meta-row">
                <span className="provider-tag">{featuredArticle.provider}</span>
                <span className="content-tag">{mapContentTypeLabel(featuredArticle.contentType)}</span>
                <span className="source-badge">{featuredArticle.source}</span>
                <span>{formatPublishedAt(featuredArticle.publishedAt)}</span>
              </div>

              <div className="feature-layout">
                <div className="feature-main">
                  <p className="feature-label">대표 아티클</p>
                  <h3>{featuredArticle.title}</h3>
                </div>

                <div className="feature-side">
                  <div className="card-actions">
                    <button
                      type="button"
                      className={featuredArticle.liked ? "like-button is-active" : "like-button"}
                      onClick={() => void toggleLike(featuredArticle)}
                      disabled={likeBusyUrl === featuredArticle.url}
                    >
                      {featuredArticle.liked ? "좋아요 취소" : "좋아요"}
                    </button>
                    <a href={featuredArticle.url} target="_blank" rel="noreferrer">
                      원문 보기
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
                    <span className="content-tag">{mapContentTypeLabel(article.contentType)}</span>
                    <span className="source-badge">{article.source}</span>
                    <span>{formatPublishedAt(article.publishedAt)}</span>
                  </div>

                  <h3>{article.title}</h3>

                  <div className="card-actions">
                    <button
                      type="button"
                      className={article.liked ? "like-button is-active" : "like-button"}
                      onClick={() => void toggleLike(article)}
                      disabled={likeBusyUrl === article.url}
                    >
                      {article.liked ? "좋아요 취소" : "좋아요"}
                    </button>
                    <a href={article.url} target="_blank" rel="noreferrer">
                      원문 보기
                    </a>
                  </div>
                </article>
              ))}
            </div>
          ) : null}

          {visibleArticles.length === 0 ? (
            <div className="state-box inline-state">
              <p className="state-title">현재 필터에는 아티클이 없습니다.</p>
              <p className="state-copy">OpenAI, Anthropic 또는 전체 보기로 바꿔보세요.</p>
            </div>
          ) : null}
        </section>
      ) : null}

      {!loading && !error && pageView === "liked" ? (
        <section className="article-section liked-section">
          <div className="section-head">
            <div>
              <p className="section-label">저장 목록</p>
              <h2>좋아요한 아티클</h2>
            </div>
          </div>

          {likedArticles.length === 0 ? (
            <div className="state-box inline-state">
              <p className="state-title">아직 좋아요한 아티클이 없습니다.</p>
              <p className="state-copy">보관하고 싶은 글에 좋아요를 눌러 저장해보세요.</p>
            </div>
          ) : (
            <div className="article-list article-list-grid">
              {likedArticles.map((article) => (
                <article className="article-card" key={`liked-${article.url}`}>
                  <div className="meta-row">
                    <span className="provider-tag">{article.provider}</span>
                    <span className="content-tag">{mapContentTypeLabel(article.contentType)}</span>
                    <span className="source-badge">{article.source}</span>
                    <span>{formatPublishedAt(article.publishedAt)}</span>
                  </div>

                  <h3>{article.title}</h3>

                  <div className="card-actions">
                    <button
                      type="button"
                      className="like-button is-active"
                      onClick={() => void toggleLike(article)}
                      disabled={likeBusyUrl === article.url}
                    >
                      좋아요 취소
                    </button>
                    <a href={article.url} target="_blank" rel="noreferrer">
                      원문 보기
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

function mapContentTypeLabel(contentType: ContentFilter) {
  if (contentType === "Research") {
    return "리서치";
  }

  if (contentType === "News") {
    return "뉴스";
  }

  return "전체";
}

function formatPublishedAt(value: string | null) {
  if (!value) {
    return "날짜 없음";
  }

  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return "날짜 없음";
  }

  return new Intl.DateTimeFormat("ko-KR", {
    year: "numeric",
    month: "long",
    day: "numeric",
  }).format(date);
}

export default App;
