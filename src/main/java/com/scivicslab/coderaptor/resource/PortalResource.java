package com.scivicslab.coderaptor.resource;

import com.scivicslab.coderaptor.config.CodeRaptorConfig;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;

/**
 * Serves the code-raptor portal UI.
 *
 * <p>GET /        — two panes: search forms and the project list on the left; symbol results,
 *                   Javadoc results, documentation pages and build logs on the right
 * <p>GET /search  — redirects to / with the same query (symbol results used to live here)
 */
@Path("/")
@ApplicationScoped
public class PortalResource {

    private static final String COMMON_CSS = """
              :root {
                color-scheme: light;
                --bg-primary: #c4c9d2;
                --bg-secondary: #b9bfca;
                --bg-tertiary: #d5d9e0;
                --user-bg: #d0d8ea;
                --code-bg: #cdd2da;
                --text-primary: #182033;
                --text-secondary: #38415a;
                --accent-blue: #1b3fae;
                --green: #0d4f2e;
                --red: #8a1622;
                --yellow: #5e3d00;
                --mauve: #58289a;
                --cyan: #0b4a5a;
                --on-accent: #ffffff;
                --control-border: #5c6478;
                --border-color: #9ca4b3;
                --shadow: rgba(24,32,51,.28);
                --backdrop: rgba(0,0,0,.45);
              }
              html[data-theme="dusk"] {
                color-scheme: dark;
                --bg-primary: #3d4454;
                --bg-secondary: #343b4a;
                --bg-tertiary: #4a5263;
                --user-bg: #44506e;
                --code-bg: #323846;
                --text-primary: #edf1fa;
                --text-secondary: #c9d0de;
                --accent-blue: #b3c7ff;
                --green: #a5dcb8;
                --red: #ffbcbc;
                --yellow: #f0d08a;
                --mauve: #dcc4fa;
                --cyan: #a0dbe6;
                --on-accent: #182033;
                --control-border: #9ba5ba;
                --border-color: #5f697e;
                --shadow: rgba(12,16,26,.45);
                --backdrop: rgba(0,0,0,.55);
              }
              html[data-theme="black"] {
                color-scheme: dark;
                --bg-primary: #000000;
                --bg-secondary: #101010;
                --bg-tertiary: #1e1e1e;
                --user-bg: #1c2636;
                --code-bg: #0c0c0c;
                --text-primary: #d4d4d4;
                --text-secondary: #a0a0a0;
                --accent-blue: #7db4ff;
                --green: #7fd09a;
                --red: #ff9a9a;
                --yellow: #e0c070;
                --mauve: #cda8f5;
                --cyan: #7fd0dc;
                --on-accent: #000000;
                --control-border: #7a7a7a;
                --border-color: #333333;
                --shadow: rgba(0, 0, 0, 0.7);
                --backdrop: rgba(0, 0, 0, 0.7);
              }
              html[data-theme="zenburn"] {
                color-scheme: dark;
                --bg-primary: #3f3f3f;
                --bg-secondary: #333333;
                --bg-tertiary: #4a4a4a;
                --user-bg: #4a5058;
                --code-bg: #2f2f2f;
                --text-primary: #dcdccc;
                --text-secondary: #c8c8b8;
                --accent-blue: #94cfd3;
                --green: #aed0ae;
                --red: #ecbcbc;
                --yellow: #f0dfaf;
                --mauve: #e6c0e0;
                --cyan: #93e0e3;
                --on-accent: #2b2b2b;
                --control-border: #a0a094;
                --border-color: #5f5f5f;
                --shadow: rgba(0, 0, 0, 0.45);
                --backdrop: rgba(0, 0, 0, 0.55);
              }
              html[data-theme="dracula"] {
                color-scheme: dark;
                --bg-primary: #282a36;
                --bg-secondary: #21222c;
                --bg-tertiary: #383a4a;
                --user-bg: #3d3a56;
                --code-bg: #1e1f29;
                --text-primary: #f8f8f2;
                --text-secondary: #b9c0dc;
                --accent-blue: #c9a6fb;
                --green: #50fa7b;
                --red: #ff9c9c;
                --yellow: #f1fa8c;
                --mauve: #ff92d0;
                --cyan: #8be9fd;
                --on-accent: #21222c;
                --control-border: #8791bd;
                --border-color: #44475a;
                --shadow: rgba(0, 0, 0, 0.5);
                --backdrop: rgba(0, 0, 0, 0.6);
              }
              html[data-theme="chalkboard"] {
                color-scheme: dark;
                --bg-primary: #1a4534;
                --bg-secondary: #153a2b;
                --bg-tertiary: #245440;
                --user-bg: #295c47;
                --code-bg: #113125;
                --text-primary: #f2f5ee;
                --text-secondary: #c8d8ca;
                --accent-blue: #aae6ca;
                --green: #9fe0ad;
                --red: #ffc0b8;
                --yellow: #f2dc86;
                --mauve: #e0c8fa;
                --cyan: #9ce2dc;
                --on-accent: #0e261b;
                --control-border: #8fb29f;
                --border-color: #37664f;
                --shadow: rgba(0, 16, 9, 0.5);
                --backdrop: rgba(0, 16, 9, 0.6);
              }
              html[data-theme="wine"] {
                color-scheme: dark;
                --bg-primary: #330d14;
                --bg-secondary: #26080e;
                --bg-tertiary: #461821;
                --user-bg: #54202b;
                --code-bg: #20060b;
                --text-primary: #f3e2e0;
                --text-secondary: #d3b0b0;
                --accent-blue: #f5c2a0;
                --green: #9bd6a4;
                --red: #ffa3a3;
                --yellow: #efcb80;
                --mauve: #e3b8f0;
                --cyan: #92d4dc;
                --on-accent: #26080e;
                --control-border: #a87880;
                --border-color: #6e3240;
                --shadow: rgba(10, 0, 3, 0.6);
                --backdrop: rgba(10, 0, 3, 0.65);
              }
              html[data-theme="light-clean"] {
                color-scheme: light;
                --bg-primary: #ffffff;
                --bg-secondary: #f0f2f5;
                --bg-tertiary: #e4e6eb;
                --user-bg: #e7f3ff;
                --code-bg: #f6f8fa;
                --text-primary: #1c1e21;
                --text-secondary: #5e656e;
                --accent-blue: #0260ce;
                --green: #03742b;
                --red: #c90632;
                --yellow: #825e00;
                --mauve: #7542db;
                --cyan: #026e85;
                --on-accent: #ffffff;
                --control-border: #7e8185;
                --border-color: #ced0d4;
                --shadow: rgba(28,30,33,.22);
                --backdrop: rgba(0,0,0,.45);
              }
              html[data-theme="light-warm"] {
                color-scheme: light;
                --bg-primary: #faf6f0;
                --bg-secondary: #f0ebe3;
                --bg-tertiary: #e6dfd5;
                --user-bg: #eee8de;
                --code-bg: #ede7dd;
                --text-primary: #3d3529;
                --text-secondary: #695f50;
                --accent-blue: #34667f;
                --green: #45693a;
                --red: #a53e40;
                --yellow: #7c5b01;
                --mauve: #725393;
                --cyan: #226b67;
                --on-accent: #ffffff;
                --control-border: #867b6d;
                --border-color: #d5cec4;
                --shadow: rgba(61,53,41,.22);
                --backdrop: rgba(0,0,0,.45);
              }
              * { box-sizing: border-box; margin: 0; padding: 0; }
              html { height: 100%; }
              body { height: 100%; height: 100dvh; }
              body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; font-size: 15px;
                     background: var(--bg-primary); color: var(--text-primary);
                     display: flex; flex-direction: column; overflow: hidden; }

              /* ── Header ── */
              header {
                background: var(--bg-secondary);
                border-bottom: 1px solid var(--border-color);
                padding: 0.55rem 1.2rem; flex-shrink: 0;
                display: flex; align-items: center; gap: 1.5rem; flex-wrap: wrap;
              }
              .header-brand { display: flex; align-items: baseline; gap: 0.75rem; }
              .header-brand h1 { font-size: 1.1rem; font-weight: 700; }
              .header-brand h1 a { color: inherit; text-decoration: none; }
              .header-brand h1 a:hover { color: var(--accent-blue); }
              .header-brand p  { font-size: 12px; color: var(--text-secondary); }

              .search-forms { display: flex; gap: 1rem; flex-wrap: wrap; margin-left: auto; align-items: center; }
              .search-group { display: flex; gap: 0.4rem; align-items: center; }
              .search-group label {
                font-size: 12px; color: var(--text-secondary);
                white-space: nowrap; font-weight: 600;
                text-transform: uppercase; letter-spacing: 0.05em;
              }
              .search-group input[type=text] {
                padding: 0.32rem 0.7rem; border-radius: 6px;
                border: 1px solid var(--control-border);
                background: var(--bg-primary); color: var(--text-primary);
                font-size: 15px; flex: 1; min-width: 0; outline: none;
              }
              .search-group input[type=text]:focus { border-color: var(--accent-blue); }
              .search-group input[type=text]::placeholder { color: var(--text-secondary); }
              .search-group select {
                padding: 0.32rem 0.5rem; border-radius: 6px;
                border: 1px solid var(--control-border);
                background: var(--bg-tertiary); color: var(--text-primary);
                font-size: 13px; cursor: pointer; outline: none;
              }
              .btn {
                padding: 0.32rem 0.8rem; border-radius: 6px;
                border: 1px solid var(--control-border);
                background: var(--bg-tertiary); color: var(--text-primary);
                font-size: 13px; font-weight: 600; cursor: pointer;
                white-space: nowrap;
              }
              .btn:hover { border-color: var(--green); color: var(--green); }
              .btn:disabled { opacity: 0.5; cursor: not-allowed; }
              .btn-primary { background: var(--green); color: var(--on-accent); border-color: var(--green); }
              .btn-primary:hover { background: var(--green); border-color: var(--on-accent); color: var(--on-accent); }

              .separator { width: 1px; height: 24px; background: var(--border-color); margin: 0 0.2rem; align-self: center; flex-shrink: 0; }

              /* ── Two panes: search forms and projects on the left, what was asked for on the right ── */
              #layout { flex: 1; display: flex; min-height: 0; }
              #left  { width: 460px; flex-shrink: 0; display: flex; flex-direction: column; min-height: 0; }
              .left-tabs { display: flex; gap: 0.2rem; padding: 0.5rem 1rem 0; border-bottom: 1px solid var(--border-color); flex-shrink: 0; }
              .left-tab { background: none; border: 1px solid transparent; border-bottom: none; color: var(--text-secondary);
                          padding: 0.35rem 0.9rem; font-size: 13px; font-weight: 600; cursor: pointer; border-radius: 6px 4px 0 0;
                          text-transform: uppercase; letter-spacing: 0.05em; }
              .left-tab:hover { color: var(--text-primary); }
              .left-tab.active { color: var(--green); border-color: var(--border-color); background: var(--bg-primary); margin-bottom: -1px; }
              .left-panel { display: none; flex: 1; min-height: 0; overflow-y: auto; padding: 1rem; }
              .left-panel.active { display: block; }
              #panel-chat.active { display: flex; flex-direction: column; overflow: hidden; }
              #right { flex: 1; min-width: 0; overflow-y: auto; }
              /* Draggable divider between the two panes. */
              #pane-splitter { flex: 0 0 6px; cursor: col-resize; background: var(--border-color);
                               border-left: 1px solid var(--border-color); border-right: 1px solid var(--border-color); }
              #pane-splitter:hover { background: var(--green); }
              /* While dragging, freeze the iframe so it does not swallow the mouse. */
              body.pane-dragging { cursor: col-resize; user-select: none; }
              body.pane-dragging #doc-frame { pointer-events: none; }
              .view { display: none; padding: 1rem 1.5rem; }
              .view.active { display: block; }
              #view-doc.active, #view-build.active { display: flex; flex-direction: column; height: 100%; padding: 0; }

              .section-label {
                font-size: 12px; font-weight: 600; color: var(--text-secondary);
                text-transform: uppercase; letter-spacing: 0.06em;
                margin-bottom: 0.6rem;
                border-bottom: 1px solid var(--border-color); padding-bottom: 0.35rem;
                display: flex; align-items: center; gap: 0.5rem;
              }
              .count-badge {
                font-size: 12px; font-weight: 600;
                background: var(--bg-tertiary); color: var(--green);
                border: 1px solid var(--border-color); border-radius: 6px;
                padding: 0.05rem 0.4rem; font-family: monospace;
              }
              .status-row {
                padding: 10px 14px; font-size: 13px; color: var(--text-secondary);
                background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 8px;
                margin-bottom: 1.5rem;
              }
              .status-row.error { color: var(--red); }

              /* ── Build action buttons ── */
              .build-btn {
                font-size: 12px; padding: 0.1rem 0.5rem;
                border-radius: 6px; border: 1px solid var(--control-border);
                background: var(--bg-tertiary); color: var(--text-secondary);
                cursor: pointer; font-family: 'SFMono-Regular', Consolas, monospace;
                min-width: 3rem; text-align: center; flex-shrink: 0;
              }
              .build-btn:hover:not(:disabled) { border-color: var(--green); color: var(--green); }
              .build-btn:disabled { opacity: 0.5; cursor: not-allowed; }
              .build-btn-running { border-color: var(--yellow) !important; color: var(--yellow) !important;
                                   animation: blink 1s step-start infinite; }
              .build-btn-ok  { border-color: var(--green) !important; color: var(--green) !important; }
              .build-btn-err { border-color: var(--red)    !important; color: var(--red)    !important; }
              @keyframes blink { 50% { opacity: 0.45; } }
            """;

    // ── Portal page (/) ──────────────────────────────────────────────────────
    // Joined at run time: as one compile-time constant the page is longer than a class file can hold.
    private static final String PORTAL_HTML = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0, viewport-fit=cover">
              <meta name="theme-color" content="#b9bfca">
              <title>code-raptor</title>
              <script>
                // Before the style is applied, so a saved theme does not flash the default one first.
                // Names other programs of the family used to save are read as the theme that replaced them.
                function themeName(saved) {
                  if (saved === 'forest') return 'chalkboard'; // the name Chalkboard had at first
                  if (['mist', 'dusk', 'black', 'zenburn', 'dracula', 'chalkboard', 'wine', 'light-clean', 'light-warm'].includes(saved)) return saved;
                  return String(saved).startsWith('dark-') ? 'dusk' : 'mist';
                }
                document.documentElement.setAttribute('data-theme', themeName(localStorage.getItem('code-raptor-theme')));
              </script>
              <link rel="icon" href="data:image/svg+xml,<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'><text y='.9em' font-size='90'>🦅</text></svg>">
              <style>
            """.concat(COMMON_CSS).concat("""
                /* ── Project list ── */
                .project-list { background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 8px 8px 0 0; overflow: hidden; }
                .project-row { display: flex; flex-wrap: wrap; align-items: center; gap: 6px 10px; padding: 8px 12px; border-bottom: 1px solid var(--border-color); }
                .project-row:last-child { border-bottom: none; }
                .project-name { font-size: 13px; font-weight: 700; flex-basis: 100%; }
                .project-name a { color: var(--text-primary); text-decoration: none; }
                .project-name a:hover { color: var(--accent-blue); text-decoration: underline; }
                .project-labels { flex: 1; display: flex; flex-wrap: wrap; gap: 0.4rem; align-items: center; }
                .tag { font-size: 12px; padding: 0.1rem 0.45rem; border-radius: 6px; border: 1px solid var(--border-color); font-family: 'SFMono-Regular', Consolas, monospace; }
                .tag-lang    { background: var(--bg-tertiary); color: var(--mauve); }
                .tag-build   { background: var(--bg-tertiary); color: var(--accent-blue); }
                .tag-docs    { background: var(--bg-tertiary); color: var(--green); }
                .tag-unknown { background: var(--bg-tertiary); color: var(--text-secondary); }

                /* ── Search result cards (Javadoc) ── */
                .result-list { background: var(--bg-secondary); border: 1px solid var(--border-color); border-radius: 8px; overflow: hidden; margin-bottom: 1.5rem; }
                .result-row { padding: 8px 14px; border-bottom: 1px solid var(--border-color); font-size: 13px; }
                .result-row:last-child { border-bottom: none; }
                .hit-title { font-weight: 700; color: var(--text-primary); }
                .hit-title a { color: var(--text-primary); text-decoration: none; }
                .hit-title a:hover { color: var(--accent-blue); text-decoration: underline; }
                .hit-url { font-family: 'SFMono-Regular', Consolas, monospace; color: var(--accent-blue); font-size: 12px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
                .hit-snippet { color: var(--text-secondary); font-size: 13px; margin-top: 2px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

                /* ── Pager ── */
                .pager { display: flex; align-items: center; gap: 0.5rem; padding: 8px 14px; background: var(--bg-secondary); border: 1px solid var(--border-color); border-top: none; border-radius: 0 0 8px 8px; font-size: 13px; color: var(--text-secondary); margin-bottom: 1.5rem; }
                .pager-info { flex: 1; }
                .pager .btn { padding: 0.2rem 0.6rem; font-size: 12px; }
                .pager .btn:disabled { opacity: 0.35; cursor: not-allowed; }
                .pager-pages { display: flex; gap: 0.25rem; flex-wrap: wrap; }
                .pager-page { padding: 0.2rem 0.55rem; border-radius: 6px; font-size: 12px; border: 1px solid var(--control-border); background: var(--bg-tertiary); color: var(--text-primary); cursor: pointer; }
                .pager-page.active { background: var(--green); color: var(--on-accent); border-color: var(--green); font-weight: 700; }
                .pager-page:hover:not(.active) { border-color: var(--green); color: var(--green); }
                .pager-ellipsis { padding: 0.2rem 0.3rem; font-size: 12px; color: var(--text-secondary); }

                .filter-input { padding: 0.18rem 0.55rem; border-radius: 6px; border: 1px solid var(--control-border); background: var(--bg-primary); color: var(--text-primary); font-size: 12px; width: 120px; outline: none; font-weight: 400; text-transform: none; letter-spacing: 0; }
                .filter-input:focus { border-color: var(--accent-blue); }
                .filter-input::placeholder { color: var(--text-secondary); }
                select.page-size { padding: 0.18rem 0.4rem; border-radius: 6px; border: 1px solid var(--control-border); background: var(--bg-tertiary); color: var(--text-primary); font-size: 12px; cursor: pointer; outline: none; }

                /* ── Build actions column ── */
                .project-actions { display: flex; gap: 0.3rem; align-items: center; flex-shrink: 0; }

                /* ── Result summary bar ── */
                .result-summary {
                  display: flex; align-items: baseline; gap: 0.75rem; flex-wrap: wrap;
                  padding: 0.6rem 0; margin-bottom: 1.5rem;
                  border-bottom: 1px solid var(--border-color);
                }
                .result-count { font-weight: 700; font-size: 1.05rem; }
                .result-query { color: var(--green); font-family: 'SFMono-Regular', Consolas, monospace; font-size: 1rem; }
                .result-type-badge {
                  font-size: 12px; padding: 0.12rem 0.5rem; border-radius: 6px;
                  background: var(--bg-tertiary); color: var(--accent-blue);
                  border: 1px solid var(--border-color); font-family: monospace;
                }
                .result-range { color: var(--text-secondary); font-size: 13px; margin-left: auto; }

                /* ── File group (OpenGrok style) ── */
                .file-group { margin-bottom: 1.5rem; border-radius: 8px; overflow: hidden; }

                .file-header {
                  display: flex; align-items: center; gap: 1rem;
                  padding: 0.45rem 1rem;
                  background: var(--bg-secondary);
                  border-left: 3px solid var(--accent-blue);
                  border-bottom: 1px solid var(--border-color);
                  border-radius: 6px 4px 0 0;
                }
                .file-path {
                  font-family: 'SFMono-Regular', Consolas, monospace;
                  color: var(--accent-blue); font-size: 15px; font-weight: 600;
                  flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
                  text-decoration: none;
                }
                a.file-path:hover { text-decoration: underline; }
                .file-project {
                  color: var(--mauve); font-weight: 700;
                }
                .file-path-rest { color: var(--text-secondary); font-weight: 400; }
                .match-count {
                  color: var(--text-secondary); font-size: 12px;
                  background: var(--bg-tertiary); border: 1px solid var(--border-color);
                  border-radius: 6px; padding: 0.05rem 0.4rem;
                  white-space: nowrap; font-family: monospace;
                }

                /* ── Code lines table ── */
                .result-lines {
                  border: 1px solid var(--border-color); border-top: none;
                  border-radius: 0 0 8px 8px;
                  background: var(--code-bg);
                  overflow-x: auto;
                }
                .result-line {
                  display: flex; align-items: stretch; width: max-content; min-width: 100%;
                  border-bottom: 1px solid var(--border-color);
                }
                .result-line:last-child { border-bottom: none; }
                .result-line:hover { background: var(--bg-secondary); }

                .line-num {
                  min-width: 4.5rem; text-align: right;
                  padding: 0.25rem 0.75rem;
                  color: var(--text-secondary);
                  font-family: 'SFMono-Regular', Consolas, monospace; font-size: 13px;
                  text-decoration: none; user-select: none;
                  border-right: 1px solid var(--border-color);
                  background: var(--bg-secondary); flex-shrink: 0;
                  position: sticky; left: 0;
                  display: flex; align-items: center; justify-content: flex-end;
                }
                .line-num:hover { color: var(--accent-blue); text-decoration: underline; }

                .line-code {
                  padding: 0.25rem 1rem;
                  font-family: 'SFMono-Regular', Consolas, monospace; font-size: 13px;
                  white-space: pre;
                  color: var(--text-primary); flex: 1; align-self: center;
                }

                mark.hl {
                  background: var(--code-bg); color: var(--yellow); font-weight: 700;
                  border-radius: 2px; padding: 0.05em 0.1em;
                  font-style: normal;
                }

                /* ── Pagination ── */
                .pagination {
                  display: flex; align-items: center; gap: 0.4rem;
                  justify-content: center; margin: 2.5rem 0 1.5rem; flex-wrap: wrap;
                }
                .page-btn {
                  padding: 0.3rem 0.75rem; border-radius: 6px;
                  border: 1px solid var(--control-border);
                  background: var(--bg-secondary); color: var(--text-primary);
                  font-size: 13px; cursor: pointer; text-decoration: none;
                  display: inline-block;
                }
                .page-btn:hover:not([disabled]):not(.active) { border-color: var(--accent-blue); color: var(--accent-blue); }
                .page-btn.active { background: var(--accent-blue); color: var(--on-accent); border-color: var(--accent-blue); font-weight: 700; cursor: default; }
                .page-btn[disabled] { opacity: 0.35; cursor: not-allowed; pointer-events: none; }
                .page-ellipsis { padding: 0.3rem 0.3rem; color: var(--text-secondary); font-size: 13px; align-self: center; }

                .no-results { color: var(--text-secondary); padding: 2rem 0; text-align: center; font-size: 15px; }
                .loading { color: var(--text-secondary); padding: 2rem 0; text-align: center; }

                /* ── Left pane ── */
                .left-section { margin-bottom: 1.2rem; }
                .left-section .search-group { margin-bottom: 0.4rem; }
                .left-section .search-group label { width: 4.2rem; }

                /* ── Right pane ── */
                .empty-guide { color: var(--text-secondary); font-size: 15px; padding: 3rem 1rem; text-align: center; line-height: 1.8; }
                .doc-toolbar {
                  display: flex; align-items: center; gap: 0.8rem;
                  padding: 0.35rem 1rem; flex-shrink: 0;
                  background: var(--bg-secondary); border-bottom: 1px solid var(--border-color);
                }
                .doc-title { flex: 1; font-family: monospace; font-size: 13px; font-weight: 700;
                             overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
                #doc-frame { flex: 1; width: 100%; border: 0; background: #fff; }

                /* ── AI Chat ── */
                .chat-head { display: flex; gap: 0.5rem; align-items: center; margin-bottom: 0.6rem; flex-shrink: 0; }
                .chat-head select { flex: 1; min-width: 0; }
                #chat-messages { flex: 1; min-height: 0; overflow-y: auto; display: flex; flex-direction: column; gap: 0.6rem; padding-bottom: 0.5rem; }
                .chat-guide { color: var(--text-secondary); font-size: 13px; line-height: 1.6; }
                .chat-msg { padding: 0.5rem 0.7rem; border-radius: 6px; font-size: 13px; line-height: 1.55;
                            white-space: pre-wrap; word-break: break-word; }
                .chat-user { background: var(--bg-tertiary); align-self: flex-end; max-width: 90%; }
                .chat-assistant { background: var(--bg-secondary); border: 1px solid var(--border-color); }
                .chat-assistant.streaming { border-color: var(--accent-blue); }
                .chat-error { color: var(--red); border: 1px solid var(--red); }
                .chat-msg code { font-family: 'SFMono-Regular', Consolas, monospace; font-size: 13px;
                                 background: var(--bg-primary); padding: 0.05rem 0.3rem; border-radius: 6px; }
                .chat-code { font-family: 'SFMono-Regular', Consolas, monospace; font-size: 12px; background: var(--bg-primary);
                             padding: 0.5rem 0.6rem; border-radius: 6px; overflow-x: auto; white-space: pre; margin: 0.3rem 0; }
                .chat-search { font-family: 'SFMono-Regular', Consolas, monospace; font-size: 12px; color: var(--accent-blue);
                               cursor: pointer; padding: 0.15rem 0.4rem; border-left: 2px solid var(--accent-blue); }
                .chat-search:hover { background: var(--bg-secondary); }
                .chat-input { flex-shrink: 0; display: flex; flex-direction: column; gap: 0.4rem; padding-top: 0.5rem;
                              border-top: 1px solid var(--border-color); }
                .chat-input textarea { width: 100%; resize: vertical; padding: 0.4rem 0.6rem; border-radius: 6px;
                                       border: 1px solid var(--control-border); background: var(--bg-primary); color: var(--text-primary);
                                       font-family: inherit; font-size: 13px; outline: none; }
                .chat-input textarea:focus { border-color: var(--accent-blue); }
                .chat-buttons { display: flex; gap: 0.4rem; justify-content: flex-end; }
                .log-header {
                  display: flex; align-items: center; gap: 1rem;
                  padding: 0.35rem 1rem;
                  background: var(--bg-secondary); border-bottom: 1px solid var(--border-color);
                  flex-shrink: 0;
                }
                .log-title  { font-family: monospace; font-size: 13px; font-weight: 700; flex: 1; }
                .log-status { font-size: 12px; color: var(--text-secondary); font-family: monospace; }
                .log-rerun  {
                  background: none; border: 1px solid var(--control-border); color: var(--text-secondary);
                  border-radius: 6px; cursor: pointer; padding: 0.1rem 0.55rem; font-size: 12px;
                }
                .log-rerun:hover  { border-color: var(--accent-blue); color: var(--accent-blue); }
                .log-close  {
                  background: none; border: 1px solid var(--control-border); color: var(--text-secondary);
                  border-radius: 6px; cursor: pointer; padding: 0.1rem 0.55rem; font-size: 12px;
                }
                .log-close:hover  { border-color: var(--red); color: var(--red); }
                #build-log-output {
                  flex: 1; overflow-y: auto; padding: 0.6rem 1rem;
                  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', monospace;
                  font-size: 13px; line-height: 1.45; color: var(--text-primary);
                  white-space: pre-wrap; word-break: break-word;
                  background: var(--code-bg);
                }

                /* ── Theme choice, list button, bottom buttons ── */
                .theme-select { padding: 0.32rem 0.5rem; border-radius: 6px; border: 1px solid var(--control-border);
                                background: var(--bg-tertiary); color: var(--text-primary); font-size: 13px; cursor: pointer; }
                #list-toggle, #pane-tabs, #pane-curtain { display: none; }
                ::placeholder { color: var(--text-secondary); opacity: 1; }
                #left { max-width: calc(100vw - 300px); }
                #pane-splitter { position: relative; z-index: 2; touch-action: none; }

                @media (pointer: coarse) {
                  button, select, input[type=text], textarea { min-height: 40px; }
                  button, select { min-width: 40px; }
                  /* A wider area to take hold of than the line that is drawn. */
                  #pane-splitter::before { content: ''; position: absolute; top: 0; bottom: 0; left: -9px; right: -9px; }
                }

                @media (max-width: 1099px) {
                  header { padding-top: max(0.4rem, env(safe-area-inset-top));
                           padding-left: max(0.75rem, env(safe-area-inset-left)); padding-right: max(0.75rem, env(safe-area-inset-right));
                           column-gap: 0.75rem; row-gap: 0.4rem; }
                  #pane-splitter { display: none; }
                  #layout { position: relative; }
                  .log-header, .doc-toolbar { flex-wrap: wrap; gap: 0.5rem; }
                  .log-title, .doc-title { min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
                  .result-query, .hit-title { overflow-wrap: anywhere; }
                }

                /* Tablet, phone on its side: the result fills the width, the search side is laid over it. */
                @media (min-width: 700px) and (max-width: 1099px) {
                  #list-toggle { display: inline-block; }
                  /* !important: against the width dragged on a wide screen, an inline style. */
                  #left { position: absolute; top: 0; bottom: 0; left: 0; z-index: 20; width: min(420px, 85vw) !important;
                          max-width: none; background: var(--bg-primary); border-right: 1px solid var(--control-border);
                          box-shadow: 4px 0 24px var(--shadow); padding-left: env(safe-area-inset-left);
                          transform: translateX(-105%); visibility: hidden;
                          transition: transform 0.2s ease, visibility 0.2s; }
                  #layout.list-open #left { transform: none; visibility: visible; }
                  #layout.list-open #pane-curtain { display: block; position: absolute; inset: 0; z-index: 19; background: var(--backdrop); }
                }

                /* Upright phone: one side at a time, chosen by the buttons at the bottom. */
                @media (max-width: 699px) {
                  .header-brand p { display: none; }
                  .search-forms { gap: 0.5rem; }
                  #left { width: 100% !important; max-width: none; }
                  #layout[data-pane=search] #right, #layout[data-pane=result] #left { display: none; }
                  .view { padding: 0.75rem; }
                  .left-panel { padding: 0.75rem; }
                  .search-group { flex-wrap: wrap; }
                  .search-group input[type=text] { flex: 1 1 5rem; }
                  input[type=text], select, textarea, .search-group input[type=text], .search-group select,
                  .chat-input textarea, select.page-size, .filter-input, .theme-select { font-size: 16px; }
                  #pane-tabs { display: flex; flex: 0 0 auto; background: var(--bg-secondary); border-top: 1px solid var(--border-color);
                               padding: 0 env(safe-area-inset-right) env(safe-area-inset-bottom) env(safe-area-inset-left); }
                  #pane-tabs button { flex: 1; min-height: 48px; border: 0; background: none; cursor: pointer;
                                      font-size: 13px; font-weight: 600; color: var(--text-secondary); }
                  #pane-tabs button[aria-pressed=true] { background: var(--bg-tertiary); color: var(--accent-blue); }
                }

                /* Little height: a phone on its side. */
                @media (max-width: 1099px) and (max-height: 499px) {
                  header { padding-top: 2px; padding-bottom: 2px; }
                  .header-brand p { display: none; }
                  #pane-tabs button { min-height: 40px; }
                }
              </style>
            </head>
            """).concat("""
            <body>

            <header>
              <button class="btn" id="list-toggle" onclick="toggleList()" title="Search and projects" aria-label="Search and projects">&#9776;</button>
              <div class="header-brand">
                <h1><a href="./">🦅 code-raptor</a></h1>
                <p id="project-count-header">Cross-project symbol &amp; Javadoc search</p>
              </div>
              <div class="search-forms">
                <select id="rebuild-target" class="page-size" title="What to rebuild for every project">
                  <option value="symbol">Symbol</option>
                  <option value="javadoc">Javadoc</option>
                  <option value="projects">Projects</option>
                  <option value="all">All</option>
                </select>
                <button class="btn" id="rebuild-btn" data-task="rebuild" onclick="doRebuild(this)"
                        title="Rebuild what the selected search reads, for every project">&#8635; Rebuild</button>
                <select id="theme-select" class="theme-select" title="Theme" aria-label="Theme" onchange="setTheme(this.value)">
                  <option value="mist">Mist</option>
                  <option value="dusk">Dusk</option>
                  <option value="black">Black</option>
                  <option value="zenburn">Zenburn</option>
                  <option value="dracula">Dracula</option>
                  <option value="chalkboard">Chalkboard</option>
                  <option value="wine">Wine</option>
                  <option value="light-clean">Light Clean</option>
                  <option value="light-warm">Light Warm</option>
                </select>
              </div>
            </header>

            <div id="layout" data-pane="search">
              <div id="left">
                <div class="left-tabs">
                  <button class="left-tab active" data-panel="search" onclick="showLeftPanel('search')">Search</button>
                  <button class="left-tab" data-panel="chat" onclick="showLeftPanel('chat')">AI Chat</button>
                </div>

                <div class="left-panel active" id="panel-search">
                <div class="left-section">
                  <div class="section-label">Search</div>
                  <div class="search-group">
                    <label>Symbol</label>
                    <input type="text" id="symbol-input" placeholder="e.g. addIIActor"
                           onkeydown="if(event.key==='Enter') goSearch()">
                    <select id="symbol-type">
                      <option value="references">references</option>
                      <option value="definition">definition</option>
                      <option value="grep">grep</option>
                      <option value="files">files</option>
                    </select>
                    <button class="btn btn-primary" onclick="goSearch()">Search</button>
                  </div>
                  <div class="search-group">
                    <label>Javadoc</label>
                    <input type="text" id="javadoc-input" placeholder="e.g. ActorRef tell"
                           onkeydown="if(event.key==='Enter') javadocSearch()">
                    <button class="btn btn-primary" onclick="javadocSearch()">Search</button>
                  </div>
                </div>

                <div id="projects-section" class="left-section">
                  <div class="section-label">
                    Projects
                    <span id="projects-count" class="count-badge"></span>
                    <span style="margin-left:auto;display:flex;align-items:center;gap:0.5rem;">
                      <input type="text" id="project-filter" class="filter-input"
                             placeholder="filter…" oninput="filterProjects(this.value)">
                      <select class="page-size" id="page-size-select" onchange="setPageSize(+this.value)">
                        <option value="20" selected>20</option>
                        <option value="50">50</option>
                        <option value="100">100</option>
                      </select>
                    </span>
                  </div>
                  <div id="projects-list"><div class="status-row">Loading…</div></div>
                  <div id="projects-pager" class="pager" style="display:none">
                    <span class="pager-info" id="pager-info"></span>
                    <div class="pager-pages" id="pager-pages"></div>
                    <button class="btn" id="pager-prev" onclick="changePage(currentPage-1)">&#8249;</button>
                    <button class="btn" id="pager-next" onclick="changePage(currentPage+1)">&#8250;</button>
                  </div>
                </div>
                </div>

                <div class="left-panel" id="panel-chat">
                  <div class="chat-head">
                    <select id="chat-model" class="page-size" title="LLM on the GPU broker"></select>
                    <button class="log-rerun" onclick="clearChat()" title="Forget this conversation">Clear</button>
                  </div>
                  <div id="chat-messages">
                    <div class="chat-guide">Ask about the code in the works directory. The LLM runs
                      code-raptor's Symbol and Javadoc searches itself and answers from the results.
                      The conversation is kept only on this page; reloading clears it.</div>
                  </div>
                  <div class="chat-input">
                    <textarea id="chat-input" rows="3" placeholder="e.g. Where is requestFromWorker defined?"
                              onkeydown="chatKey(event)"></textarea>
                    <div class="chat-buttons">
                      <button class="btn btn-primary" id="chat-send" onclick="sendChat()">Send</button>
                      <button class="btn" id="chat-stop" onclick="stopChat()" style="display:none">&#9632; Stop</button>
                    </div>
                  </div>
                </div>
              </div>

              <div id="pane-curtain" onclick="closeList()"></div>
              <div id="pane-splitter" title="Drag to resize"></div>

              <div id="right">
                <div class="view active" id="view-empty">
                  <div class="empty-guide">
                    Search a symbol or Javadoc to begin.<br>
                    Search results, Javadoc pages and build logs appear here.
                  </div>
                </div>

                <div class="view" id="view-symbol">
                  <div id="symbol-summary" class="result-summary"></div>
                  <div id="symbol-results"></div>
                  <div id="symbol-pagination"></div>
                </div>

                <div class="view" id="view-javadoc">
                  <div class="section-label">
                    Javadoc results
                    <span id="javadoc-count" class="count-badge"></span>
                  </div>
                  <div id="javadoc-results"></div>
                </div>

                <div class="view" id="view-doc">
                  <div class="doc-toolbar">
                    <button class="log-rerun" onclick="goBack()">&#8592; back</button>
                    <span class="doc-title" id="doc-title"></span>
                    <button class="log-rerun" onclick="openDocInNewTab()">open in new tab &#8599;</button>
                  </div>
                  <iframe id="doc-frame" title="Documentation"></iframe>
                </div>

                <div class="view" id="view-build">
                  <div class="log-header">
                    <span class="log-title" id="log-title">Build output</span>
                    <span class="log-status" id="log-status"></span>
                    <button class="log-close" id="log-stop-btn" onclick="stopBuild(this)" style="display:none"
                            title="End the running command and skip the remaining steps">&#9632; Stop</button>
                    <button class="log-rerun" id="log-rerun-btn" onclick="rerunBuild()" style="display:none">&#9654; Re-run</button>
                    <button class="log-close" onclick="closeLog()">&#10005; close</button>
                  </div>
                  <pre id="build-log-output"></pre>
                </div>
              </div>
            </div>

            <nav id="pane-tabs">
              <button data-pane="search" aria-pressed="true" onclick="showPane('search')">Search</button>
              <button data-pane="result" aria-pressed="false" onclick="showPane('result')">Result</button>
            </nav>

            <script>
              // The code editor (code-server). When the server is given a URL for it (code.raptor.editor-url, relative
              // to this page, e.g. "editor/"), the editor is served under this page's own address; otherwise it is the
              // code-server of the same host on port 8080, which is how code-raptor was first set up.
              const EDITOR_URL = '%%EDITOR_URL%%';
              function editorHost() { return EDITOR_URL ? location.host : location.hostname + ':8080'; }
              function editorBase() {
                return EDITOR_URL ? new URL(EDITOR_URL, location.href).href.replace(/\\/$/, '') : 'http://' + editorHost();
              }
              function esc(s) { return String(s??'').replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;'); }
              function shortPath(p) { const m = p.match(/\\/works\\/(.+)/); return m ? m[1] : p; }
              function enc(s) { return encodeURIComponent(s); }
              function show(id) { document.getElementById(id).style.display = ''; }
              function hide(id) { document.getElementById(id).style.display = 'none'; }
              function setInner(id, html) { document.getElementById(id).innerHTML = html; }

              // ── Theme ──────────────────────────────────────────────────────
              function applyTheme(name) {
                document.documentElement.setAttribute('data-theme', name);
                document.getElementById('theme-select').value = name;
                // The browser's own bar on a phone takes the colour of the header.
                document.querySelector('meta[name=theme-color]').content =
                  getComputedStyle(document.documentElement).getPropertyValue('--bg-secondary').trim();
              }
              function setTheme(name) { localStorage.setItem('code-raptor-theme', name); applyTheme(name); }
              applyTheme(themeName(localStorage.getItem('code-raptor-theme')));

              // ── Narrow screens ─────────────────────────────────────────────
              // A phone shows one side at a time (data-pane); a tablet lays the search side over the result (list-open).
              // On a wide screen neither has an effect.
              function showPane(name) {
                document.getElementById('layout').dataset.pane = name;
                document.querySelectorAll('#pane-tabs button').forEach(b => b.setAttribute('aria-pressed', b.dataset.pane === name));
              }
              function toggleList() { document.getElementById('layout').classList.toggle('list-open'); }
              function closeList() { document.getElementById('layout').classList.remove('list-open'); }
              function showResultSide() { showPane('result'); closeList(); }

              // ── Right pane views ───────────────────────────────────────────
              // One view is shown at a time. Each view remembers the address that
              // reproduces it, so a reload or a shared link reopens the same view.
              let currentView = 'empty', previousView = 'empty';
              const viewUrls = { empty: './' };

              function showView(name) {
                if (name !== currentView) { previousView = currentView; currentView = name; }
                document.querySelectorAll('#right .view').forEach(v =>
                  v.classList.toggle('active', v.id === 'view-' + name));
                history.replaceState(null, '', viewUrls[name] || './');
                if (name !== 'empty') showResultSide();
              }

              function setViewUrl(name, url) {
                viewUrls[name] = url;
                if (currentView === name) history.replaceState(null, '', url);
              }

              function goBack() {
                showView(previousView === currentView ? 'empty' : previousView);
              }

              // ── Documentation pages inside the right pane ───────────────────
              function openDoc(url, title) {
                if (url.startsWith('/')) url = url.slice(1);
                if (!url.startsWith('docs/')) return;
                document.getElementById('doc-frame').src = url;
                document.getElementById('doc-title').textContent = title || url;
                viewUrls.doc = '?doc=' + enc(url);
                showView('doc');
              }

              function openDocInNewTab() {
                const frame = document.getElementById('doc-frame');
                let url = frame.src;
                try { url = frame.contentWindow.location.href; } catch (_) {}
                window.open(url, '_blank');
              }

              document.addEventListener('click', e => {
                const a = e.target.closest('a.doc-link');
                if (!a || e.button !== 0 || e.ctrlKey || e.metaKey || e.shiftKey) return;
                e.preventDefault();
                openDoc(a.getAttribute('href'), a.dataset.docTitle || a.textContent);
              });

              // ── Symbol search ──────────────────────────────────────────────
              const PAGE_SIZE = 50;
              let allHits = [], symbolPage = 0, searchQuery = '', searchType = '';

              function goSearch() {
                const q    = document.getElementById('symbol-input').value.trim();
                const type = document.getElementById('symbol-type').value;
                if (!q) return;
                symbolSearch(q, type, 0);
              }

              async function symbolSearch(q, type, page) {
                searchQuery = q; searchType = type; allHits = [];
                document.getElementById('symbol-input').value = q;
                document.getElementById('symbol-type').value = type;
                setViewUrl('symbol', '?q=' + enc(q) + '&type=' + enc(type));
                showView('symbol');
                document.getElementById('symbol-summary').innerHTML = '<span class="loading">Searching…</span>';
                setInner('symbol-results', '');
                setInner('symbol-pagination', '');
                try {
                  const res = await fetch('api/symbol?q=' + enc(q) + '&type=' + enc(type));
                  if (!res.ok) {
                    // 503 carries why nothing was searched (GNU Global missing); show that, not a bare status.
                    let message = 'HTTP ' + res.status;
                    try { const body = await res.json(); if (body && body.error) message = body.error; } catch (_) {}
                    throw new Error(message);
                  }
                  allHits = await res.json();
                  renderSymbolPage(page);
                } catch(e) {
                  document.getElementById('symbol-summary').innerHTML =
                    '<span style="color:var(--red)">Error: ' + esc(e.message) + '</span>';
                }
              }

              function renderSymbolPage(page) {
                symbolPage = page;
                const total      = allHits.length;
                const totalPages = Math.ceil(total / PAGE_SIZE) || 1;
                // Clamp page
                if (page >= totalPages) page = symbolPage = totalPages - 1;

                const from     = page * PAGE_SIZE;
                const to       = Math.min(from + PAGE_SIZE, total);
                const pageHits = allHits.slice(from, to);

                // Update URL (no reload)
                const url = '?q=' + enc(searchQuery) + '&type=' + enc(searchType)
                          + (page > 0 ? '&page=' + page : '');
                setViewUrl('symbol', url);

                // Summary
                const typeLabel = searchType || 'references';
                document.getElementById('symbol-summary').innerHTML =
                  '<span class="result-count">' + total + '</span> result' + (total !== 1 ? 's' : '') +
                  ' for <span class="result-query">' + esc(searchQuery) + '</span>' +
                  ' &nbsp;<span class="result-type-badge">' + esc(typeLabel) + '</span>' +
                  (totalPages > 1
                    ? '<span class="result-range">page ' + (page+1) + ' / ' + totalPages +
                      ' &nbsp;(' + (from+1) + '–' + to + ')</span>'
                    : '');

                // ── Group by file ──────────────────────────────────────────
                const byFile = new Map();
                for (const h of pageHits) {
                  if (!byFile.has(h.file)) byFile.set(h.file, []);
                  byFile.get(h.file).push(h);
                }

                const WORKS   = '%%WORKS_DIR%%';
                const ideHost = editorHost();
                const ideBase = editorBase();

                function makeIdeUrl(h) {
                  const abs    = h.file.startsWith(WORKS) ? h.file : WORKS + h.file;
                  const fUri   = 'vscode-remote://' + ideHost + abs + ':' + h.line;
                  const pl     = JSON.stringify([['openFile', fUri], ['gotoLineMode', 'true']]);
                  return ideBase + '/?folder=' + enc(WORKS.slice(0,-1)) + '&payload=' + enc(pl);
                }

                function highlightTerm(escapedCode, term) {
                  if (!term || term.length < 2) return escapedCode;
                  // Escape regex special chars in the search term
                  const re = new RegExp(term.replace(/[.*+?^${}()|[\\]\\\\]/g, '\\\\$&'), 'gi');
                  return escapedCode.replace(re, '<mark class="hl">$&</mark>');
                }

                // Split path into project / rest for visual emphasis
                function splitPath(file) {
                  const rel = file.startsWith('%%WORKS_DIR%%') ? file.slice('%%WORKS_DIR%%'.length) : file;
                  const slash = rel.indexOf('/');
                  if (slash < 0) return { project: rel, rest: '' };
                  return { project: rel.slice(0, slash), rest: rel.slice(slash) };
                }

                let html = '';
                if (pageHits.length === 0) {
                  html = '<div class="no-results">No results found for <em>' + esc(searchQuery) + '</em>.</div>';
                } else {
                  for (const [file, lines] of byFile) {
                    const { project, rest } = splitPath(file);
                    html += '<div class="file-group">';
                    // File header
                    const firstUrl = makeIdeUrl(lines[0]);
                    html += '<div class="file-header">';
                    html += '<a class="file-path" href="' + firstUrl + '" target="code-server-ide">'
                          + '<span class="file-project">' + esc(project) + '</span>'
                          + '<span class="file-path-rest">' + esc(rest) + '</span>'
                          + '</a>';
                    html += '<span class="match-count">' + lines.length + ' match' + (lines.length > 1 ? 'es' : '') + '</span>';
                    html += '</div>';
                    // Code lines
                    html += '<div class="result-lines">';
                    for (const h of lines) {
                      const ideUrl = makeIdeUrl(h);
                      const code   = highlightTerm(esc(h.content.trim()), searchQuery);
                      html += '<div class="result-line">';
                      html += '<a class="line-num" href="' + ideUrl + '" target="code-server-ide">' + h.line + '</a>';
                      html += '<span class="line-code">' + code + '</span>';
                      html += '</div>';
                    }
                    html += '</div></div>';
                  }
                }
                document.getElementById('symbol-results').innerHTML = html;

                // ── Pagination ─────────────────────────────────────────────
                if (totalPages <= 1) {
                  document.getElementById('symbol-pagination').innerHTML = '';
                } else {
                  const slots = symbolPageSlots(page, totalPages);
                  let pg = '<div class="pagination">';
                  pg += '<button class="page-btn" onclick="renderSymbolPage(' + (page-1) + ')"'
                      + (page === 0 ? ' disabled' : '') + '>&#8249; Prev</button>';
                  for (const s of slots) {
                    if (s === '...') {
                      pg += '<span class="page-ellipsis">…</span>';
                    } else {
                      pg += '<button class="page-btn' + (s === page ? ' active' : '') + '" onclick="renderSymbolPage(' + s + ')">'
                          + (s + 1) + '</button>';
                    }
                  }
                  pg += '<button class="page-btn" onclick="renderSymbolPage(' + (page+1) + ')"'
                      + (page >= totalPages-1 ? ' disabled' : '') + '>Next &#8250;</button>';
                  pg += '</div>';
                  document.getElementById('symbol-pagination').innerHTML = pg;
                }

                document.getElementById('right').scrollTop = 0;
              }

              function symbolPageSlots(c, t) {
                if (t <= 9) return Array.from({length:t}, (_, i) => i);
                if (c <= 4) return [0,1,2,3,4,5,'...',t-1];
                if (c >= t-5) return [0,'...',t-6,t-5,t-4,t-3,t-2,t-1];
                return [0,'...',c-2,c-1,c,c+1,c+2,'...',t-1];
              }

              // ── Javadoc search ─────────────────────────────────────────────
              async function javadocSearch() {
                const q = document.getElementById('javadoc-input').value.trim();
                if (!q) return;
                showView('javadoc');
                setViewUrl('javadoc', '?jq=' + enc(q));
                document.getElementById('javadoc-count').textContent = '';
                setInner('javadoc-results', '<div class="status-row">Searching…</div>');
                try {
                  const hits = await (await fetch('api/javadoc?q=' + enc(q))).json();
                  document.getElementById('javadoc-count').textContent = hits.length;
                  if (hits.length === 0) { setInner('javadoc-results', '<div class="status-row">No results found.</div>'); return; }
                  setInner('javadoc-results', '<div class="result-list">' + hits.map(h =>
                    '<div class="result-row"><div class="hit-title">' +
                      (h.docsUrl ? '<a class="doc-link" href="' + esc(h.docsUrl) + '" data-doc-title="' + esc(h.title) + '">' + esc(h.title) + '</a>' : esc(h.title)) +
                    '</div>' +
                    '<div class="hit-url">' + esc(shortPath(h.url)) + '</div>' +
                    (h.snippet ? '<div class="hit-snippet">' + esc(h.snippet.slice(0,200)) + '</div>' : '') +
                    '</div>'
                  ).join('') + '</div>');
                } catch(e) {
                  setInner('javadoc-results', '<div class="status-row error">Error: ' + esc(e.message) + '</div>');
                }
              }

              // ── Project list ───────────────────────────────────────────────
              let currentPage = 0, pageSize = 20, currentFilter = '', filterTimer = null;

              async function loadProjects(page, q) {
                page = (page === undefined) ? currentPage : page;
                q    = (q    === undefined) ? currentFilter : q;
                try {
                  const url = 'api/projects?page=' + page + '&size=' + pageSize + (q ? '&q=' + enc(q) : '');
                  const data = await (await fetch(url)).json();
                  currentPage = data.page; currentFilter = q;
                  document.getElementById('projects-count').textContent = data.total;
                  document.getElementById('project-count-header').textContent = data.total + ' project(s) indexed';
                  if (data.total === 0) {
                    setInner('projects-list', '<div class="status-row">' + (q ? 'No projects match &ldquo;' + esc(q) + '&rdquo;.' : 'No projects found.') + '</div>');
                    hide('projects-pager'); return;
                  }
                  const rows = data.items.map(p => {
                    let tags = '';
                    if (p.language) tags += '<span class="tag tag-lang">' + esc(p.language) + '</span>';
                    tags += p.buildSystem ? '<span class="tag tag-build">' + esc(p.buildSystem) + '</span>'
                                          : '<span class="tag tag-unknown">no build</span>';
                    if (p.compiledDocs) {
                      const label = p.compiledDocs.includes('apidocs') ? 'Javadoc'
                                  : p.compiledDocs.includes('target/doc') ? 'rustdoc'
                                  : (p.compiledDocs === 'doc/html' || p.compiledDocs === 'docs/html' || p.compiledDocs === 'html') ? 'doxygen'
                                  : 'docs';
                      tags += '<a class="tag tag-docs doc-link" style="text-decoration:none" href="docs/' + enc(p.name) + '/index.html" data-doc-title="' + esc(p.name + ' \u203a ' + label) + '">' + label + '</a>';
                    }
                    const sub = (p.isMaven && p.groupId && p.artifactId)
                      ? '<span style="display:block;font-size: 12px;color:var(--text-secondary);font-family:monospace;font-weight:400;margin-top:1px;">' + esc(p.groupId) + ':' + esc(p.artifactId) + '</span>' : '';
                    const ideUrl = editorBase() + '/?folder=' + enc('%%WORKS_DIR%%' + p.name);
                    const hasBuild = !!p.buildSystem;
                    // Maven/Gradle/Cargo ship a doc generator; for C/C++ build systems the
                    // Docs task runs Doxygen, auto-generating a Doxyfile when one is absent.
                    const hasDocs  = ['Maven', 'Gradle', 'Cargo'].includes(p.buildSystem)
                                  || ['Autotools', 'CMake', 'Make'].includes(p.buildSystem);
                    let actions = '';
                    if (hasBuild)
                      actions += '<button class="build-btn" data-project="' + esc(p.name) + '" data-task="build" data-bs="' + esc(p.buildSystem) + '" onclick="doBuild(this)">Build</button>';
                    // Same targets as the header, but only this project's part of each index is rewritten.
                    actions += '<select class="row-target page-size" title="What to rebuild for this project">'
                             + '<option value="symbol">Symbol</option>'
                             + (hasDocs ? '<option value="javadoc">Javadoc</option>' : '')
                             + '<option value="projects">Projects</option>'
                             + '<option value="all">All</option></select>'
                             + '<button class="build-btn" data-project="' + esc(p.name) + '" data-task="rebuild" onclick="doRebuild(this)"'
                             + ' title="Rebuild this project\\'s part of the selected search">\\u21bb Rebuild</button>';
                    return '<div class="project-row"><div class="project-name"><a href="' + ideUrl + '" target="code-server-ide">' + esc(p.name) + '</a>' + sub + '</div><div class="project-labels">' + tags + '</div>' + (actions ? '<div class="project-actions">' + actions + '</div>' : '') + '</div>';
                  }).join('');
                  setInner('projects-list', '<div class="project-list">' + rows + '</div>');
                  renderPager(data);
                } catch(e) {
                  setInner('projects-list', '<div class="status-row error">Failed: ' + esc(e.message) + '</div>');
                  hide('projects-pager');
                }
              }

              function renderPager(data) {
                const { total, page, size, totalPages } = data;
                if (totalPages <= 1) { hide('projects-pager'); return; }
                show('projects-pager');
                const from = page * size + 1, to = Math.min((page+1)*size, total);
                document.getElementById('pager-info').textContent = from + '\\u2013' + to + ' of ' + total;
                const slots = buildPageSlots(page, totalPages);
                document.getElementById('pager-pages').innerHTML = slots.map(s =>
                  s === '...' ? '<span class="pager-ellipsis">\\u2026</span>'
                              : '<button class="pager-page' + (s===page?' active':'') + '" onclick="changePage(' + s + ')">' + (s+1) + '</button>'
                ).join('');
                document.getElementById('pager-prev').disabled = (page === 0);
                document.getElementById('pager-next').disabled = (page >= totalPages-1);
              }

              function buildPageSlots(c, t) {
                if (t <= 7) return Array.from({length:t},(_,i)=>i);
                if (c <= 3) return [0,1,2,3,4,'...',t-1];
                if (c >= t-4) return [0,'...',t-5,t-4,t-3,t-2,t-1];
                return [0,'...',c-1,c,c+1,'...',t-1];
              }

              function changePage(n) { loadProjects(n, currentFilter); }
              function setPageSize(n) { pageSize = n; loadProjects(0, currentFilter); }
              function filterProjects(q) { clearTimeout(filterTimer); filterTimer = setTimeout(() => loadProjects(0, q), 300); }

              // ── Rebuild ────────────────────────────────────────────────────
              // Symbol: gtags files. Javadoc: Docs, then the Javadoc index. Projects: the project
              // list index. All: the three. From the header for every project; from a project's row
              // for that project's part only. The log shows in the right pane.
              function doRebuild(btn) {
                const project = btn.dataset.project || '';
                const target = project ? btn.parentElement.querySelector('select.row-target').value
                                       : document.getElementById('rebuild-target').value;
                const title = project || 'all projects';
                btn.disabled = true;
                btn.textContent = '\u2026';
                btn.classList.remove('build-btn-ok', 'build-btn-err');
                lastBuildBtn = btn;
                document.getElementById('log-rerun-btn').style.display = 'none';
                fetch('api/rebuild?target=' + enc(target) + (project ? '&project=' + enc(project) : ''), {method: 'POST'})
                  .then(r => r.json())
                  .then(({buildId, error}) => {
                    if (error) throw new Error(error);
                    openLog(title, 'rebuild ' + target, buildId, null);
                    schedulePoll(btn, buildId);
                  })
                  .catch(e => {
                    btn.disabled = false;
                    btn.textContent = '\u21bb Rebuild';
                    openLog(title, 'rebuild ' + target, '?', {running: false, exitCode: -1,
                      output: 'Failed to start the rebuild: ' + e.message});
                  });
              }

              // ── Build panel ──────────────────────────────────────────────────
              let logBuildId  = null;
              let lastBuildBtn = null;

              function doBuild(btn) {
                const project = btn.dataset.project;
                const task    = btn.dataset.task;
                const bs      = btn.dataset.bs;

                // Always start a fresh build (whether first time or re-clicking ✓/✗)
                btn.dataset.done = '';
                btn.disabled = true;
                btn.textContent = '\\u2026';
                btn.classList.remove('build-btn-ok', 'build-btn-err');
                btn.classList.add('build-btn-running');
                lastBuildBtn = btn;
                document.getElementById('log-rerun-btn').style.display = 'none';

                fetch('api/build?project=' + enc(project) + '&task=' + enc(task) + '&buildSystem=' + enc(bs),
                      {method: 'POST'})
                  .then(r => r.json())
                  .then(({buildId, error}) => {
                    if (error) throw new Error(error);
                    btn.dataset.buildId = buildId;
                    openLog(project, task, buildId, null);
                    schedulePoll(btn, buildId);
                  })
                  .catch(e => {
                    btn.disabled = false;
                    btn.textContent = btn.dataset.origLabel || task;
                    btn.classList.remove('build-btn-running');
                    openLog(project, task, '?', {running: false, exitCode: -1,
                      output: 'Failed to start build: ' + e.message});
                  });
              }

              function schedulePoll(btn, buildId) {
                setTimeout(() => {
                  fetch('api/build/' + buildId)
                    .then(r => r.json())
                    .then(s => {
                      if (logBuildId === buildId) {
                        const out = document.getElementById('build-log-output');
                        out.textContent = s.output || '(no output yet)';
                        out.scrollTop = out.scrollHeight;
                      }
                      if (s.running) {
                        schedulePoll(btn, buildId);
                      } else {
                        finishBuild(btn, s);
                      }
                    })
                    .catch(() => schedulePoll(btn, buildId));
                }, 1500);
              }

              function finishBuild(btn, s) {
                btn.disabled = false;
                btn.classList.remove('build-btn-running');
                // Derive label from data-task so re-runs never accumulate ✓/✗ prefixes
                const label = btn.dataset.task === 'rebuild' ? '\u21bb Rebuild'
                            : btn.dataset.task.charAt(0).toUpperCase() + btn.dataset.task.slice(1);
                if (s.exitCode === 0) {
                  btn.textContent = '\\u2713 ' + label;
                  btn.classList.add('build-btn-ok');
                } else {
                  btn.textContent = '\\u2717 ' + label;
                  btn.classList.add('build-btn-err');
                }
                btn.dataset.done = '1';
                if (logBuildId === s.id) {
                  document.getElementById('log-status').textContent =
                    s.stopped ? '\\u25a0 stopped'
                    : s.exitCode === 0 ? '\\u2713 done (exit 0)' : '\\u2717 failed (exit ' + s.exitCode + ')';
                  showStop(false);
                  const out = document.getElementById('build-log-output');
                  out.textContent = s.output || '(no output)';
                  out.scrollTop = out.scrollHeight;
                  document.getElementById('log-rerun-btn').style.display = '';
                }
                // Refresh the project list so a new Javadoc tag appears without a page reload.
                if (btn.dataset.task === 'rebuild') loadProjects(currentPage, currentFilter);
              }

              function openLog(project, task, buildId, status) {
                logBuildId = buildId;
                document.getElementById('log-title').textContent = project + ' \\u203a ' + task;
                const statusEl = document.getElementById('log-status');
                const rerunBtn = document.getElementById('log-rerun-btn');
                if (status) {
                  statusEl.textContent = status.running ? 'running\\u2026'
                    : status.exitCode === 0 ? '\\u2713 done (exit 0)'
                    : '\\u2717 failed (exit ' + status.exitCode + ')';
                  document.getElementById('build-log-output').textContent =
                    status.output || '(no output)';
                  rerunBtn.style.display = status.running ? 'none' : '';
                  showStop(status.running);
                } else {
                  statusEl.textContent = 'starting\\u2026';
                  document.getElementById('build-log-output').textContent = '';
                  rerunBtn.style.display = 'none';
                  showStop(true);
                }
                showView('build');
              }

              function showStop(visible) {
                const stopBtn = document.getElementById('log-stop-btn');
                stopBtn.style.display = visible ? '' : 'none';
                stopBtn.disabled = false;
                stopBtn.innerHTML = '&#9632; Stop';
              }

              // Ends the command the shown job is running; a rebuild then skips its remaining steps.
              function stopBuild(stopBtn) {
                if (!logBuildId || logBuildId === '?') return;
                stopBtn.disabled = true;
                stopBtn.textContent = 'Stopping\\u2026';
                fetch('api/build/' + logBuildId + '/stop', {method: 'POST'})
                  .catch(() => { stopBtn.disabled = false; stopBtn.innerHTML = '&#9632; Stop'; });
              }

              function closeLog() {
                goBack();
              }

              function rerunBuild() {
                if (!lastBuildBtn) return;
                lastBuildBtn.dataset.done = '';
                lastBuildBtn.textContent = lastBuildBtn.dataset.origLabel || lastBuildBtn.dataset.task;
                lastBuildBtn.classList.remove('build-btn-ok', 'build-btn-err');
                document.getElementById('log-rerun-btn').style.display = 'none';
                if (lastBuildBtn.dataset.task === 'rebuild') doRebuild(lastBuildBtn);
                else doBuild(lastBuildBtn);
              }

              // ── Left pane tabs ─────────────────────────────────────────────
              function showLeftPanel(name) {
                document.querySelectorAll('.left-tab').forEach(t => t.classList.toggle('active', t.dataset.panel === name));
                document.querySelectorAll('.left-panel').forEach(p => p.classList.toggle('active', p.id === 'panel-' + name));
                localStorage.setItem('code-raptor-left-tab', name);
                if (name === 'chat') loadChatModels();
              }

              // ── AI Chat ────────────────────────────────────────────────────
              // The conversation lives only here: each question sends the earlier questions and answers.
              const chatHistory = [];
              let chatAbort = null, chatModelsLoaded = false;
              const SEARCH_TAG = /<(symbol_search|javadoc_search)\\b[^>]*>[\\s\\S]*?<\\/\\1\\s*>/g;

              async function loadChatModels() {
                if (chatModelsLoaded) return;
                const sel = document.getElementById('chat-model');
                try {
                  const res = await fetch('api/chat/models');
                  const body = await res.json();
                  if (!res.ok) throw new Error(body.error || ('HTTP ' + res.status));
                  sel.innerHTML = body.models.map(m => '<option value="' + esc(m) + '">' + esc(m) + '</option>').join('');
                  chatModelsLoaded = true;
                } catch (e) {
                  sel.innerHTML = '<option value="">' + esc('No models: ' + e.message) + '</option>';
                }
              }

              // The small part of Markdown LLM answers use: fenced code, inline code, bold, headings, list items.
              function chatMarkdown(text) {
                const parts = text.split(/```[^\\n]*\\n?/);
                return parts.map((part, i) => {
                  if (i % 2 === 1) return '<pre class="chat-code">' + esc(part.replace(/\\n$/, '')) + '</pre>';
                  return esc(part)
                    .replace(/`([^`\\n]+)`/g, '<code>$1</code>')
                    .replace(/\\*\\*([^*\\n]+)\\*\\*/g, '<strong>$1</strong>')
                    .replace(/^#{1,6} +(.+)$/gm, '<strong>$1</strong>')
                    .replace(/^\\s*[-*] +/gm, '• ');
                }).join('');
              }

              function chatKey(e) {
                if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) { e.preventDefault(); sendChat(); }
              }

              function chatAppend(cls, text) {
                const box = document.getElementById('chat-messages');
                const div = document.createElement('div');
                div.className = 'chat-msg ' + cls;
                div.textContent = text;
                box.appendChild(div);
                box.scrollTop = box.scrollHeight;
                return div;
              }

              function chatSearchLine(ev) {
                const box = document.getElementById('chat-messages');
                const div = document.createElement('div');
                div.className = 'chat-search';
                const what = ev.tool === 'symbol_search' ? ev.searchType + ' "' + ev.query + '"' : 'javadoc "' + ev.query + '"';
                div.textContent = '→ ' + what + ' — ' + ev.hits + ' hit(s)';
                div.title = (ev.lines || []).join('\\n') || 'no hits';
                div.onclick = () => {
                  if (ev.tool === 'symbol_search') symbolSearch(ev.query, ev.searchType, 0);
                  else { document.getElementById('javadoc-input').value = ev.query; javadocSearch(); }
                };
                box.appendChild(div);
                box.scrollTop = box.scrollHeight;
              }

              async function sendChat() {
                const input = document.getElementById('chat-input');
                const question = input.value.trim();
                const model = document.getElementById('chat-model').value;
                if (!question || chatAbort) return;
                if (!model) { chatAppend('chat-error', 'No model is available from the GPU broker.'); return; }
                input.value = '';
                const guide = document.querySelector('#chat-messages .chat-guide');
                if (guide) guide.remove();
                chatAppend('chat-user', question);
                let raw = '';
                let live = chatAppend('chat-assistant streaming', '…');
                document.getElementById('chat-send').style.display = 'none';
                document.getElementById('chat-stop').style.display = '';
                chatAbort = new AbortController();
                let answer = null;
                try {
                  const res = await fetch('api/chat', {
                    method: 'POST', headers: {'Content-Type': 'application/json'}, signal: chatAbort.signal,
                    body: JSON.stringify({model, history: chatHistory, question})
                  });
                  if (!res.ok) throw new Error('HTTP ' + res.status);
                  const reader = res.body.getReader();
                  const decoder = new TextDecoder();
                  let buf = '';
                  for (;;) {
                    const {value, done} = await reader.read();
                    if (done) break;
                    buf += decoder.decode(value, {stream: true});
                    let cut;
                    while ((cut = buf.indexOf('\\n\\n')) >= 0) {
                      const chunk = buf.slice(0, cut); buf = buf.slice(cut + 2);
                      const data = chunk.split('\\n').filter(l => l.startsWith('data:')).map(l => l.slice(5).trimStart()).join('\\n');
                      if (!data) continue;
                      const ev = JSON.parse(data);
                      if (ev.type === 'text') {
                        raw += ev.text;
                        live.textContent = raw.replace(SEARCH_TAG, '').trim() || '…';
                      } else if (ev.type === 'search') {
                        chatSearchLine(ev);
                      } else if (ev.type === 'step') {
                        // A reply that was not the answer: a request for searches, or an answer
                        // made without searching that the server sent back. Only the search lines stay.
                        live.remove();
                        raw = '';
                        live = chatAppend('chat-assistant streaming', '…');
                      } else if (ev.type === 'answer') {
                        answer = ev.text;
                        if (answer) live.innerHTML = chatMarkdown(answer.trim());
                        else live.textContent = '(no answer)';
                      } else if (ev.type === 'error') {
                        live.remove();
                        chatAppend('chat-error', 'Error: ' + ev.message);
                      }
                      document.getElementById('chat-messages').scrollTop = 1e9;
                    }
                  }
                } catch (e) {
                  if (e.name === 'AbortError') live.textContent = (raw.replace(SEARCH_TAG, '').trim() || '') + '\\n(stopped)';
                  else { live.remove(); chatAppend('chat-error', 'Error: ' + e.message); }
                } finally {
                  live.classList.remove('streaming');
                  chatAbort = null;
                  document.getElementById('chat-send').style.display = '';
                  document.getElementById('chat-stop').style.display = 'none';
                }
                if (answer !== null) {
                  chatHistory.push({role: 'user', content: question}, {role: 'assistant', content: answer});
                }
              }

              function stopChat() { if (chatAbort) chatAbort.abort(); }

              function clearChat() {
                stopChat();
                chatHistory.length = 0;
                document.getElementById('chat-messages').innerHTML = '';
              }

              // ── Pane divider ───────────────────────────────────────────────
              // Drag the divider to move the boundary between the two panes; the width is kept across visits.
              (function paneSplitter() {
                const left = document.getElementById('left');
                const splitter = document.getElementById('pane-splitter');
                const savedWidth = localStorage.getItem('code-raptor-left-width');
                if (savedWidth) left.style.width = savedWidth + 'px';
                splitter.addEventListener('pointerdown', e => {
                  if (e.button !== 0) return;
                  e.preventDefault();
                  try { splitter.setPointerCapture(e.pointerId); } catch (_) {}
                  document.body.classList.add('pane-dragging');
                  const startX = e.clientX;
                  const startW = left.getBoundingClientRect().width;
                  function onMove(ev) {
                    const w = Math.max(280, Math.min(startW + (ev.clientX - startX), window.innerWidth - 300));
                    left.style.width = w + 'px';
                  }
                  function onUp() {
                    document.body.classList.remove('pane-dragging');
                    splitter.removeEventListener('pointermove', onMove);
                    splitter.removeEventListener('pointerup', onUp);
                    splitter.removeEventListener('pointercancel', onUp);
                    localStorage.setItem('code-raptor-left-width', Math.round(left.getBoundingClientRect().width));
                  }
                  splitter.addEventListener('pointermove', onMove);
                  splitter.addEventListener('pointerup', onUp);
                  splitter.addEventListener('pointercancel', onUp);
                });
              })();

              // ── Restore the view named in the address ──────────────────────
              (function restoreFromUrl() {
                const params = new URLSearchParams(location.search);
                if (params.get('q')) {
                  symbolSearch(params.get('q'), params.get('type') || 'references', parseInt(params.get('page') || '0'));
                } else if (params.get('jq')) {
                  document.getElementById('javadoc-input').value = params.get('jq');
                  javadocSearch();
                } else if (params.get('doc')) {
                  openDoc(params.get('doc'), params.get('doc'));
                } else if (params.get('edit')) {
                  // ?edit=<absolute path>: hand the file to code-server, in the same URL form as the search results.
                  const works = '%%WORKS_DIR%%';
                  const fUri = 'vscode-remote://' + editorHost() + params.get('edit');
                  const pl = JSON.stringify([['openFile', fUri]]);
                  location.replace(editorBase() + '/?folder=' + enc(works.slice(0,-1)) + '&payload=' + enc(pl));
                }
              })();

              loadProjects(0, '');
              if (localStorage.getItem('code-raptor-left-tab') === 'chat') showLeftPanel('chat');
            </script>
            </body>
            </html>
            """);

    @Inject
    CodeRaptorConfig config;

    /**
     * The configured works directory as a JS string prefix, with a trailing slash so it can be
     * prepended to a project-relative path. Injected into the page so the UI never hardcodes a
     * user-specific absolute path (the {@code %%WORKS_DIR%%} token in the HTML is replaced here).
     */
    private String worksDirPrefix() {
        return config.getWorksDir().toString() + "/";
    }

    /** Makes a configured value safe inside a single-quoted JavaScript string in the page. */
    static String jsStringContent(String value) {
        return value.replace("\\", "\\\\").replace("'", "\\'").replace("<", "\\u003c").replace("\n", "").replace("\r", "");
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public String portal() {
        return PORTAL_HTML
            .replace("%%WORKS_DIR%%", worksDirPrefix())
            .replace("%%EDITOR_URL%%", jsStringContent(config.getEditorUrl()));
    }

    /**
     * Symbol results now appear in the portal's right pane; old {@code /search?q=...} links
     * keep working by being sent to {@code /?q=...}. The target always starts with "/?", so a
     * query string cannot turn it into another origin.
     */
    @GET
    @Path("search")
    public Response search(@Context UriInfo uriInfo) {
        String query = uriInfo.getRequestUri().getRawQuery();
        return Response.seeOther(URI.create(query == null ? "/" : "/?" + query)).build();
    }
}
