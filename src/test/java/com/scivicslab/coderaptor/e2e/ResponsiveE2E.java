package com.scivicslab.coderaptor.e2e;

import com.google.gson.JsonObject;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.CDPSession;
import com.microsoft.playwright.Mouse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.LoadState;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Browser check of the responsive screen and of the nine themes. It is not a unit test: run it against a running
 * code-raptor whose works directory holds at least one Maven project with Javadoc pages, and where searching the
 * symbol {@code tell} finds a line wider than a phone.
 *
 * <pre>
 * java -cp playwright.jar ResponsiveE2E.java http://localhost:29350 chromium geometry.txt [screenshot-dir]
 * </pre>
 *
 * The third argument holds the panes' positions at 1440x900. When the file does not exist it is written from the
 * screen under test, so the first run is made against the version whose layout is to be kept. Exits 0 when every
 * check passes.
 */
public class ResponsiveE2E {

    record Size(int width, int height, boolean touch) {
        boolean phone() { return width <= 699; }
        boolean overlay() { return width >= 700 && width <= 1099; }
        String name() { return width + "x" + height; }
    }

    static final Size PC = new Size(1440, 900, false);
    static final List<Size> SIZES = List.of(new Size(390, 844, true), new Size(667, 375, true),
            new Size(844, 390, true), new Size(768, 1024, true), new Size(1024, 768, true), PC);

    static final List<String> THEMES = List.of("mist", "dusk", "black", "zenburn", "dracula", "chalkboard", "wine", "light-clean", "light-warm");
    static final String THEME_KEY = "code-raptor-theme";

    static String base = "http://localhost:29350";
    static String browserName = "chromium";
    static Path shots = null;
    static int passes = 0;
    static int failures = 0;

    interface Step { void run() throws Exception; }

    static void check(boolean ok, String what) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + what);
        if (ok) passes++; else failures++;
    }

    /** Runs a step; one that cannot be carried out, such as pressing a button that is not there, is a failure. */
    static void step(String what, Step s) {
        try {
            s.run();
        } catch (Exception | AssertionError e) {
            check(false, what + ": " + String.valueOf(e.getMessage()).lines().limit(3).toList());
        }
    }

    /** What sticks out of the screen sideways, leaving out what is inside a frame that scrolls sideways. */
    static final String OUTSIDE = """
        () => {
          const w = document.documentElement.clientWidth, out = [];
          if (document.documentElement.scrollWidth > w + 1) out.push('page scrolls sideways: ' + document.documentElement.scrollWidth);
          for (const el of document.querySelectorAll('body *')) {
            const r = el.getBoundingClientRect();
            if (r.width < 1 || r.height < 1 || getComputedStyle(el).visibility === 'hidden') continue;
            if (r.right <= w + 1 && r.left >= -1) continue;
            let framed = false;
            for (let p = el.parentElement; p && p !== document.body; p = p.parentElement) {
              const c = getComputedStyle(p), q = p.getBoundingClientRect();
              if (/auto|scroll|hidden/.test(c.overflowX) && q.right <= w + 1 && q.left >= -1) { framed = true; break; }
            }
            if (!framed) out.push(el.tagName.toLowerCase() + (el.id ? '#' + el.id : '.' + el.className)
                + ' ' + Math.round(r.left) + '..' + Math.round(r.right));
          }
          // The header and the panes themselves must not hide their controls beyond their edge either.
          for (const el of document.querySelectorAll('button, select, input')) {
            const r = el.getBoundingClientRect();
            if (r.width < 1 || getComputedStyle(el).visibility === 'hidden') continue;
            if (r.right > w + 1 || r.left < -1) out.push('control ' + (el.id || el.className) + ' ' + Math.round(r.left) + '..' + Math.round(r.right));
          }
          return out.slice(0, 6);
        }""";

    /** Texts whose contrast with what is behind them is under 4.5. Disabled controls are left out, as WCAG does. */
    static final String LOW_CONTRAST = """
        () => {
          const parse = s => {
            let m = /rgba?\\(([^)]+)\\)/.exec(s);
            if (m) { const v = m[1].split(/[ ,\\/]+/).filter(Boolean).map(Number); return [v[0], v[1], v[2], v.length > 3 ? v[3] : 1]; }
            m = /color\\(srgb ([^)]+)\\)/.exec(s);
            if (m) { const v = m[1].split(/[ \\/]+/).filter(Boolean).map(Number); return [v[0]*255, v[1]*255, v[2]*255, v.length > 3 ? v[3] : 1]; }
            throw new Error('unknown colour ' + s);
          };
          const over = (a, b) => [0, 1, 2].map(i => a[i] * a[3] + b[i] * (1 - a[3])).concat([1]);
          const lum = c => { const f = c.slice(0, 3).map(v => { v /= 255; return v <= .03928 ? v / 12.92 : Math.pow((v + .055) / 1.055, 2.4); });
            return .2126 * f[0] + .7152 * f[1] + .0722 * f[2]; };
          const ratio = (a, b) => { const x = lum(a), y = lum(b); return (Math.max(x, y) + .05) / (Math.min(x, y) + .05); };
          const chain = el => { const c = []; for (let p = el; p; p = p.parentElement) c.unshift(p); return c; };
          const seen = new Map();
          const judge = (el, text, own) => {
            const r = el.getBoundingClientRect();
            if (r.width < 1 || r.height < 1) return;
            const s = getComputedStyle(el);
            if (s.visibility === 'hidden' || el.closest(':disabled')) return;
            let bg = [255, 255, 255, 1], opacity = 1;
            for (const p of chain(el)) {
              const c = getComputedStyle(p);
              opacity *= Number(c.opacity);
              const b = parse(c.backgroundColor);
              bg = over([b[0], b[1], b[2], b[3] * opacity], bg);
            }
            const f = parse(own || s.color);
            const k = ratio(over([f[0], f[1], f[2], f[3] * opacity], bg), bg);
            if (k < 4.5) seen.set(el.tagName.toLowerCase() + (el.id ? '#' + el.id : '.' + el.className),
                k.toFixed(2) + ' "' + text.trim().slice(0, 24) + '"');
          };
          const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);
          while (walker.nextNode()) {
            const t = walker.currentNode, el = t.parentElement;
            if (!t.data.trim() || /^(script|style|option|textarea|noscript)$/i.test(el.tagName)) continue;
            if (/^\\p{Extended_Pictographic}\\uFE0F?$/u.test(t.data.trim())) continue;
            judge(el, t.data);
          }
          for (const el of document.querySelectorAll('input, textarea, select')) {
            judge(el, el.value || el.placeholder || el.id, !el.value && el.placeholder ? getComputedStyle(el, '::placeholder').color : null);
          }
          return Array.from(seen, ([k, v]) => k + ' ' + v);
        }""";

    /** Buttons, selects and inputs lower than a finger needs. */
    static final String SMALL_TARGETS = """
        () => Array.from(document.querySelectorAll('button, select, input, textarea')).filter(el => {
            const r = el.getBoundingClientRect();
            return r.width > 0 && r.height > 0 && getComputedStyle(el).visibility !== 'hidden' && r.height < 39.5;
          }).map(el => (el.id || el.className || el.tagName) + ' ' + Math.round(el.getBoundingClientRect().height)).slice(0, 8)""";

    static final String GEOMETRY = """
        () => ['#left', '#pane-splitter', '#right', '.project-list', '#projects-pager', '.file-group', '.result-lines'].map(s => {
            const el = document.querySelector(s); if (!el) return s + ' none';
            const r = el.getBoundingClientRect();
            return s + ' ' + Math.round(r.left) + ' ' + Math.round(r.width); }).join('\\n')""";

    static BrowserContext context(Browser browser, Size s) {
        return browser.newContext(new Browser.NewContextOptions().setViewportSize(s.width, s.height)
                .setHasTouch(s.touch).setIsMobile(s.touch).setDeviceScaleFactor(s.touch ? 2 : 1));
    }

    static Page open(BrowserContext ctx, List<String> errors) {
        Page page = ctx.newPage();
        page.setDefaultTimeout(5000);
        page.onPageError(e -> errors.add(String.valueOf(e)));
        page.navigate(base + "/");
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        page.waitForSelector(".project-row", new Page.WaitForSelectorOptions().setTimeout(20000)
                .setState(com.microsoft.playwright.options.WaitForSelectorState.ATTACHED));
        settle(page, 200);
        return page;
    }

    static void settle(Page page, int ms) {
        page.waitForTimeout(ms);
        page.waitForFunction("() => document.getAnimations().every(a => a.playState !== 'running' || a.effect.getTiming().iterations === Infinity)");
    }

    static void press(Page page, Size s, String selector) {
        if (s.touch) page.locator(selector).first().tap(); else page.locator(selector).first().click();
        settle(page, 250);
    }

    static boolean onScreen(Page page, String selector) {
        return (Boolean) page.evaluate("""
            s => { const el = document.querySelector(s); if (!el) return false;
              const r = el.getBoundingClientRect();
              if (r.width < 1 || r.height < 1) return false;
              const x = Math.min(Math.max(r.left + r.width / 2, 0), innerWidth - 1), y = Math.min(Math.max(r.top + r.height / 2, 0), innerHeight - 1);
              const top = document.elementFromPoint(x, y);
              return r.right > 1 && r.left < innerWidth - 1 && r.top < innerHeight && !!top && el.contains(top); }""", selector);
    }

    /** Whether it comes to be shown, or hidden, within 5 s: on a busy machine a pane takes longer to slide. */
    static boolean becomes(Page page, String selector, boolean shown) {
        for (int i = 0; i < 50 && onScreen(page, selector) != shown; i++) page.waitForTimeout(100);
        settle(page, 0);
        return onScreen(page, selector) == shown;
    }

    /** Brings the search side to the screen: the bottom button of a phone, the list button of a tablet. */
    static void showSearchSide(Page page, Size s) {
        if (s.phone()) press(page, s, "#pane-tabs button[data-pane=search]");
        else if (s.overlay() && !onScreen(page, "#symbol-input") && !onScreen(page, "#chat-input")) press(page, s, "#list-toggle");
        if (s.overlay()) page.waitForFunction("() => document.getElementById('left').getBoundingClientRect().left > -1");
    }

    /** After a result was opened: it is shown, and on a narrow screen the search side is out of the way. */
    static void resultShown(Page page, Size s, String at, String what) {
        settle(page, 300);
        check(becomes(page, what, true), at + ": " + what + " is shown");
        if (s.phone() || s.overlay()) check(becomes(page, "#left", false), at + ": the search side is out of the way of " + what);
    }

    /** Measured again for up to 3 s: on a busy machine the list may still be sliding in when it is first measured. */
    static void inside(Page page, String what) {
        List<?> out = (List<?>) page.evaluate(OUTSIDE);
        for (int i = 0; i < 30 && !out.isEmpty(); i++) { page.waitForTimeout(100); out = (List<?>) page.evaluate(OUTSIDE); }
        check(out.isEmpty(), what + ": nothing is outside the screen" + (out.isEmpty() ? "" : " " + out));
    }

    static void targets(Page page, Size s, String what) {
        if (!s.touch) return;
        List<?> small = (List<?>) page.evaluate(SMALL_TARGETS);
        check(small.isEmpty(), what + ": controls are at least 40px high" + (small.isEmpty() ? "" : " " + small));
    }

    static double px(Page page, String selector, String property) {
        return ((Number) page.evaluate("a => parseFloat(getComputedStyle(document.querySelector(a[0]))[a[1]])",
                List.of(selector, property))).doubleValue();
    }

    static void shot(Page page, String theme, Size s, String screen) {
        if (shots != null) page.screenshot(new Page.ScreenshotOptions()
                .setPath(shots.resolve(theme + "-" + s.name() + "-" + screen + ".png")));
    }

    /** The errands a person runs, at one screen size. */
    static void walk(Browser browser, Size s) {
        String at = s.name();
        System.out.println("== " + at);
        List<String> errors = new ArrayList<>();
        try (BrowserContext ctx = context(browser, s)) {
            Page page = open(ctx, errors);
            step(at + " start", () -> {
                inside(page, at + " start");
                if (s.phone()) {
                    check(onScreen(page, "#symbol-input") && !onScreen(page, "#right"), at + ": only the search side is shown");
                    check(onScreen(page, "#pane-tabs"), at + ": the bottom buttons are shown");
                } else if (s.overlay()) {
                    check(!onScreen(page, "#left"), at + ": the search side is closed");
                    check(px(page, "#right", "width") >= s.width - 2, at + ": the result side fills the width");
                } else {
                    check(onScreen(page, "#left") && onScreen(page, "#right"), at + ": the two columns are shown");
                }
                if (!s.phone()) check(!onScreen(page, "#pane-tabs"), at + ": no bottom buttons");
                if (!s.overlay()) check(!onScreen(page, "#list-toggle"), at + ": no list button");
                check(px(page, "body", "fontSize") == 15, at + ": the body's letters are 15px");
            });
            if (s.overlay()) step(at + " open and close the list", () -> {
                press(page, s, "#list-toggle");
                check(becomes(page, "#symbol-input", true), at + ": the list button opens the search side");
                inside(page, at + " list");
                page.touchscreen().tap(s.width - 20, s.height / 2.0);
                settle(page, 400);
                check(becomes(page, "#left", false), at + ": pressing outside closes it");
            });
            step(at + " search side", () -> {
                showSearchSide(page, s);
                check(onScreen(page, "#symbol-input"), at + ": the symbol box is shown");
                inside(page, at + " search side");
                targets(page, s, at + " search side");
                if (s.phone()) check(px(page, "#symbol-input", "fontSize") >= 16, at + ": the input's letters are 16px");
                shot(page, "mist", s, "search");
            });
            step(at + " symbol search", () -> {
                showSearchSide(page, s);
                page.fill("#symbol-input", "tell");
                press(page, s, "button[onclick='goSearch()']");
                page.waitForSelector(".result-line", new Page.WaitForSelectorOptions()
                        .setState(com.microsoft.playwright.options.WaitForSelectorState.ATTACHED));
                resultShown(page, s, at, "#view-symbol");
                inside(page, at + " symbol results");
                if (s.phone()) check((Boolean) page.evaluate("() => { const f = document.querySelector('.result-lines');"
                        + " f.scrollLeft = 1e4; const moved = f.scrollLeft > 0; f.scrollLeft = 0; return moved; }"),
                        at + ": a long code line scrolls inside its own frame");
                shot(page, "mist", s, "result");
            });
            step(at + " Javadoc search", () -> {
                showSearchSide(page, s);
                page.fill("#javadoc-input", "actor");
                press(page, s, "button[onclick='javadocSearch()']");
                page.waitForSelector("#javadoc-results .result-row", new Page.WaitForSelectorOptions()
                        .setState(com.microsoft.playwright.options.WaitForSelectorState.ATTACHED));
                resultShown(page, s, at, "#view-javadoc");
                inside(page, at + " Javadoc results");
                shot(page, "mist", s, "javadoc");
                press(page, s, "#javadoc-results a.doc-link");
                resultShown(page, s, at, "#view-doc");
                inside(page, at + " documentation page");
                targets(page, s, at + " documentation page");
            });
            step(at + " documentation from the project list", () -> {
                showSearchSide(page, s);
                press(page, s, "#projects-list a.tag-docs");
                resultShown(page, s, at, "#view-doc");
            });
            step(at + " build log", () -> {
                page.selectOption("#rebuild-target", "projects");
                press(page, s, "#rebuild-btn");
                resultShown(page, s, at, "#view-build");
                page.waitForSelector("#rebuild-btn:not([disabled])", new Page.WaitForSelectorOptions().setTimeout(20000));
                inside(page, at + " build log");
                targets(page, s, at + " build log");
                shot(page, "mist", s, "build");
            });
            step(at + " AI Chat", () -> {
                showSearchSide(page, s);
                press(page, s, ".left-tab[data-panel=chat]");
                check(onScreen(page, "#chat-input"), at + ": AI Chat is on the search side");
                inside(page, at + " AI Chat");
                targets(page, s, at + " AI Chat");
                if (s.phone()) check(px(page, "#chat-input", "fontSize") >= 16, at + ": the chat box's letters are 16px");
                shot(page, "mist", s, "chat");
                press(page, s, ".left-tab[data-panel=search]");
            });
            check(errors.isEmpty(), at + ": no script error " + errors);
        } catch (Exception e) {
            check(false, at + ": " + e.getMessage());
        }
    }

    static void touch(CDPSession cdp, String type, double x, double y) {
        com.google.gson.JsonArray points = new com.google.gson.JsonArray();
        if (!"touchEnd".equals(type)) {
            JsonObject p = new JsonObject();
            p.addProperty("x", x);
            p.addProperty("y", y);
            points.add(p);
        }
        JsonObject o = new JsonObject();
        o.addProperty("type", type);
        o.add("touchPoints", points);
        cdp.send("Input.dispatchTouchEvent", o);
    }

    /** Drags a handle by a finger: real touch input in Chromium, the same pointer events made by hand in WebKit. */
    static void fingerDrag(Page page, String selector, double dx) {
        BoundingBox b = page.locator(selector).boundingBox();
        double x = b.x + b.width / 2, y = b.y + b.height / 2;
        if ("chromium".equals(browserName)) {
            CDPSession cdp = page.context().newCDPSession(page);
            touch(cdp, "touchStart", x, y);
            for (int i = 1; i <= 5; i++) touch(cdp, "touchMove", x + dx * i / 5, y);
            touch(cdp, "touchEnd", 0, 0);
        } else {
            page.evaluate("""
                a => { const el = document.querySelector(a.s);
                  const fire = (type, x) => el.dispatchEvent(new PointerEvent(type, { bubbles: true, cancelable: true,
                      pointerId: 77, pointerType: 'touch', isPrimary: true, button: 0, buttons: type === 'pointerup' ? 0 : 1, clientX: x, clientY: a.y }));
                  fire('pointerdown', a.x);
                  for (let i = 1; i <= 5; i++) fire('pointermove', a.x + a.dx * i / 5);
                  fire('pointerup', a.x + a.dx); }""", Map.of("s", selector, "x", x, "y", y, "dx", dx));
        }
        page.waitForTimeout(300);
    }

    static void splitter(Browser browser, boolean byTouch) {
        Size s = new Size(PC.width, PC.height, byTouch);
        String at = s.name() + (byTouch ? " by finger" : " by mouse");
        System.out.println("== divider " + at);
        try (BrowserContext ctx = context(browser, s)) {
            Page page = open(ctx, new ArrayList<>());
            step(at, () -> {
                double before = page.locator("#left").boundingBox().width;
                if (byTouch) {
                    fingerDrag(page, "#pane-splitter", 120);
                } else {
                    BoundingBox b = page.locator("#pane-splitter").boundingBox();
                    page.mouse().move(b.x + b.width / 2, b.y + 200);
                    page.mouse().down();
                    page.mouse().move(b.x + b.width / 2 + 120, b.y + 200, new Mouse.MoveOptions().setSteps(5));
                    page.mouse().up();
                    page.waitForTimeout(300);
                }
                double after = page.locator("#left").boundingBox().width;
                check(Math.abs(after - before - 120) < 3, at + ": dragging moves the divider: " + before + " -> " + after);
                page.reload();
                page.waitForTimeout(500);
                check(Math.abs(page.locator("#left").boundingBox().width - after) < 2, at + ": the width is kept");
            });
        }
    }

    static void geometry(Browser browser, Path file) {
        System.out.println("== positions at 1440x900");
        try (BrowserContext ctx = context(browser, PC)) {
            Page page = open(ctx, new ArrayList<>());
            step("positions", () -> {
                page.fill("#symbol-input", "tell");
                page.locator("button[onclick='goSearch()']").click();
                page.waitForSelector(".result-line");
                String now = (String) page.evaluate(GEOMETRY);
                if (!Files.exists(file)) {
                    Files.writeString(file, now);
                    System.out.println("recorded: " + now.replace('\n', ';'));
                } else {
                    check(Files.readString(file).equals(now), "columns and lists are where they were: " + now.replace('\n', ';'));
                }
            });
        }
    }

    static String theme(Page page) {
        return String.valueOf(page.evaluate("() => document.documentElement.getAttribute('data-theme')"));
    }

    static void themeChoice(Browser browser) {
        System.out.println("== theme choice");
        try (BrowserContext ctx = context(browser, PC)) {
            Page page = open(ctx, new ArrayList<>());
            step("theme choice", () -> {
                check(THEMES.equals(page.evaluate("() => Array.from(document.querySelectorAll('#theme-select option')).map(o => o.value)")),
                        "there are the nine themes, in order");
                check("mist".equals(theme(page)) && "mist".equals(page.inputValue("#theme-select")), "the first visit shows Mist");
                page.selectOption("#theme-select", "light-warm");
                page.reload();
                page.waitForTimeout(400);
                check("light-warm".equals(theme(page)) && "light-warm".equals(page.inputValue("#theme-select")), "the choice is kept");
                for (String[] old : new String[][] {{"forest", "chalkboard"}, {"dark-catppuccin", "dusk"}, {"dark-nord", "dusk"}, {"dark-blue", "dusk"},
                        {"light-blue", "mist"}, {"light-green", "mist"}, {"light-red", "mist"}, {"light-clean", "light-clean"},
                        {"light-warm", "light-warm"}, {"no-such-theme", "mist"}}) {
                    page.evaluate("a => localStorage.setItem(a[0], a[1])", List.of(THEME_KEY, old[0]));
                    page.reload();
                    page.waitForTimeout(200);
                    check(old[1].equals(theme(page)), "the saved name " + old[0] + " is shown as " + old[1] + ": " + theme(page));
                }
            });
        }
    }

    static void contrast(Page page, String what) {
        List<?> low = (List<?>) page.evaluate(LOW_CONTRAST);
        check(low.isEmpty(), what + ": every text has a contrast of 4.5" + (low.isEmpty() ? "" : " " + low.stream().limit(8).toList()));
    }

    /** Every screen in one theme, at one size. */
    static void colours(Browser browser, String theme, Size s) {
        String at = theme + " " + s.name();
        System.out.println("== colours " + at);
        try (BrowserContext ctx = context(browser, s)) {
            ctx.addInitScript("localStorage.setItem('" + THEME_KEY + "', '" + theme + "')");
            Page page = open(ctx, new ArrayList<>());
            step(at, () -> {
                check(theme.equals(theme(page)), at + ": the theme is in use");
                showSearchSide(page, s);
                contrast(page, at + " search side");
                shot(page, theme, s, "search");
                page.fill("#symbol-input", "tell");
                press(page, s, "button[onclick='goSearch()']");
                page.waitForSelector(".result-line");
                settle(page, 300);
                contrast(page, at + " symbol results");
                shot(page, theme, s, "result");
                showSearchSide(page, s);
                page.fill("#javadoc-input", "actor");
                press(page, s, "button[onclick='javadocSearch()']");
                page.waitForSelector("#javadoc-results .result-row");
                settle(page, 300);
                contrast(page, at + " Javadoc results");
                page.selectOption("#rebuild-target", "projects");
                press(page, s, "#rebuild-btn");
                page.waitForSelector("#rebuild-btn:not([disabled])", new Page.WaitForSelectorOptions().setTimeout(20000));
                settle(page, 300);
                contrast(page, at + " build log");
                showSearchSide(page, s);
                press(page, s, ".left-tab[data-panel=chat]");
                page.waitForTimeout(800);
                contrast(page, at + " AI Chat");
                shot(page, theme, s, "chat");
            });
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0) base = args[0];
        if (args.length > 1) browserName = args[1];
        Path geometryFile = Path.of(args.length > 2 ? args[2] : "geometry.txt");
        if (args.length > 3) shots = Files.createDirectories(Path.of(args[3]));
        try (Playwright pw = Playwright.create()) {
            Browser browser = ("webkit".equals(browserName) ? pw.webkit() : pw.chromium()).launch();
            geometry(browser, geometryFile);
            for (Size s : SIZES) walk(browser, s);
            splitter(browser, false);
            splitter(browser, true);
            themeChoice(browser);
            for (String theme : THEMES) {
                for (Size s : List.of(SIZES.get(0), SIZES.get(3), PC)) colours(browser, theme, s);
            }
        }
        System.out.println("=== " + browserName + ": " + passes + " passed, " + failures + " failed ===");
        System.exit(failures == 0 ? 0 : 1);
    }
}
