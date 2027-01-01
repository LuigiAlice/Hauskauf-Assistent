// CMP-11109 / CMP-10986: WebKit can leave the Compose canvas blank even
// after Skia has drawn it. Install before Skiko creates its WebGL context.
(function () {
  const mode = new URLSearchParams(location.search).get('grafik');
  const appleWebKit = /AppleWebKit/.test(navigator.userAgent) &&
    (navigator.vendor === 'Apple Computer, Inc.' || /iPad|iPhone|iPod/.test(navigator.userAgent));
  if (mode === 'standard' || (!appleWebKit && mode !== 'webkit' && mode !== 'frame')) return;
  window.houseWebKitFrames = true;

  const root = document.getElementById('root');
  const canvas = HTMLCanvasElement.prototype;
  const getContext = canvas.getContext;
  let gl;
  function composeContext(type, options) {
    const host = this.getRootNode().host;
    if ((type !== 'webgl2' && type !== 'webgl') || !root.contains(host || this)) {
      return getContext.apply(this, arguments);
    }
    // The callback alone fixed the blank page in our WebKit test. Keep
    // buffer preservation opt-in because it can increase tablet memory use.
    const context = getContext.call(this, type, { ...options, preserveDrawingBuffer: true });
    if (context) {
      gl = context;
      if (canvas.getContext === composeContext) canvas.getContext = getContext;
    }
    return context;
  }
  // Only the explicit buffer mode needs a context hook and extra flushes.
  if (mode === 'webkit') canvas.getContext = composeContext;

  // Give WebKit a JavaScript callback rather than a Wasm export. Keep the
  // native frame clock and request ID so cancellation still works.
  const request = window.requestAnimationFrame.bind(window);
  window.requestAnimationFrame = function (callback) {
    if (typeof callback !== 'function') return request(callback);
    return request(function (time) {
      try {
        callback.call(this, time);
      } finally {
        if (gl && !gl.isContextLost()) gl.flush();
      }
    });
  };
})();
