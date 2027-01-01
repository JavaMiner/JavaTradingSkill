package com.javatrading.guide.render;

/**
 * Encapsulates embedded CSS (RWD, Light/Dark themes) and pure JavaScript
 * (theme persistence, localStorage checklist, search/filtering, syntax highlighter)
 * so the guide works 100% offline with zero external CDN dependencies.
 */
public final class HtmlStylesAndScripts {

    private HtmlStylesAndScripts() {
    }

    public static void appendCss(HtmlBuilder html) {
        appendCssVariablesAndBase(html);
        appendCssLayoutAndComponents(html);
    }

    public static void appendScripts(HtmlBuilder html) {
        html.raw("<script>\n");
        appendScriptThemeAndUi(html);
        appendScriptHighlighter(html);
        html.raw("</script>\n");
    }

    private static void appendCssVariablesAndBase(HtmlBuilder html) {
        html.raw(":root {\n");
        html.raw("  --bg: #f4f7fb;\n");
        html.raw("  --bg-elevated: #ffffff;\n");
        html.raw("  --bg-subtle: #eef2f8;\n");
        html.raw("  --bg-code: #f8fafc;\n");
        html.raw("  --bg-code-header: #e9eff7;\n");
        html.raw("  --border: #dbe3ef;\n");
        html.raw("  --border-strong: #c2cfe2;\n");
        html.raw("  --text: #0f172a;\n");
        html.raw("  --text-muted: #475569;\n");
        html.raw("  --text-soft: #64748b;\n");
        html.raw("  --accent: #0f766e;\n");
        html.raw("  --accent-bg: #ccfbf1;\n");
        html.raw("  --accent-text: #115e59;\n");
        html.raw("  --primary: #1d4ed8;\n");
        html.raw("  --primary-bg: #dbeafe;\n");
        html.raw("  --warn: #b45309;\n");
        html.raw("  --warn-bg: #fef3c7;\n");
        html.raw("  --danger: #b91c1c;\n");
        html.raw("  --danger-bg: #fee2e2;\n");
        html.raw("  --shadow: 0 4px 20px rgba(15, 23, 42, 0.06);\n");
        html.raw("  --tok-kw: #7c3aed;\n");
        html.raw("  --tok-type: #0369a1;\n");
        html.raw("  --tok-str: #047857;\n");
        html.raw("  --tok-num: #c2410c;\n");
        html.raw("  --tok-com: #64748b;\n");
        html.raw("  --tok-ann: #b45309;\n");
        html.raw("}\n");
        html.raw("[data-theme='dark'] {\n");
        html.raw("  --bg: #070d19;\n");
        html.raw("  --bg-elevated: #0f172a;\n");
        html.raw("  --bg-subtle: #162036;\n");
        html.raw("  --bg-code: #0a101f;\n");
        html.raw("  --bg-code-header: #131d33;\n");
        html.raw("  --border: #1e293b;\n");
        html.raw("  --border-strong: #334155;\n");
        html.raw("  --text: #f1f5f9;\n");
        html.raw("  --text-muted: #cbd5e1;\n");
        html.raw("  --text-soft: #94a3b8;\n");
        html.raw("  --accent: #34d399;\n");
        html.raw("  --accent-bg: rgba(16, 185, 129, 0.16);\n");
        html.raw("  --accent-text: #6ee7b7;\n");
        html.raw("  --primary: #60a5fa;\n");
        html.raw("  --primary-bg: rgba(59, 130, 246, 0.18);\n");
        html.raw("  --warn: #fbbf24;\n");
        html.raw("  --warn-bg: rgba(245, 158, 11, 0.16);\n");
        html.raw("  --danger: #f87171;\n");
        html.raw("  --danger-bg: rgba(239, 68, 68, 0.16);\n");
        html.raw("  --shadow: 0 8px 30px rgba(0, 0, 0, 0.45);\n");
        html.raw("  --tok-kw: #c084fc;\n");
        html.raw("  --tok-type: #38bdf8;\n");
        html.raw("  --tok-str: #34d399;\n");
        html.raw("  --tok-num: #fb923c;\n");
        html.raw("  --tok-com: #64748b;\n");
        html.raw("  --tok-ann: #fbbf24;\n");
        html.raw("}\n");
        html.raw("*, *::before, *::after { box-sizing: border-box; }\n");
        html.raw("html { scroll-behavior: smooth; -webkit-text-size-adjust: 100%; }\n");
        html.raw("body {\n");
        html.raw("  margin: 0; padding: 0;\n");
        html.raw("  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Noto Sans', Arial, sans-serif;\n");
        html.raw("  background: var(--bg); color: var(--text);\n");
        html.raw("  line-height: 1.68; font-size: 16px;\n");
        html.raw("  overflow-x: hidden;\n");
        html.raw("  transition: background-color 0.2s ease, color 0.2s ease;\n");
        html.raw("}\n");
        html.raw("a { color: var(--primary); text-decoration: none; }\n");
        html.raw("a:hover { text-decoration: underline; }\n");
        html.raw("code, pre { font-family: 'JetBrains Mono', 'Fira Code', 'Cascadia Code', Consolas, Menlo, monospace; }\n");
        html.raw("p code, li code, td code { background: var(--bg-subtle); color: var(--accent-text); padding: 0.15em "
                + "0.42em; border-radius: 6px; font-size: 0.88em; border: 1px solid var(--border); word-break: break-word; }\n");
        html.raw("[data-theme='light'] p code, [data-theme='light'] li code, [data-theme='light'] td code { color: #0f766e; }\n");
    }

    private static void appendCssLayoutAndComponents(HtmlBuilder html) {
        html.raw(".topbar { position: sticky; top: 0; z-index: 90; background: var(--bg-elevated); border-bottom: 1px solid var(--border); backdrop-filter: blur(10px); }\n");
        html.raw(".topbar-inner { max-width: 1440px; margin: 0 auto; padding: 0.65rem 1rem; display: flex; align-items: center; justify-content: space-between; gap: 0.75rem; }\n");
        html.raw(".brand { display: flex; align-items: center; gap: 0.65rem; min-width: 0; }\n");
        html.raw(".brand-badge { width: 34px; height: 34px; border-radius: 10px; background: linear-gradient(135deg, #0f766e, "
                + "#1d4ed8); color: #fff; display: grid; place-items: center; font-weight: 800; font-size: 0.85rem; flex-shrink: 0; }\n");
        html.raw(".brand-title { font-weight: 700; font-size: 0.96rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }\n");
        html.raw(".brand-sub { font-size: 0.75rem; color: var(--text-soft); display: none; }\n");
        html.raw(".topbar-actions { display: flex; align-items: center; gap: 0.5rem; flex-shrink: 0; }\n");
        html.raw(".btn { display: inline-flex; align-items: center; justify-content: center; gap: 0.4rem; min-height: 40px; padding: 0.45rem 0.85rem; "
                + "border-radius: 10px; border: 1px solid var(--border); background: var(--bg-subtle); color: var(--text); font-weight: 600; font-size: 0.86rem; "
                + "cursor: pointer; transition: transform 0.12s ease, border-color 0.15s ease, background 0.15s ease; text-decoration: none; }\n");
        html.raw(".btn:hover { border-color: var(--primary); text-decoration: none; }\n");
        html.raw(".btn:active { transform: scale(0.98); }\n");
        html.raw(".btn-icon { width: 40px; padding: 0; }\n");
        html.raw(".menu-btn { display: inline-flex; }\n");
        html.raw(".hide-mobile { display: none; }\n");

        html.raw(".app-shell { max-width: 1440px; margin: 0 auto; display: grid; grid-template-columns: minmax(0, 1fr); gap: 1.5rem; padding: 1rem; }\n");
        html.raw(".sidebar { display: none; }\n");
        html.raw(".sidebar.open { display: block; position: fixed; top: 0; left: 0; bottom: 0; width: min(86vw, 320px); z-index: 120; background: "
                + "var(--bg-elevated); border-right: 1px solid var(--border); padding: 1rem; overflow-y: auto; box-shadow: var(--shadow); }\n");
        html.raw(".drawer-backdrop { display: none; position: fixed; inset: 0; background: rgba(2, 6, 23, 0.6); z-index: 110; }\n");
        html.raw(".drawer-backdrop.open { display: block; }\n");
        html.raw(".sidebar-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 1rem; padding-bottom: 0.75rem; border-bottom: 1px solid var(--border); }\n");
        html.raw(".toc-list { list-style: none; padding: 0; margin: 0; display: flex; flex-direction: column; gap: 0.35rem; }\n");
        html.raw(".toc-link { display: flex; align-items: center; justify-content: space-between; gap: 0.5rem; padding: 0.55rem 0.75rem; "
                + "border-radius: 10px; color: var(--text-muted); font-size: 0.88rem; font-weight: 500; border: 1px solid transparent; }\n");
        html.raw(".toc-link:hover { background: var(--bg-subtle); color: var(--text); text-decoration: none; }\n");
        html.raw(".toc-link.active { background: var(--primary-bg); color: var(--primary); border-color: var(--border); font-weight: 700; }\n");
        html.raw(".toc-pct { font-size: 0.75rem; font-weight: 700; padding: 0.1rem 0.45rem; border-radius: 999px; background: var(--bg-subtle); color: var(--text-soft); }\n");

        html.raw(".main-content { min-width: 0; width: 100%; max-width: 980px; margin: 0 auto; display: flex; flex-direction: column; gap: 1.5rem; }\n");
        html.raw(".hero { background: linear-gradient(135deg, var(--bg-elevated) 0%, var(--bg-subtle) 100%); border: "
                + "1px solid var(--border); border-radius: 18px; padding: 1.35rem; box-shadow: var(--shadow); }\n");
        html.raw(".hero-eyebrow { display: inline-flex; flex-wrap: wrap; gap: 0.45rem; margin-bottom: 0.75rem; }\n");
        html.raw(".pill { display: inline-flex; align-items: center; gap: 0.3rem; font-size: 0.76rem; font-weight: 700; padding: 0.25rem "
                + "0.65rem; border-radius: 999px; border: 1px solid var(--border); background: var(--bg-elevated); color: var(--text-muted); }\n");
        html.raw(".pill-accent { background: var(--accent-bg); color: var(--accent-text); border-color: transparent; }\n");
        html.raw(".pill-primary { background: var(--primary-bg); color: var(--primary); border-color: transparent; }\n");
        html.raw(".pill-warn { background: var(--warn-bg); color: var(--warn); border-color: transparent; }\n");
        html.raw("h1 { margin: 0 0 0.5rem; font-size: clamp(1.45rem, 3.6vw, 2.15rem); line-height: 1.22; letter-spacing: -0.02em; }\n");
        html.raw(".hero-lead { color: var(--text-muted); margin: 0 0 1.1rem; font-size: 0.98rem; }\n");
        html.raw(".stats-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 0.65rem; margin-bottom: 1rem; }\n");
        html.raw(".stat-box { background: var(--bg-elevated); border: 1px solid var(--border); border-radius: 12px; padding: 0.7rem 0.85rem; }\n");
        html.raw(".stat-label { font-size: 0.74rem; color: var(--text-soft); text-transform: uppercase; letter-spacing: 0.04em; }\n");
        html.raw(".stat-val { font-size: 1rem; font-weight: 700; margin-top: 0.15rem; }\n");

        html.raw(".progress-card { background: var(--bg-elevated); border: 1px solid var(--border); border-radius: 14px; padding: 0.9rem 1rem; }\n");
        html.raw(".progress-head { display: flex; align-items: center; justify-content: space-between; gap: 0.5rem; margin-bottom: 0.5rem; font-size: 0.88rem; font-weight: 700; }\n");
        html.raw(".progress-track { width: 100%; height: 10px; border-radius: 999px; background: var(--bg-subtle); overflow: hidden; border: 1px solid var(--border); }\n");
        html.raw(".progress-fill { height: 100%; width: 0%; background: linear-gradient(90deg, #10b981, #2563eb); transition: width 0.25s ease; }\n");

        html.raw(".toolbar { position: sticky; top: 57px; z-index: 60; background: var(--bg); padding: 0.55rem 0; "
                + "border-bottom: 1px solid var(--border); display: flex; flex-direction: column; gap: 0.6rem; }\n");
        html.raw(".search-row { display: flex; gap: 0.5rem; align-items: center; }\n");
        html.raw(".search-input { flex: 1; min-width: 0; min-height: 42px; padding: 0.5rem 0.9rem; border-radius: 12px; border: 1px "
                + "solid var(--border-strong); background: var(--bg-elevated); color: var(--text); font-size: 0.94rem; outline: none; }\n");
        html.raw(".search-input:focus { border-color: var(--primary); box-shadow: 0 0 0 3px var(--primary-bg); }\n");
        html.raw(".filter-row { display: flex; gap: 0.45rem; overflow-x: auto; padding-bottom: 0.2rem; -webkit-overflow-scrolling: touch; }\n");
        html.raw(".filter-chip { white-space: nowrap; min-height: 36px; padding: 0.35rem 0.8rem; border-radius: 999px; border: 1px solid "
                + "var(--border); background: var(--bg-elevated); color: var(--text-muted); font-size: 0.82rem; font-weight: 600; cursor: pointer; }\n");
        html.raw(".filter-chip.active { background: var(--primary); color: #fff; border-color: var(--primary); }\n");
        html.raw(".search-status { font-size: 0.8rem; color: var(--text-soft); }\n");

        html.raw(".guide-section { scroll-margin-top: 155px; display: flex; flex-direction: column; gap: 1rem; }\n");
        html.raw(".section-header { background: var(--bg-elevated); border: 1px solid var(--border); border-left: 5px "
                + "solid var(--accent); border-radius: 16px; padding: 1.15rem 1.25rem; box-shadow: var(--shadow); }\n");
        html.raw(".section-num { font-size: 0.78rem; font-weight: 800; text-transform: uppercase; letter-spacing: 0.06em; color: var(--accent); }\n");
        html.raw(".section-header h2 { margin: 0.2rem 0 0.35rem; font-size: clamp(1.25rem, 2.8vw, 1.65rem); line-height: 1.25; }\n");
        html.raw(".section-sub { margin: 0; color: var(--text-muted); font-size: 0.94rem; }\n");

        html.raw(".topic-card { min-width: 0; background: var(--bg-elevated); border: 1px solid var(--border); border-radius: 16px; padding: 1.15rem 1.2rem; box-shadow: var(--shadow); }\n");
        html.raw(".topic-card.completed { border-color: var(--accent); }\n");
        html.raw(".topic-card.hidden-by-filter { display: none; }\n");
        html.raw(".topic-top { display: flex; align-items: flex-start; justify-content: space-between; gap: 0.75rem; margin-bottom: 0.65rem; }\n");
        html.raw(".topic-title-wrap { min-width: 0; }\n");
        html.raw(".topic-card h3 { margin: 0.25rem 0 0; font-size: 1.12rem; line-height: 1.35; }\n");
        html.raw(".topic-check-label { display: inline-flex; align-items: center; gap: 0.45rem; min-height: 36px; padding: 0.25rem 0.65rem; border-radius: 10px; background: "
                + "var(--bg-subtle); border: 1px solid var(--border); font-size: 0.8rem; font-weight: 600; cursor: pointer; flex-shrink: 0; user-select: none; }\n");
        html.raw(".topic-check-label input { width: 17px; height: 17px; accent-color: var(--accent); cursor: pointer; }\n");

        html.raw(".callout { border-radius: 12px; padding: 0.85rem 1rem; margin: 0.85rem 0; border: 1px solid var(--border); background: var(--bg-subtle); font-size: 0.93rem; }\n");
        html.raw(".callout-beginner { border-left: 4px solid #10b981; }\n");
        html.raw(".callout-senior { border-left: 4px solid #3b82f6; }\n");
        html.raw(".callout-warn { border-left: 4px solid #f59e0b; background: var(--warn-bg); }\n");
        html.raw(".callout-title { font-weight: 800; font-size: 0.85rem; text-transform: uppercase; letter-spacing: 0.03em; margin-bottom: 0.3rem; display: block; }\n");

        html.raw(".table-wrap { width: 100%; overflow-x: auto; -webkit-overflow-scrolling: touch; margin: 0.9rem 0; border: 1px solid var(--border); border-radius: 12px; }\n");
        html.raw("table { width: 100%; border-collapse: collapse; font-size: 0.88rem; min-width: 520px; }\n");
        html.raw("th, td { padding: 0.62rem 0.8rem; text-align: left; border-bottom: 1px solid var(--border); vertical-align: top; }\n");
        html.raw("th { background: var(--bg-subtle); font-weight: 700; color: var(--text); }\n");
        html.raw("tr:last-child td { border-bottom: none; }\n");

        html.raw(".code-wrap { min-width: 0; max-width: 100%; margin: 0.95rem 0; border: 1px solid var(--border); border-radius: 14px; overflow: hidden; background: var(--bg-code); }\n");
        html.raw(".code-header { display: flex; align-items: center; justify-content: space-between; gap: 0.5rem; padding: 0.55rem 0.85rem; background: "
                + "var(--bg-code-header); border-bottom: 1px solid var(--border); font-size: 0.82rem; font-weight: 700; color: var(--text-muted); }\n");
        html.raw(".copy-btn { min-height: 30px; padding: 0.2rem 0.65rem; border-radius: 8px; border: 1px solid var(--border-strong); "
                + "background: var(--bg-elevated); color: var(--text); font-size: 0.76rem; font-weight: 600; cursor: pointer; }\n");
        html.raw(".copy-btn:hover { border-color: var(--primary); }\n");
        html.raw(".code-wrap pre { margin: 0; padding: 0.95rem 1rem; overflow-x: auto; -webkit-overflow-scrolling: touch; font-size: 0.84rem; line-height: 1.55; max-width: 100%; }\n");
        html.raw(".tok-kw { color: var(--tok-kw); font-weight: 600; }\n");
        html.raw(".tok-type { color: var(--tok-type); }\n");
        html.raw(".tok-str { color: var(--tok-str); }\n");
        html.raw(".tok-num { color: var(--tok-num); }\n");
        html.raw(".tok-com { color: var(--tok-com); font-style: italic; }\n");
        html.raw(".tok-ann { color: var(--tok-ann); }\n");

        html.raw(".qa-group { display: flex; flex-direction: column; gap: 0.65rem; margin-top: 0.5rem; }\n");
        html.raw(".qa-item { border: 1px solid var(--border); border-radius: 12px; background: var(--bg-subtle); overflow: hidden; }\n");
        html.raw(".qa-item summary { padding: 0.8rem 1rem; font-weight: 700; font-size: 0.94rem; cursor: pointer; "
                + "list-style: none; display: flex; align-items: flex-start; justify-content: space-between; gap: 0.65rem; }\n");
        html.raw(".qa-item summary::-webkit-details-marker { display: none; }\n");
        html.raw(".qa-item summary::after { content: '+'; font-size: 1.15rem; font-weight: 700; color: var(--primary); flex-shrink: 0; }\n");
        html.raw(".qa-item[open] summary::after { content: '−'; }\n");
        html.raw(".qa-answer { padding: 0 1rem 0.95rem; border-top: 1px solid var(--border); background: var(--bg-elevated); font-size: 0.92rem; }\n");
        html.raw(".qa-answer p:first-child { margin-top: 0.75rem; }\n");

        html.raw(".flow-diagram { display: flex; flex-wrap: wrap; align-items: center; gap: 0.45rem; margin: 0.85rem 0; padding: "
                + "0.85rem; border-radius: 12px; background: var(--bg-subtle); border: 1px dashed var(--border-strong); }\n");
        html.raw(".flow-node { padding: 0.4rem 0.7rem; border-radius: 8px; background: var(--bg-elevated); border: 1px solid var(--border); font-size: 0.82rem; font-weight: 700; }\n");
        html.raw(".flow-arrow { color: var(--accent); font-weight: 800; }\n");

        html.raw(".checklist-grid { display: grid; grid-template-columns: minmax(0, 1fr); gap: 0.55rem; }\n");
        html.raw(".checklist-row { display: flex; align-items: center; justify-content: space-between; gap: 0.75rem; padding: 0.65rem 0.85rem; "
                + "border-radius: 10px; background: var(--bg-subtle); border: 1px solid var(--border); font-size: 0.88rem; cursor: pointer; }\n");
        html.raw(".checklist-row.done { border-color: var(--accent); background: var(--accent-bg); }\n");

        html.raw(".back-to-top { position: fixed; right: 1rem; bottom: 1rem; z-index: 80; width: 44px; height: 44px; border-radius: 999px; border: 1px solid var(--border); background: "
                + "var(--primary); color: #fff; font-size: 1.2rem; font-weight: 800; cursor: pointer; box-shadow: var(--shadow); opacity: 0; pointer-events: none; transition: opacity 0.2s ease; }\n");
        html.raw(".back-to-top.visible { opacity: 1; pointer-events: auto; }\n");
        html.raw("footer.site-footer { margin-top: 1rem; padding: 1.5rem 1rem 3rem; text-align: center; color: var(--text-soft); font-size: 0.84rem; border-top: 1px solid var(--border); }\n");

        html.raw("@media (min-width: 640px) {\n");
        html.raw("  .stats-grid { grid-template-columns: repeat(4, minmax(0, 1fr)); }\n");
        html.raw("  .brand-sub { display: block; }\n");
        html.raw("  .hide-mobile { display: inline; }\n");
        html.raw("  .checklist-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }\n");
        html.raw("}\n");
        html.raw("@media (min-width: 1024px) {\n");
        html.raw("  .menu-btn { display: none; }\n");
        html.raw("  .app-shell { grid-template-columns: 290px minmax(0, 1fr); padding: 1.25rem 1.5rem; align-items: start; }\n");
        html.raw("  .sidebar { display: block; position: sticky; top: 74px; max-height: calc(100vh - 90px); overflow-y: auto; background: "
                + "var(--bg-elevated); border: 1px solid var(--border); border-radius: 16px; padding: 1rem; box-shadow: var(--shadow); }\n");
        html.raw("  .sidebar-close-btn { display: none; }\n");
        html.raw("  .toolbar { top: 60px; }\n");
        html.raw("}\n");
    }

    private static void appendScriptThemeAndUi(HtmlBuilder html) {
        html.raw("(function() {\n");
        html.raw("  var THEME_KEY = 'trading_guide_theme';\n");
        html.raw("  var PROGRESS_KEY = 'trading_guide_progress_v1';\n");
        html.raw("  var themeBtn = document.getElementById('themeToggleBtn');\n");
        html.raw("  var themeIcon = document.getElementById('themeIcon');\n");
        html.raw("  var themeLabel = document.getElementById('themeLabel');\n");
        html.raw("  if (window.location.protocol === 'file:') {\n");
        html.raw("    var dlBtn = document.querySelector(\"a[href='/download']\");\n");
        html.raw("    if (dlBtn) dlBtn.style.display = 'none';\n");
        html.raw("  }\n");

        html.raw("  function syncThemeButton() {\n");
        html.raw("    var isDark = document.documentElement.getAttribute('data-theme') === 'dark';\n");
        html.raw("    themeIcon.textContent = isDark ? '☀' : '🌙';\n");
        html.raw("    themeLabel.textContent = isDark ? 'Tryb dzienny' : 'Tryb nocny';\n");
        html.raw("  }\n");
        html.raw("  syncThemeButton();\n");
        html.raw("  themeBtn.addEventListener('click', function() {\n");
        html.raw("    var current = document.documentElement.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';\n");
        html.raw("    var next = current === 'dark' ? 'light' : 'dark';\n");
        html.raw("    document.documentElement.setAttribute('data-theme', next);\n");
        html.raw("    try { localStorage.setItem(THEME_KEY, next); } catch (e) {}\n");
        html.raw("    syncThemeButton();\n");
        html.raw("  });\n");

        html.raw("  var sidebar = document.getElementById('sidebar');\n");
        html.raw("  var backdrop = document.getElementById('drawerBackdrop');\n");
        html.raw("  function closeDrawer() { sidebar.classList.remove('open'); backdrop.classList.remove('open'); }\n");
        html.raw("  document.getElementById('menuToggleBtn').addEventListener('click', function() {\n");
        html.raw("    sidebar.classList.add('open'); backdrop.classList.add('open');\n");
        html.raw("  });\n");
        html.raw("  document.getElementById('sidebarCloseBtn').addEventListener('click', closeDrawer);\n");
        html.raw("  backdrop.addEventListener('click', closeDrawer);\n");
        html.raw("  sidebar.querySelectorAll('a.toc-link').forEach(function(link) {\n");
        html.raw("    link.addEventListener('click', function() { if (window.innerWidth < 1024) closeDrawer(); });\n");
        html.raw("  });\n");

        html.raw("  var progressState = {};\n");
        html.raw("  try { progressState = JSON.parse(localStorage.getItem(PROGRESS_KEY) || '{}') || {}; } catch (e) { progressState = {}; }\n");
        html.raw("  var cards = Array.prototype.slice.call(document.querySelectorAll('.topic-card[data-topic-id]'));\n");
        html.raw("  var summaryGrid = document.getElementById('summaryChecklistGrid');\n");

        html.raw("  function buildSummaryChecklist() {\n");
        html.raw("    summaryGrid.innerHTML = '';\n");
        html.raw("    cards.forEach(function(card) {\n");
        html.raw("      var id = card.getAttribute('data-topic-id');\n");
        html.raw("      var title = card.querySelector('h3').textContent;\n");
        html.raw("      var row = document.createElement('label');\n");
        html.raw("      row.className = 'checklist-row' + (progressState[id] ? ' done' : '');\n");
        html.raw("      var span = document.createElement('span');\n");
        html.raw("      span.textContent = title;\n");
        html.raw("      var cb = document.createElement('input');\n");
        html.raw("      cb.type = 'checkbox';\n");
        html.raw("      cb.checked = !!progressState[id];\n");
        html.raw("      cb.addEventListener('change', function() { setTopicDone(id, cb.checked); });\n");
        html.raw("      row.appendChild(span);\n");
        html.raw("      row.appendChild(cb);\n");
        html.raw("      summaryGrid.appendChild(row);\n");
        html.raw("    });\n");
        html.raw("  }\n");

        html.raw("  function updateProgressUi() {\n");
        html.raw("    var total = cards.length;\n");
        html.raw("    var done = 0;\n");
        html.raw("    var perSec = {};\n");
        html.raw("    cards.forEach(function(card) {\n");
        html.raw("      var id = card.getAttribute('data-topic-id');\n");
        html.raw("      var sec = card.closest('.guide-section').id;\n");
        html.raw("      if (!perSec[sec]) perSec[sec] = { total: 0, done: 0 };\n");
        html.raw("      perSec[sec].total++;\n");
        html.raw("      var isDone = !!progressState[id];\n");
        html.raw("      if (isDone) { done++; perSec[sec].done++; }\n");
        html.raw("      card.classList.toggle('completed', isDone);\n");
        html.raw("      var cb = card.querySelector('.topic-check');\n");
        html.raw("      if (cb) cb.checked = isDone;\n");
        html.raw("    });\n");
        html.raw("    var pct = total > 0 ? Math.round((done * 100) / total) : 0;\n");
        html.raw("    document.getElementById('globalProgressText').textContent = done + ' / ' + total + ' tematów (' + pct + '%)';\n");
        html.raw("    document.getElementById('globalProgressFill').style.width = pct + '%';\n");
        html.raw("    document.getElementById('sidebarTotalPct').textContent = pct + '%';\n");
        html.raw("    Object.keys(perSec).forEach(function(secId) {\n");
        html.raw("      var badge = document.querySelector('[data-sec-pct=\"' + secId + '\"]');\n");
        html.raw("      if (badge) badge.textContent = Math.round((perSec[secId].done * 100) / perSec[secId].total) + '%';\n");
        html.raw("    });\n");
        html.raw("    buildSummaryChecklist();\n");
        html.raw("  }\n");

        html.raw("  function setTopicDone(id, isDone) {\n");
        html.raw("    if (isDone) progressState[id] = true; else delete progressState[id];\n");
        html.raw("    try { localStorage.setItem(PROGRESS_KEY, JSON.stringify(progressState)); } catch (e) {}\n");
        html.raw("    updateProgressUi();\n");
        html.raw("    applyFilters();\n");
        html.raw("  }\n");

        html.raw("  cards.forEach(function(card) {\n");
        html.raw("    var cb = card.querySelector('.topic-check');\n");
        html.raw("    if (cb) cb.addEventListener('change', function() { setTopicDone(card.getAttribute('data-topic-id'), cb.checked); });\n");
        html.raw("  });\n");

        html.raw("  document.getElementById('markAllDoneBtn').addEventListener('click', function() {\n");
        html.raw("    cards.forEach(function(c) { progressState[c.getAttribute('data-topic-id')] = true; });\n");
        html.raw("    try { localStorage.setItem(PROGRESS_KEY, JSON.stringify(progressState)); } catch (e) {}\n");
        html.raw("    updateProgressUi(); applyFilters();\n");
        html.raw("  });\n");
        html.raw("  document.getElementById('resetProgressBtn').addEventListener('click', function() {\n");
        html.raw("    progressState = {};\n");
        html.raw("    try { localStorage.removeItem(PROGRESS_KEY); } catch (e) {}\n");
        html.raw("    updateProgressUi(); applyFilters();\n");
        html.raw("  });\n");

        html.raw("  var activeFilter = 'all';\n");
        html.raw("  var searchInput = document.getElementById('searchInput');\n");
        html.raw("  var searchStatus = document.getElementById('searchStatus');\n");
        html.raw("  function applyFilters() {\n");
        html.raw("    var query = (searchInput.value || '').trim().toLowerCase();\n");
        html.raw("    var visibleCount = 0;\n");
        html.raw("    cards.forEach(function(card) {\n");
        html.raw("      var id = card.getAttribute('data-topic-id');\n");
        html.raw("      var tags = (card.getAttribute('data-tags') || '').split(' ');\n");
        html.raw("      var matchFilter = (activeFilter === 'all') || (activeFilter === 'todo' && !progressState[id]) || (tags.indexOf(activeFilter) !== -1);\n");
        html.raw("      var matchQuery = !query || card.textContent.toLowerCase().indexOf(query) !== -1;\n");
        html.raw("      var show = matchFilter && matchQuery;\n");
        html.raw("      card.classList.toggle('hidden-by-filter', !show);\n");
        html.raw("      if (show) visibleCount++;\n");
        html.raw("    });\n");
        html.raw("    if (query || activeFilter !== 'all') {\n");
        html.raw("      searchStatus.textContent = 'Widoczne moduły: ' + visibleCount + ' z ' + cards.length;\n");
        html.raw("    } else {\n");
        html.raw("      searchStatus.textContent = '';\n");
        html.raw("    }\n");
        html.raw("    document.querySelectorAll('.guide-section').forEach(function(sec) {\n");
        html.raw("      var secCards = sec.querySelectorAll('.topic-card[data-topic-id]');\n");
        html.raw("      if (secCards.length === 0) return;\n");
        html.raw("      var anyVisible = false;\n");
        html.raw("      secCards.forEach(function(c) { if (!c.classList.contains('hidden-by-filter')) anyVisible = true; });\n");
        html.raw("      sec.style.display = anyVisible ? '' : 'none';\n");
        html.raw("    });\n");
        html.raw("  }\n");

        html.raw("  searchInput.addEventListener('input', applyFilters);\n");
        html.raw("  document.getElementById('clearSearchBtn').addEventListener('click', function() {\n");
        html.raw("    searchInput.value = ''; activeFilter = 'all';\n");
        html.raw("    document.querySelectorAll('.filter-chip').forEach(function(b) { b.classList.toggle('active', b.getAttribute('data-filter') === 'all'); });\n");
        html.raw("    applyFilters();\n");
        html.raw("  });\n");
        html.raw("  document.querySelectorAll('.filter-chip').forEach(function(chip) {\n");
        html.raw("    chip.addEventListener('click', function() {\n");
        html.raw("      activeFilter = chip.getAttribute('data-filter');\n");
        html.raw("      document.querySelectorAll('.filter-chip').forEach(function(b) { b.classList.remove('active'); });\n");
        html.raw("      chip.classList.add('active');\n");
        html.raw("      applyFilters();\n");
        html.raw("    });\n");
        html.raw("  });\n");

        html.raw("  var qaExpanded = false;\n");
        html.raw("  var expandBtn = document.getElementById('expandAllQaBtn');\n");
        html.raw("  expandBtn.addEventListener('click', function() {\n");
        html.raw("    qaExpanded = !qaExpanded;\n");
        html.raw("    document.querySelectorAll('.qa-item').forEach(function(d) { d.open = qaExpanded; });\n");
        html.raw("    expandBtn.textContent = qaExpanded ? 'Zwiń Q&A' : 'Rozwiń Q&A';\n");
        html.raw("  });\n");

        html.raw("  document.querySelectorAll('.copy-btn').forEach(function(btn) {\n");
        html.raw("    btn.addEventListener('click', function() {\n");
        html.raw("      var target = document.getElementById(btn.getAttribute('data-copy-target'));\n");
        html.raw("      if (!target) return;\n");
        html.raw("      var text = target.textContent;\n");
        html.raw("      var done = function() { btn.textContent = 'Skopiowano!'; setTimeout(function() { btn.textContent = 'Kopiuj kod'; }, 1800); };\n");
        html.raw("      if (navigator.clipboard && navigator.clipboard.writeText) {\n");
        html.raw("        navigator.clipboard.writeText(text).then(done).catch(done);\n");
        html.raw("      } else {\n");
        html.raw("        var ta = document.createElement('textarea'); ta.value = text; document.body.appendChild(ta); ta.select();\n");
        html.raw("        try { document.execCommand('copy'); } catch (e) {} document.body.removeChild(ta); done();\n");
        html.raw("      }\n");
        html.raw("    });\n");
        html.raw("  });\n");

        html.raw("  var backBtn = document.getElementById('backToTop');\n");
        html.raw("  window.addEventListener('scroll', function() {\n");
        html.raw("    backBtn.classList.toggle('visible', window.scrollY > 450);\n");
        html.raw("  }, { passive: true });\n");
        html.raw("  backBtn.addEventListener('click', function() { window.scrollTo({ top: 0, behavior: 'smooth' }); });\n");

        html.raw("  if ('IntersectionObserver' in window) {\n");
        html.raw("    var observer = new IntersectionObserver(function(entries) {\n");
        html.raw("      entries.forEach(function(entry) {\n");
        html.raw("        if (entry.isIntersecting) {\n");
        html.raw("          var id = entry.target.id;\n");
        html.raw("          document.querySelectorAll('.toc-link').forEach(function(l) {\n");
        html.raw("            l.classList.toggle('active', l.getAttribute('data-sec') === id);\n");
        html.raw("          });\n");
        html.raw("        }\n");
        html.raw("      });\n");
        html.raw("    }, { rootMargin: '-25% 0px -65% 0px' });\n");
        html.raw("    document.querySelectorAll('.guide-section').forEach(function(s) { observer.observe(s); });\n");
        html.raw("  }\n");

        html.raw("  updateProgressUi();\n");
        html.raw("})();\n");
    }

    private static void appendScriptHighlighter(HtmlBuilder html) {
        html.raw("(function() {\n");
        html.raw("  var keywords = new Set(['public','private','protected','class','interface','enum','record','sealed','permits','final','static','void','return',"
                + "'if','else','for','while','true','false','null','new','throw','throws','import','extends','implements','instanceof','volatile','synchronized',"
                + "'continue','break','try','catch']);\n");
        html.raw("  var types = new Set(['long','int','double','boolean','char','byte','String','Object','Map','HashMap','TreeMap','ArrayDeque','ArrayList','List','Comparator','Arrays',"
                + "'AtomicLong','ByteBuffer','ByteOrder','ConcurrentHashMap','Thread','Math','System','IllegalStateException','IllegalArgumentException','NullPointerException',"
                + "'Order','Side','State','ManagedOrder','VenueQuote','ChildOrder','TickFlyweight','PacketStatus','Quote','SymbolWindow','Event','NewOrderEvent','CancelOrderEvent']);\n");
        html.raw("  function isIdentStart(ch) { return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || ch === '_' || ch === '$'; }\n");
        html.raw("  function isIdentPart(ch) { return isIdentStart(ch) || (ch >= '0' && ch <= '9'); }\n");
        html.raw("  function isDigit(ch) { return ch >= '0' && ch <= '9'; }\n");
        html.raw("  function addSpan(parent, cls, text) {\n");
        html.raw("    if (!cls) { parent.appendChild(document.createTextNode(text)); return; }\n");
        html.raw("    var s = document.createElement('span'); s.className = cls; s.textContent = text; parent.appendChild(s);\n");
        html.raw("  }\n");
        html.raw("  document.querySelectorAll('code.language-java').forEach(function(codeEl) {\n");
        html.raw("    var src = codeEl.textContent;\n");
        html.raw("    var frag = document.createDocumentFragment();\n");
        html.raw("    var i = 0, n = src.length;\n");
        html.raw("    while (i < n) {\n");
        html.raw("      var ch = src.charAt(i);\n");
        html.raw("      if (ch === '/' && i + 1 < n && src.charAt(i + 1) === '/') {\n");
        html.raw("        var end = src.indexOf('\\n', i); if (end === -1) end = n;\n");
        html.raw("        addSpan(frag, 'tok-com', src.slice(i, end)); i = end;\n");
        html.raw("      } else if (ch === '/' && i + 1 < n && src.charAt(i + 1) === '*') {\n");
        html.raw("        var end = src.indexOf('*/', i + 2); end = (end === -1) ? n : end + 2;\n");
        html.raw("        addSpan(frag, 'tok-com', src.slice(i, end)); i = end;\n");
        html.raw("      } else if (ch === '\"' || ch === \"'\") {\n");
        html.raw("        var q = ch, j = i + 1;\n");
        html.raw("        while (j < n) { if (src.charAt(j) === '\\\\') { j += 2; continue; } if (src.charAt(j) === q) { j++; break; } j++; }\n");
        html.raw("        addSpan(frag, 'tok-str', src.slice(i, j)); i = j;\n");
        html.raw("      } else if (ch === '@') {\n");
        html.raw("        var j = i + 1; while (j < n && isIdentPart(src.charAt(j))) j++;\n");
        html.raw("        addSpan(frag, 'tok-ann', src.slice(i, j)); i = j;\n");
        html.raw("      } else if (isDigit(ch)) {\n");
        html.raw("        var j = i + 1;\n");
        html.raw("        while (j < n && (isIdentPart(src.charAt(j)) || src.charAt(j) === '.')) j++;\n");
        html.raw("        addSpan(frag, 'tok-num', src.slice(i, j)); i = j;\n");
        html.raw("      } else if (isIdentStart(ch)) {\n");
        html.raw("        var j = i + 1; while (j < n && isIdentPart(src.charAt(j))) j++;\n");
        html.raw("        var word = src.slice(i, j);\n");
        html.raw("        var cls = keywords.has(word) ? 'tok-kw' : (types.has(word) ? 'tok-type' : null);\n");
        html.raw("        addSpan(frag, cls, word); i = j;\n");
        html.raw("      } else {\n");
        html.raw("        addSpan(frag, null, ch); i++;\n");
        html.raw("      }\n");
        html.raw("    }\n");
        html.raw("    codeEl.textContent = '';\n");
        html.raw("    codeEl.appendChild(frag);\n");
        html.raw("  });\n");
        html.raw("})();\n");
    }
}
