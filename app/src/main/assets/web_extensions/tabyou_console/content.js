(() => {
  if (window.__tabyouConsoleBound) return;
  window.__tabyouConsoleBound = true;

  let initialized = false;
  let visible = false;

  const port = browser.runtime.connectNative("tabyou_console");
  port.onMessage.addListener((msg) => {
    if (!msg || msg.action !== "toggle") return;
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
  });
})();
