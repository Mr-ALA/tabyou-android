(() => {
  if (window.__tabyouConsoleBound) return;
  window.__tabyouConsoleBound = true;

  let initialized = false;
  let visible = false;
  let readerActive = false;

  const port = browser.runtime.connectNative("tabyou_console");
  port.onMessage.addListener((msg) => {
    if (!msg || !msg.action) return;

    if (msg.action === "toggle") {
      const erudaApi = (typeof eruda !== "undefined" ? eruda : (typeof globalThis !== "undefined" ? globalThis.eruda : null)) || window.eruda;
      if (!erudaApi) {
        toggleFallbackConsole();
        return;
      }
      try {
        if (!initialized) {
          erudaApi.init({
            defaults: {
              displaySize: 45,
              transparency: 0.96,
              theme: "Dark"
            }
          });
          initialized = true;
          visible = true;
          erudaApi.show();
        } else if (visible) {
          erudaApi.hide();
          visible = false;
        } else {
          erudaApi.show();
          visible = true;
        }
      } catch (_err) {
        toggleFallbackConsole();
      }
    } else if (msg.action === "reader_toggle") {
      toggleReaderMode();
    } else if (msg.action === "inject_user_code") {
      if (msg.css && typeof msg.css === "string") {
        const style = document.createElement("style");
        style.textContent = msg.css;
        (document.head || document.documentElement).appendChild(style);
      }
      if (msg.js && typeof msg.js === "string") {
        try {
          new Function(msg.js)();
        } catch (e) {
          console.error("[TabYou Userscript]", e);
        }
      }
    }
  });

  function toggleReaderMode() {
    const existing = document.getElementById("tabyou-reader-overlay");
    if (existing) {
      existing.remove();
      readerActive = false;
      return;
    }

    const source = document.querySelector("article") || document.querySelector("main") || document.body;
    if (!source) return;

    const title = document.title || location.hostname;
    const paragraphs = Array.from(source.querySelectorAll("h1, h2, h3, p, blockquote, pre, li"))
      .map((el) => el.innerText.trim())
      .filter((t) => t.length > 20);

    const overlay = document.createElement("div");
    overlay.id = "tabyou-reader-overlay";
    Object.assign(overlay.style, {
      position: "fixed",
      inset: "0",
      zIndex: "2147483646",
      background: "#11131a",
      color: "#e2e8f0",
      overflowY: "auto",
      padding: "48px 24px",
      fontFamily: "Georgia, serif",
      lineHeight: "1.75",
      fontSize: "19px"
    });

    const container = document.createElement("div");
    Object.assign(container.style, {
      maxWidth: "740px",
      margin: "0 auto"
    });

    const header = document.createElement("div");
    Object.assign(header.style, {
      display: "flex",
      justifyContent: "space-between",
      alignItems: "center",
      marginBottom: "24px",
      borderBottom: "1px solid #2b3142",
      paddingBottom: "12px"
    });

    const h1 = document.createElement("h1");
    h1.textContent = title;
    Object.assign(h1.style, { fontSize: "26px", margin: "0", color: "#ffffff" });

    const closeBtn = document.createElement("button");
    closeBtn.textContent = "Close Reader";
    Object.assign(closeBtn.style, {
      background: "#232838",
      color: "#4c8dff",
      border: "1px solid #2b3142",
      borderRadius: "8px",
      padding: "8px 14px",
      cursor: "pointer",
      fontSize: "13px"
    });
    closeBtn.onclick = () => {
      overlay.remove();
      readerActive = false;
    };

    header.appendChild(h1);
    header.appendChild(closeBtn);
    container.appendChild(header);

    const bodyTexts = paragraphs.length > 0 ? paragraphs : [source.innerText.slice(0, 12000)];
    bodyTexts.forEach((txt) => {
      const p = document.createElement("p");
      p.textContent = txt;
      Object.assign(p.style, { marginBottom: "16px" });
      container.appendChild(p);
    });

    overlay.appendChild(container);
    document.body.appendChild(overlay);
    readerActive = true;
  }

  function toggleFallbackConsole() {
    const existing = document.getElementById("tabyou-fallback-console");
    if (existing) {
      existing.remove();
      return;
    }
    const panel = document.createElement("div");
    panel.id = "tabyou-fallback-console";
    Object.assign(panel.style, {
      position: "fixed",
      left: "12px",
      right: "12px",
      bottom: "12px",
      height: "260px",
      zIndex: "2147483647",
      background: "#12151e",
      color: "#f1f5f9",
      border: "1px solid #2b3142",
      borderRadius: "12px",
      display: "flex",
      flexDirection: "column",
      fontFamily: "monospace",
      fontSize: "12px",
      boxShadow: "0 12px 32px rgba(0,0,0,0.55)"
    });
    const bar = document.createElement("div");
    Object.assign(bar.style, {
      display: "flex",
      justifyContent: "space-between",
      alignItems: "center",
      padding: "8px 12px",
      borderBottom: "1px solid #2b3142",
      background: "#1c202e",
      borderRadius: "12px 12px 0 0"
    });
    bar.innerHTML = "<strong>TabYou Console</strong>";
    const closeBtn = document.createElement("button");
    closeBtn.textContent = "Close";
    Object.assign(closeBtn.style, {
      background: "#252b3d",
      color: "#94a3b8",
      border: "none",
      borderRadius: "6px",
      padding: "4px 10px",
      cursor: "pointer"
    });
    closeBtn.onclick = () => panel.remove();
    bar.appendChild(closeBtn);
    const out = document.createElement("div");
    Object.assign(out.style, {
      flex: "1",
      overflowY: "auto",
      padding: "8px 12px",
      whiteSpace: "pre-wrap"
    });
    const row = document.createElement("div");
    Object.assign(row.style, {
      display: "flex",
      borderTop: "1px solid #2b3142",
      padding: "6px 8px",
      gap: "8px"
    });
    const input = document.createElement("input");
    input.placeholder = "Evaluate JS…";
    Object.assign(input.style, {
      flex: "1",
      background: "#0d0f15",
      color: "#f1f5f9",
      border: "1px solid #2b3142",
      borderRadius: "6px",
      padding: "6px 8px",
      fontFamily: "monospace"
    });
    const runBtn = document.createElement("button");
    runBtn.textContent = "Run";
    Object.assign(runBtn.style, {
      background: "#4c8dff",
      color: "#fff",
      border: "none",
      borderRadius: "6px",
      padding: "6px 12px",
      cursor: "pointer"
    });
    const exec = () => {
      const code = input.value.trim();
      if (!code) return;
      out.textContent += "> " + code + "\n";
      try {
        const res = new Function("return (" + code + ")")();
        out.textContent += String(res) + "\n";
      } catch (e) {
        out.textContent += "Error: " + e.message + "\n";
      }
      input.value = "";
      out.scrollTop = out.scrollHeight;
    };
    runBtn.onclick = exec;
    input.onkeydown = (ev) => { if (ev.key === "Enter") exec(); };
    row.appendChild(input);
    row.appendChild(runBtn);
    panel.appendChild(bar);
    panel.appendChild(out);
    panel.appendChild(row);
    document.body.appendChild(panel);
  }
})();
