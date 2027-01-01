// The journal contains opaque references only. Never fetch a URL from an imported journal.
window.housePhotos = (() => {
  const valid = ref => /^hausfoto:[a-f0-9-]{36}$/.test(ref);
  function transaction(mode, action) {
    return new Promise((resolve, reject) => {
      const open = indexedDB.open('hauskauf-assistent.photos', 1);
      open.onupgradeneeded = () => open.result.createObjectStore('photos');
      open.onerror = () => reject(open.error);
      open.onsuccess = () => {
        const db = open.result;
        try {
          const tx = db.transaction('photos', mode);
          tx.onabort = () => reject(tx.error);
          const request = action(tx.objectStore('photos'));
          tx.oncomplete = () => resolve(request.result);
        } catch (error) { reject(error); }
        finally { db.close(); }
      };
    });
  }

  function jpeg(source, width, height, edge) {
    const scale = Math.min(1, edge / Math.max(width, height));
    const canvas = document.createElement('canvas');
    canvas.width = Math.max(1, Math.round(width * scale));
    canvas.height = Math.max(1, Math.round(height * scale));
    const ctx = canvas.getContext('2d');
    ctx.fillStyle = '#fff';
    ctx.fillRect(0, 0, canvas.width, canvas.height);
    ctx.drawImage(source, 0, 0, canvas.width, canvas.height);
    return new Promise((resolve, reject) =>
      canvas.toBlob(blob => blob ? resolve(blob) : reject(Error('JPEG')), 'image/jpeg', 0.9));
  }

  async function resize(blob, edge) {
    const bitmap = await createImageBitmap(blob);
    try { return await jpeg(bitmap, bitmap.width, bitmap.height, edge); }
    finally { bitmap.close(); }
  }

  async function remove(ref) {
    if (valid(ref)) await transaction('readwrite', store => store.delete(ref));
  }

  async function save(blob, selected) {
    const ref = 'hausfoto:' + crypto.randomUUID();
    await transaction('readwrite', store => store.add(blob, ref));
    if (!selected(ref)) await remove(ref);
  }

  // Use native camera capture on phones. Desktop browsers need a live preview.
  async function camera(selected, failed) {
    const dialog = document.createElement('dialog');
    dialog.style.cssText = 'background:#f3f7f6;color:#123b39;border:0;border-radius:16px;max-width:90vw';
    dialog.innerHTML = '<video muted autoplay playsinline style="display:block;max-width:80vw;max-height:65dvh"></video>' +
      '<button disabled>Fotografieren</button> <button>Abbrechen</button>';
    const video = dialog.querySelector('video');
    const [take, cancel] = dialog.querySelectorAll('button');
    for (const button of [take, cancel]) button.style.cssText =
      'margin-top:12px;padding:12px;border:0;border-radius:20px;background:#00695c;color:white;font-size:16px';
    document.body.append(dialog);
    let stream;
    function stop() {
      stream?.getTracks().forEach(track => track.stop());
      window.removeEventListener('pagehide', stop);
      dialog.remove();
    }
    dialog.onclose = stop;
    cancel.onclick = () => dialog.close();
    window.addEventListener('pagehide', stop);
    try {
      dialog.showModal();
      stream = await navigator.mediaDevices.getUserMedia({video:{facingMode:{ideal:'environment'}, width:{ideal:2048}}});
      if (!dialog.open) return stop();
      video.srcObject = stream;
      await video.play();
      take.disabled = false;
      take.onclick = async () => {
        take.disabled = true;
        try {
          const image = jpeg(video, video.videoWidth, video.videoHeight, 2048);
          dialog.close();
          await save(await image, selected);
        } catch { stop(); failed(); }
      };
    } catch { const notify = dialog.isConnected; stop(); if (notify) failed(); }
  }

  function choose(capture, selected, failed) {
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = 'image/jpeg,image/png';
    if (capture) {
      if (!('capture' in input) && navigator.mediaDevices?.getUserMedia) return camera(selected, failed);
      input.setAttribute('capture', 'environment');
    }
    input.onchange = async () => {
      const file = input.files[0];
      if (!file) return;
      try {
        if (!['image/jpeg','image/png'].includes(file.type)) throw Error('Format');
        await save(await resize(file, 2048), selected);
      } catch { failed(); }
    };
    try { input.click(); } catch { failed(); }
  }

  async function read(ref, edge, done) {
    try {
      if (!valid(ref)) throw Error('Reference');
      const blob = await transaction('readonly', store => store.get(ref));
      if (!blob) throw Error('Missing');
      const reader = new FileReader();
      reader.onload = () => done(reader.result.split(',')[1]);
      reader.onerror = () => done('');
      reader.readAsDataURL(edge >= 2048 ? blob : await resize(blob, edge));
    } catch { done(''); }
  }

  return { choose, read, remove: ref => remove(ref).catch(() => {}) };
})();
