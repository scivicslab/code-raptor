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
                --bg-primary:    #1e1e2e;
                --bg-secondary:  #313244;
                --bg-tertiary:   #45475a;
                --text-primary:  #cdd6f4;
                --text-secondary:#a6adc8;
                --accent:        #a6e3a1;
                --accent2:       #89b4fa;
                --accent3:       #cba6f7;
                --border:        #585b70;
                --red:           #f38ba8;
                --yellow:        #f9e2af;
              }
              * { box-sizing: border-box; margin: 0; padding: 0; }
              html, body { height: 100%; }
              body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
                     background: var(--bg-primary); color: var(--text-primary);
                     display: flex; flex-direction: column; overflow: hidden; }

              /* ── Header ── */
              header {
                background: var(--bg-secondary);
                border-bottom: 1px solid var(--border);
                padding: 0.55rem 1.2rem; flex-shrink: 0;
                display: flex; align-items: center; gap: 1.5rem; flex-wrap: wrap;
              }
              .header-brand { display: flex; align-items: baseline; gap: 0.75rem; }
              .header-brand h1 { font-size: 1.1rem; font-weight: 700; }
              .header-brand h1 a { color: inherit; text-decoration: none; }
              .header-brand h1 a:hover { color: var(--accent2); }
              .header-brand p  { font-size: 0.78rem; color: var(--text-secondary); }

              .search-forms { display: flex; gap: 1rem; flex-wrap: wrap; margin-left: auto; align-items: center; }
              .search-group { display: flex; gap: 0.4rem; align-items: center; }
              .search-group label {
                font-size: 0.75rem; color: var(--text-secondary);
                white-space: nowrap; font-weight: 600;
                text-transform: uppercase; letter-spacing: 0.05em;
              }
              .search-group input[type=text] {
                padding: 0.32rem 0.7rem; border-radius: 4px;
                border: 1px solid var(--border);
                background: var(--bg-primary); color: var(--text-primary);
                font-size: 0.875rem; flex: 1; min-width: 0; outline: none;
              }
              .search-group input[type=text]:focus { border-color: var(--accent2); }
              .search-group input[type=text]::placeholder { color: var(--text-secondary); }
              .search-group select {
                padding: 0.32rem 0.5rem; border-radius: 4px;
                border: 1px solid var(--border);
                background: var(--bg-tertiary); color: var(--text-primary);
                font-size: 0.8rem; cursor: pointer; outline: none;
              }
              .btn {
                padding: 0.32rem 0.8rem; border-radius: 4px;
                border: 1px solid var(--border);
                background: var(--bg-tertiary); color: var(--text-primary);
                font-size: 0.8rem; font-weight: 600; cursor: pointer;
                white-space: nowrap;
              }
              .btn:hover { border-color: var(--accent); color: var(--accent); }
              .btn:disabled { opacity: 0.5; cursor: not-allowed; }
              .btn-primary { background: var(--accent); color: #1e1e2e; border-color: var(--accent); }
              .btn-primary:hover { background: #94d5a0; border-color: #94d5a0; color: #1e1e2e; }

              .separator { width: 1px; height: 24px; background: var(--border); margin: 0 0.2rem; align-self: center; flex-shrink: 0; }

              /* ── Two panes: search forms and projects on the left, what was asked for on the right ── */
              #layout { flex: 1; display: flex; min-height: 0; }
              #left  { width: 460px; flex-shrink: 0; display: flex; flex-direction: column; min-height: 0; }
              .left-tabs { display: flex; gap: 0.2rem; padding: 0.5rem 1rem 0; border-bottom: 1px solid var(--border); flex-shrink: 0; }
              .left-tab { background: none; border: 1px solid transparent; border-bottom: none; color: var(--text-secondary);
                          padding: 0.35rem 0.9rem; font-size: 0.8rem; font-weight: 600; cursor: pointer; border-radius: 4px 4px 0 0;
                          text-transform: uppercase; letter-spacing: 0.05em; }
              .left-tab:hover { color: var(--text-primary); }
              .left-tab.active { color: var(--accent); border-color: var(--border); background: var(--bg-primary); margin-bottom: -1px; }
              .left-panel { display: none; flex: 1; min-height: 0; overflow-y: auto; padding: 1rem; }
              .left-panel.active { display: block; }
              #panel-chat.active { display: flex; flex-direction: column; overflow: hidden; }
              #right { flex: 1; min-width: 0; overflow-y: auto; }
              /* Draggable divider between the two panes. */
              #pane-splitter { flex: 0 0 6px; cursor: col-resize; background: var(--border);
                               border-left: 1px solid var(--border); border-right: 1px solid var(--border); }
              #pane-splitter:hover { background: var(--accent); }
              /* While dragging, freeze the iframe so it does not swallow the mouse. */
              body.pane-dragging { cursor: col-resize; user-select: none; }
              body.pane-dragging #doc-frame { pointer-events: none; }
              .view { display: none; padding: 1rem 1.5rem; }
              .view.active { display: block; }
              #view-doc.active, #view-build.active { display: flex; flex-direction: column; height: 100%; padding: 0; }

              .section-label {
                font-size: 0.75rem; font-weight: 600; color: var(--text-secondary);
                text-transform: uppercase; letter-spacing: 0.06em;
                margin-bottom: 0.6rem;
                border-bottom: 1px solid var(--border); padding-bottom: 0.35rem;
                display: flex; align-items: center; gap: 0.5rem;
              }
              .count-badge {
                font-size: 0.72rem; font-weight: 600;
                background: var(--bg-tertiary); color: var(--accent);
                border: 1px solid var(--border); border-radius: 3px;
                padding: 0.05rem 0.4rem; font-family: monospace;
              }
              .status-row {
                padding: 10px 14px; font-size: 0.83rem; color: var(--text-secondary);
                background: var(--bg-secondary); border: 1px solid var(--border); border-radius: 8px;
                margin-bottom: 1.5rem;
              }
              .status-row.error { color: var(--red); }

              /* ── Build action buttons ── */
              .build-btn {
                font-size: 0.72rem; padding: 0.1rem 0.5rem;
                border-radius: 3px; border: 1px solid var(--border);
                background: var(--bg-tertiary); color: var(--text-secondary);
                cursor: pointer; font-family: 'SFMono-Regular', Consolas, monospace;
                min-width: 3rem; text-align: center; flex-shrink: 0;
              }
              .build-btn:hover:not(:disabled) { border-color: var(--accent); color: var(--accent); }
              .build-btn:disabled { opacity: 0.5; cursor: not-allowed; }
              .build-btn-running { border-color: var(--yellow) !important; color: var(--yellow) !important;
                                   animation: blink 1s step-start infinite; }
              .build-btn-ok  { border-color: var(--accent) !important; color: var(--accent) !important; }
              .build-btn-err { border-color: var(--red)    !important; color: var(--red)    !important; }
              @keyframes blink { 50% { opacity: 0.45; } }
            """;

    // ── Portal page (/) ──────────────────────────────────────────────────────
    private static final String PORTAL_HTML = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <title>code-raptor</title>
              <link rel="icon" href="data:image/svg+xml,<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'><text y='.9em' font-size='90'>🦅</text></svg>">
              <style>
            """ + COMMON_CSS + """
                /* ── Project list ── */
                .project-list { background: var(--bg-secondary); border: 1px solid var(--border); border-radius: 8px 8px 0 0; overflow: hidden; }
                .project-row { display: flex; flex-wrap: wrap; align-items: center; gap: 6px 10px; padding: 8px 12px; border-bottom: 1px solid var(--border); }
                .project-row:last-child { border-bottom: none; }
                .project-name { font-size: 0.92rem; font-weight: 700; flex-basis: 100%; }
                .project-name a { color: var(--text-primary); text-decoration: none; }
                .project-name a:hover { color: var(--accent2); text-decoration: underline; }
                .project-labels { flex: 1; display: flex; flex-wrap: wrap; gap: 0.4rem; align-items: center; }
                .tag { font-size: 0.72rem; padding: 0.1rem 0.45rem; border-radius: 3px; border: 1px solid var(--border); font-family: 'SFMono-Regular', Consolas, monospace; }
                .tag-lang    { background: var(--bg-tertiary); color: var(--accent3); }
                .tag-build   { background: var(--bg-tertiary); color: var(--accent2); }
                .tag-docs    { background: var(--bg-tertiary); color: var(--accent); }
                .tag-unknown { background: var(--bg-tertiary); color: var(--text-secondary); }

                /* ── Search result cards (Javadoc) ── */
                .result-list { background: var(--bg-secondary); border: 1px solid var(--border); border-radius: 8px; overflow: hidden; margin-bottom: 1.5rem; }
                .result-row { padding: 8px 14px; border-bottom: 1px solid var(--border); font-size: 0.85rem; }
                .result-row:last-child { border-bottom: none; }
                .hit-title { font-weight: 700; color: var(--text-primary); }
                .hit-title a { color: var(--text-primary); text-decoration: none; }
                .hit-title a:hover { color: var(--accent2); text-decoration: underline; }
                .hit-url { font-family: 'SFMono-Regular', Consolas, monospace; color: var(--accent2); font-size: 0.78rem; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
                .hit-snippet { color: var(--text-secondary); font-size: 0.8rem; margin-top: 2px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

                /* ── Pager ── */
                .pager { display: flex; align-items: center; gap: 0.5rem; padding: 8px 14px; background: var(--bg-secondary); border: 1px solid var(--border); border-top: none; border-radius: 0 0 8px 8px; font-size: 0.8rem; color: var(--text-secondary); margin-bottom: 1.5rem; }
                .pager-info { flex: 1; }
                .pager .btn { padding: 0.2rem 0.6rem; font-size: 0.78rem; }
                .pager .btn:disabled { opacity: 0.35; cursor: not-allowed; }
                .pager-pages { display: flex; gap: 0.25rem; flex-wrap: wrap; }
                .pager-page { padding: 0.2rem 0.55rem; border-radius: 3px; font-size: 0.78rem; border: 1px solid var(--border); background: var(--bg-tertiary); color: var(--text-primary); cursor: pointer; }
                .pager-page.active { background: var(--accent); color: #1e1e2e; border-color: var(--accent); font-weight: 700; }
                .pager-page:hover:not(.active) { border-color: var(--accent); color: var(--accent); }
                .pager-ellipsis { padding: 0.2rem 0.3rem; font-size: 0.78rem; color: var(--text-secondary); }

                .filter-input { padding: 0.18rem 0.55rem; border-radius: 4px; border: 1px solid var(--border); background: var(--bg-primary); color: var(--text-primary); font-size: 0.78rem; width: 120px; outline: none; font-weight: 400; text-transform: none; letter-spacing: 0; }
                .filter-input:focus { border-color: var(--accent2); }
                .filter-input::placeholder { color: var(--text-secondary); }
                select.page-size { padding: 0.18rem 0.4rem; border-radius: 3px; border: 1px solid var(--border); background: var(--bg-tertiary); color: var(--text-primary); font-size: 0.78rem; cursor: pointer; outline: none; }

                /* ── Build actions column ── */
                .project-actions { display: flex; gap: 0.3rem; align-items: center; flex-shrink: 0; }

                /* ── Result summary bar ── */
                .result-summary {
                  display: flex; align-items: baseline; gap: 0.75rem; flex-wrap: wrap;
                  padding: 0.6rem 0; margin-bottom: 1.5rem;
                  border-bottom: 1px solid var(--border);
                }
                .result-count { font-weight: 700; font-size: 1.05rem; }
                .result-query { color: var(--accent); font-family: 'SFMono-Regular', Consolas, monospace; font-size: 1rem; }
                .result-type-badge {
                  font-size: 0.72rem; padding: 0.12rem 0.5rem; border-radius: 3px;
                  background: var(--bg-tertiary); color: var(--accent2);
                  border: 1px solid var(--border); font-family: monospace;
                }
                .result-range { color: var(--text-secondary); font-size: 0.82rem; margin-left: auto; }

                /* ── File group (OpenGrok style) ── */
                .file-group { margin-bottom: 1.5rem; border-radius: 4px; overflow: hidden; }

                .file-header {
                  display: flex; align-items: center; gap: 1rem;
                  padding: 0.45rem 1rem;
                  background: var(--bg-secondary);
                  border-left: 3px solid var(--accent2);
                  border-bottom: 1px solid var(--border);
                  border-radius: 4px 4px 0 0;
                }
                .file-path {
                  font-family: 'SFMono-Regular', Consolas, monospace;
                  color: var(--accent2); font-size: 0.875rem; font-weight: 600;
                  flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
                  text-decoration: none;
                }
                a.file-path:hover { text-decoration: underline; }
                .file-project {
                  color: var(--accent3); font-weight: 700;
                }
                .file-path-rest { color: var(--text-secondary); font-weight: 400; }
                .match-count {
                  color: var(--text-secondary); font-size: 0.72rem;
                  background: var(--bg-tertiary); border: 1px solid var(--border);
                  border-radius: 3px; padding: 0.05rem 0.4rem;
                  white-space: nowrap; font-family: monospace;
                }

                /* ── Code lines table ── */
                .result-lines {
                  border: 1px solid var(--border); border-top: none;
                  border-radius: 0 0 4px 4px;
                  background: var(--bg-primary);
                  overflow: hidden;
                }
                .result-line {
                  display: flex; align-items: stretch;
                  border-bottom: 1px solid rgba(88,91,112,0.25);
                }
                .result-line:last-child { border-bottom: none; }
                .result-line:hover { background: var(--bg-secondary); }

                .line-num {
                  min-width: 4.5rem; text-align: right;
                  padding: 0.25rem 0.75rem;
                  color: var(--text-secondary);
                  font-family: 'SFMono-Regular', Consolas, monospace; font-size: 0.8rem;
                  text-decoration: none; user-select: none;
                  border-right: 1px solid rgba(88,91,112,0.4);
                  background: rgba(49,50,68,0.5); flex-shrink: 0;
                  display: flex; align-items: center; justify-content: flex-end;
                }
                .line-num:hover { color: var(--accent2); text-decoration: underline; }

                .line-code {
                  padding: 0.25rem 1rem;
                  font-family: 'SFMono-Regular', Consolas, monospace; font-size: 0.82rem;
                  white-space: pre; overflow: hidden; text-overflow: ellipsis;
                  color: var(--text-primary); flex: 1; align-self: center;
                }

                mark.hl {
                  background: rgba(249,226,175,0.22); color: var(--yellow);
                  border-radius: 2px; padding: 0.05em 0.1em;
                  font-style: normal;
                }

                /* ── Pagination ── */
                .pagination {
                  display: flex; align-items: center; gap: 0.4rem;
                  justify-content: center; margin: 2.5rem 0 1.5rem; flex-wrap: wrap;
                }
                .page-btn {
                  padding: 0.3rem 0.75rem; border-radius: 4px;
                  border: 1px solid var(--border);
                  background: var(--bg-secondary); color: var(--text-primary);
                  font-size: 0.82rem; cursor: pointer; text-decoration: none;
                  display: inline-block;
                }
                .page-btn:hover:not([disabled]):not(.active) { border-color: var(--accent2); color: var(--accent2); }
                .page-btn.active { background: var(--accent2); color: var(--bg-primary); border-color: var(--accent2); font-weight: 700; cursor: default; }
                .page-btn[disabled] { opacity: 0.35; cursor: not-allowed; pointer-events: none; }
                .page-ellipsis { padding: 0.3rem 0.3rem; color: var(--text-secondary); font-size: 0.85rem; align-self: center; }

                .no-results { color: var(--text-secondary); padding: 2rem 0; text-align: center; font-size: 0.9rem; }
                .loading { color: var(--text-secondary); padding: 2rem 0; text-align: center; }

                /* ── Left pane ── */
                .left-section { margin-bottom: 1.2rem; }
                .left-section .search-group { margin-bottom: 0.4rem; }
                .left-section .search-group label { width: 4.2rem; }

                /* ── Right pane ── */
                .empty-guide { color: var(--text-secondary); font-size: 0.9rem; padding: 3rem 1rem; text-align: center; line-height: 1.8; }
                .doc-toolbar {
                  display: flex; align-items: center; gap: 0.8rem;
                  padding: 0.35rem 1rem; flex-shrink: 0;
                  background: var(--bg-secondary); border-bottom: 1px solid var(--border);
                }
                .doc-title { flex: 1; font-family: monospace; font-size: 0.85rem; font-weight: 700;
                             overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
                #doc-frame { flex: 1; width: 100%; border: 0; background: #fff; }

                /* ── AI Chat ── */
                .chat-head { display: flex; gap: 0.5rem; align-items: center; margin-bottom: 0.6rem; flex-shrink: 0; }
                .chat-head select { flex: 1; min-width: 0; }
                #chat-messages { flex: 1; min-height: 0; overflow-y: auto; display: flex; flex-direction: column; gap: 0.6rem; padding-bottom: 0.5rem; }
                .chat-guide { color: var(--text-secondary); font-size: 0.82rem; line-height: 1.6; }
                .chat-msg { padding: 0.5rem 0.7rem; border-radius: 6px; font-size: 0.85rem; line-height: 1.55;
                            white-space: pre-wrap; word-break: break-word; }
                .chat-user { background: var(--bg-tertiary); align-self: flex-end; max-width: 90%; }
                .chat-assistant { background: var(--bg-secondary); border: 1px solid var(--border); }
                .chat-assistant.streaming { border-color: var(--accent2); }
                .chat-error { color: var(--red); border: 1px solid var(--red); }
                .chat-msg code { font-family: 'SFMono-Regular', Consolas, monospace; font-size: 0.8rem;
                                 background: var(--bg-primary); padding: 0.05rem 0.3rem; border-radius: 3px; }
                .chat-code { font-family: 'SFMono-Regular', Consolas, monospace; font-size: 0.78rem; background: var(--bg-primary);
                             padding: 0.5rem 0.6rem; border-radius: 4px; overflow-x: auto; white-space: pre; margin: 0.3rem 0; }
                .chat-search { font-family: 'SFMono-Regular', Consolas, monospace; font-size: 0.75rem; color: var(--accent2);
                               cursor: pointer; padding: 0.15rem 0.4rem; border-left: 2px solid var(--accent2); }
                .chat-search:hover { background: var(--bg-secondary); }
                .chat-input { flex-shrink: 0; display: flex; flex-direction: column; gap: 0.4rem; padding-top: 0.5rem;
                              border-top: 1px solid var(--border); }
                .chat-input textarea { width: 100%; resize: vertical; padding: 0.4rem 0.6rem; border-radius: 4px;
                                       border: 1px solid var(--border); background: var(--bg-primary); color: var(--text-primary);
                                       font-family: inherit; font-size: 0.85rem; outline: none; }
                .chat-input textarea:focus { border-color: var(--accent2); }
                .chat-buttons { display: flex; gap: 0.4rem; justify-content: flex-end; }
                .log-header {
                  display: flex; align-items: center; gap: 1rem;
                  padding: 0.35rem 1rem;
                  background: var(--bg-secondary); border-bottom: 1px solid var(--border);
                  flex-shrink: 0;
                }
                .log-title  { font-family: monospace; font-size: 0.85rem; font-weight: 700; flex: 1; }
                .log-status { font-size: 0.78rem; color: var(--text-secondary); font-family: monospace; }
                .log-rerun  {
                  background: none; border: 1px solid var(--border); color: var(--text-secondary);
                  border-radius: 3px; cursor: pointer; padding: 0.1rem 0.55rem; font-size: 0.78rem;
                }
                .log-rerun:hover  { border-color: var(--accent2); color: var(--accent2); }
                .log-close  {
                  background: none; border: 1px solid var(--border); color: var(--text-secondary);
                  border-radius: 3px; cursor: pointer; padding: 0.1rem 0.55rem; font-size: 0.78rem;
                }
                .log-close:hover  { border-color: var(--red); color: var(--red); }
                #build-log-output {
                  flex: 1; overflow-y: auto; padding: 0.6rem 1rem;
                  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', monospace;
                  font-size: 0.78rem; line-height: 1.45; color: #c8d3f5;
                  white-space: pre-wrap; word-break: break-word;
                  background: #08080f;
                }
              </style>
            </head>
            <body>

            <header>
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
              </div>
            </header>

            <div id="layout">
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

              <div id="pane-splitter" title="Drag to resize"></div>

              <div id="right">
                <div class="view active" id="view-empty">
                  <div class="empty-guide">
                    Search a symbol or Javadoc on the left.<br>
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
                      ? '<span style="display:block;font-size:0.72rem;color:var(--text-secondary);font-family:monospace;font-weight:400;margin-top:1px;">' + esc(p.groupId) + ':' + esc(p.artifactId) + '</span>' : '';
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
                splitter.addEventListener('mousedown', e => {
                  e.preventDefault();
                  document.body.classList.add('pane-dragging');
                  const startX = e.clientX;
                  const startW = left.getBoundingClientRect().width;
                  function onMove(ev) {
                    const w = Math.max(280, Math.min(startW + (ev.clientX - startX), window.innerWidth - 300));
                    left.style.width = w + 'px';
                  }
                  function onUp() {
                    document.body.classList.remove('pane-dragging');
                    document.removeEventListener('mousemove', onMove);
                    document.removeEventListener('mouseup', onUp);
                    localStorage.setItem('code-raptor-left-width', Math.round(left.getBoundingClientRect().width));
                  }
                  document.addEventListener('mousemove', onMove);
                  document.addEventListener('mouseup', onUp);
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
            """;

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
