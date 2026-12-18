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
      if (typeof window.eruda === "undefined") return;
      if (!initialized) {
        window.eruda.init({
          defaults: {
            displaySize: 45,
            transparency: 0.96,
            theme: "Dark"
          }
        });
        initialized = true;
        visible = true;
        window.eruda.show();
      } else if (visible) {
        window.eruda.hide();
        visible = false;
      } else {
        window.eruda.show();
        visible = true;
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
})();
