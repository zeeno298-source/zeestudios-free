function youtubeId(input) {
  try {
    const u = new URL(input.trim());
    if (u.protocol !== 'https:' || u.username || u.password) return null;
    const host = u.hostname.toLowerCase();
    let id = null;
    if (host === 'youtu.be') id = u.pathname.split('/')[1];
    else if (['youtube.com','www.youtube.com','m.youtube.com','music.youtube.com'].includes(host)) {
      if (u.pathname === '/watch') id = u.searchParams.get('v');
      else if (/^\/(shorts|embed|live)\//.test(u.pathname)) id = u.pathname.split('/')[2];
    }
    return /^[A-Za-z0-9_-]{11}$/.test(id || '') ? id : null;
  } catch { return null; }
}
if (typeof module !== 'undefined') module.exports = { youtubeId };
if (typeof document !== 'undefined') {
  const $ = id => document.getElementById(id);
  let videos = [];
  try {
    const stored = JSON.parse(localStorage.getItem('zeestudios-videos') || '[]');
    if (Array.isArray(stored)) videos = stored.filter(x => typeof x === 'string' && /^[A-Za-z0-9_-]{11}$/.test(x));
  } catch {}
  function persist() { try { localStorage.setItem('zeestudios-videos', JSON.stringify(videos)); } catch { $('error').textContent = 'Browser storage is unavailable.'; } }
  function page(name) {
    document.querySelectorAll('.page').forEach(el => el.classList.toggle('hidden',el.id !== name));
    document.querySelectorAll('nav button').forEach(el => el.classList.toggle('active',el.dataset.page === name));
    $('crumb').textContent = name.toUpperCase();
    if (name !== 'player') $('embed').replaceChildren();
    window.scrollTo(0,0);
  }
  let queue = [];
  function play(id) {
    const frame = document.createElement('iframe');
    frame.src = 'https://www.youtube.com/embed/' + id;
    frame.title = 'YouTube video player';
    frame.allow = 'accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share';
    frame.allowFullscreen = true;
    $('embed').replaceChildren(frame);
    page('player');
    $('nextVideo').classList.toggle('hidden',queue.length === 0);
  }
  function render() {
    for (const [target, list] of [['recent',videos.slice(0,3)],['items',videos]]) {
      const box = $(target); box.replaceChildren();
      if (!list.length) {
        const empty = document.createElement('div'); empty.className = 'empty';
        empty.textContent = 'Your library is empty. Add a YouTube link to get started.'; box.append(empty);
      }
      for (const id of list) {
        const row = document.createElement('div'); row.className = 'row';
        const thumb = document.createElement('div'); thumb.className = 'thumb'; thumb.textContent = '▶';
        const label = document.createElement('span'); label.textContent = 'YouTube · ' + id;
        const open = document.createElement('button'); open.textContent = 'Preview'; open.onclick = () => { queue = []; play(id); };
        const remove = document.createElement('button'); remove.className = 'link'; remove.textContent = 'Remove';
        remove.onclick = () => { videos = videos.filter(v => v !== id); persist(); render(); };
        row.append(thumb,label,open,remove); box.append(row);
      }
    }
  }
  document.querySelectorAll('[data-page]').forEach(b => b.onclick = () => page(b.dataset.page));
  $('focus').onclick = () => { $('url').focus(); $('url').scrollIntoView({block:'center',behavior:'smooth'}); };
  $('add').onsubmit = e => {
    e.preventDefault(); const id = youtubeId($('url').value);
    if (!id) { $('error').textContent = 'Enter a valid HTTPS YouTube video link.'; return; }
    $('error').textContent = '';
    videos = [id,...videos.filter(v => v !== id)]; persist(); render(); $('url').value = ''; page('library');
  };

  $('nextVideo').onclick = () => { if (queue.length) play(queue.shift()); };
  let lists = [];
  function validList(value) {
    return value && typeof value.title === 'string' && value.title.trim().length > 0 &&
      value.title.trim().length <= 80 && Array.isArray(value.videoIds) &&
      value.videoIds.length > 0 && value.videoIds.length <= 50 &&
      value.videoIds.every(id => typeof id === 'string' && /^[A-Za-z0-9_-]{11}$/.test(id));
  }
  try {
    const saved = JSON.parse(localStorage.getItem('zeestudios-playlists') || '[]');
    if (Array.isArray(saved)) lists = saved.filter(validList);
  } catch {}
  function saveLists() {
    try { localStorage.setItem('zeestudios-playlists', JSON.stringify(lists)); }
    catch { $('playlistStatus').textContent = 'Storage is unavailable.'; }
  }
  function loadLists() {
    const box = $('community'); box.replaceChildren();
    if (!lists.length) box.textContent = 'No playlists yet. Create or import one above.';
    lists.forEach((list, index) => {
      const row = document.createElement('div'); row.className = 'row';
      const title = document.createElement('span'); title.textContent = list.title + ' · ' + list.videoIds.length + ' videos';
      const start = document.createElement('button'); start.textContent = 'Play';
      start.onclick = () => { queue = list.videoIds.slice(1); play(list.videoIds[0]); };
      const share = document.createElement('button'); share.className = 'link'; share.textContent = 'Export';
      share.onclick = () => {
        const blob = new Blob([JSON.stringify({version:1,title:list.title,videoIds:list.videoIds},null,2)],{type:'application/json'});
        const url = URL.createObjectURL(blob); const a = document.createElement('a');
        a.href = url; a.download = 'zeestudios-playlist.json'; a.click();
        setTimeout(() => URL.revokeObjectURL(url),1000);
      };
      const remove = document.createElement('button'); remove.className = 'link'; remove.textContent = 'Remove';
      remove.onclick = () => { lists.splice(index,1); saveLists(); loadLists(); };
      row.append(title,start,share,remove); box.append(row);
    });
  }
  $('refreshLists').onclick = loadLists;
  $('publish').onsubmit = e => {
    e.preventDefault();
    const ids = $('playlistLinks').value.trim().split(/\n/).map(x => x.trim()).filter(Boolean).map(youtubeId);
    const list = {title:$('playlistTitle').value.trim(),videoIds:[...new Set(ids)]};
    if (!validList(list)) { $('playlistStatus').textContent = 'Enter a name and 1–50 valid YouTube links.'; return; }
    lists.unshift(list); saveLists(); loadLists(); $('publish').reset();
    $('playlistStatus').textContent = 'Playlist saved locally.';
  };
  $('importList').onchange = async e => {
    const file = e.target.files[0]; if (!file) return;
    try {
      if (file.size > 20000) throw new Error();
      const list = JSON.parse(await file.text());
      if (list.version !== 1 || !validList(list)) throw new Error();
      lists.unshift({title:list.title,videoIds:[...new Set(list.videoIds)]}); saveLists(); loadLists();
      $('playlistStatus').textContent = 'Playlist imported.';
    } catch { $('playlistStatus').textContent = 'Invalid ZeeStudios playlist file.'; }
    e.target.value = '';
  };
  document.querySelector('[data-page="playlists"]').addEventListener('click',loadLists);
  loadLists();
  if ('serviceWorker' in navigator && location.protocol !== 'file:') {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  }
  render();
}
