// Draws the page from window.APP. Shared by every app's page.
(function () {
  "use strict";
  var A = window.APP, root = document.documentElement, app = document.getElementById("app");
  var repo = "https://github.com/" + A.repo;
  // A setup whose name carries the version is looked up in the newest release (A.asset is how it ends).
  var download = A.setup ? repo + "/releases/latest/download/" + A.setup : repo + "/releases/latest";
  var size = A.size || [1530, 1050], anyColor = A.anyColor !== false;
  if (A.crop) { root.style.setProperty("--zoom", A.crop[0] + "%"); root.style.setProperty("--shift", -A.crop[1] + "%"); }
  var colors = A.colors || ["#FF7A00", "#2F7DF6", "#F5B800", "#20B254", "#8B5CF6", "#EE3344"];
  var lang = stored("lang") || ((navigator.language || "").indexOf("ar") === 0 ? "ar" : "en");
  var theme = stored("theme") || "dark";
  var accent = stored("accent-" + A.name) || A.accent;
  var version = A.version, picked = 0;
  var phone = /Android|iPhone|iPad|iPod/i.test(navigator.userAgent);
  var names = [["برتقالي", "Orange"], ["أزرق", "Blue"], ["أصفر", "Yellow"], ["أخضر", "Green"], ["بنفسجي", "Purple"], ["أحمر", "Red"]];
  var asked = /[?&]lang=(ar|en)\b/.exec(location.search);   // a shared link may choose the language
  if (asked) lang = asked[1];

  function stored(k) { try { return localStorage.getItem(k); } catch (e) { return null; } }
  function keep(k, v) { try { localStorage.setItem(k, v); } catch (e) { } }
  function t(pair) { return esc(pair[lang === "ar" ? 0 : 1]); }
  function esc(s) { return String(s).replace(/[&<>"]/g, function (c) { return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]; }); }
  function pic(path) { return path.replace("{lang}", lang); }

  function paint() {
    var n = parseInt(accent.slice(1), 16), r = n >> 16, g = n >> 8 & 255, b = n & 255;
    root.style.setProperty("--accent", accent);
    var pale = r * 0.299 + g * 0.587 + b * 0.114 > 165;
    root.style.setProperty("--on-accent", pale ? "#201600" : "#fff");
    root.style.setProperty("--shade", pale ? "transparent" : "#0006");
  }

  function swatches() {
    var own = colors.indexOf(accent.toUpperCase()) < 0;
    return '<div class="swatches" role="group" aria-label="' + t(["لون الصفحة", "Page color"]) + '">' +
      colors.map(function (c, i) {
        return '<button class="swatch" data-color="' + c + '" style="--c:' + c + '" aria-pressed="' + (c === accent.toUpperCase()) + '" aria-label="' + t(names[i]) + '"></button>';
      }).join("") +
      (!anyColor ? "</div>" : '<label class="swatch any' + (own ? " on" : "") + '" title="' + t(["لون من اختيارك", "A color of your own"]) + '"><input type="color" id="own" aria-label="' + t(["لون من اختيارك", "A color of your own"]) + '" value="' + accent + '"></label></div>');
  }

  function section(id, title, body) { return '<section id="' + id + '"><h2>' + title + "</h2>" + body + "</section>"; }

  // A phone can't run a Windows setup, so there the button hands the link on.
  function getButton(label) {
    return phone ? '<button class="btn main" data-send>' + t(["أرسل الرابط إلى الكمبيوتر", "Send the link to your computer"]) + "</button>"
      : '<a class="btn main" data-get href="' + download + '">' + label + "</a>";
  }

  function full(path, alt, extra) {
    return '<a class="full"' + (extra || "") + ' href="' + pic(path) + '" aria-label="' + t(["افتح الصورة كاملة", "Open the full picture"]) + '">';
  }

  function send(b) {
    var link = new URL(lang === "ar" ? "./" : "en/", location.href).href.split(/[?#]/)[0];
    if (navigator.share) navigator.share({ title: A.name, url: link }).catch(function () { });
    else if (navigator.clipboard) navigator.clipboard.writeText(link).then(function () { b.textContent = lang === "ar" ? "تم نسخ الرابط" : "Link copied"; });
    else prompt("", link);
  }

  function draw() {
    var had = document.activeElement && document.activeElement.id;
    var ar = lang === "ar";
    root.lang = lang; root.dir = ar ? "rtl" : "ltr"; root.dataset.theme = theme;
    document.title = A.name + " · " + A.headline[ar ? 0 : 1];
    paint();
    var stars = "";
    for (var i = 0; i < 60; i++) stars += '<i style="left:' + (i * 61.8 % 100).toFixed(1) + "%;top:" + (i * 37.3 % 70).toFixed(1) + "%;opacity:" + (0.25 + (i % 5) / 10) + '"></i>';

    app.innerHTML =
      '<div class="sky" aria-hidden="true">' + stars +
        '<svg viewBox="0 0 1440 220" preserveAspectRatio="none"><path class="h1" d="M0 90C180 40 330 60 520 100s330 30 520-20 300-30 400 10V220H0z"/><path class="h2" d="M0 140c200-40 380 20 600 20s320-60 540-50 220 40 300 30v80H0z"/><path class="h3" d="M0 185c240-30 420 25 720 10s420-35 720-15v40H0z"/></svg></div>' +
      '<header><a class="brand" href="#top"><img src="page/icon.png" alt=""><span>' + esc(A.name) + "</span></a>" +
        '<nav><a href="#tour">' + t(["الجولة", "Tour"]) + '</a><a href="#faq">' + t(A.faq.title) + '</a><a href="' + repo + '">GitHub</a></nav>' +
        '<button class="small" id="theme" aria-label="' + t(["غامق أو فاتح", "Dark or light"]) + '">' + (theme === "dark" ? "☀" : "☾") + "</button>" +
        '<button class="small" id="lang">' + (ar ? "English" : "العربية") + "</button></header>" +
      '<main id="top">' +
        '<div class="hero"><p class="name"><img src="page/icon.png" alt=""><span>' + esc(A.name) + "</span></p>" +
          "<h1>" + t(A.headline) + "</h1>" +
          '<p class="intro">' + t(A.intro) + "</p>" +
          '<p class="actions">' + getButton(t(["نزّل لويندوز", "Download for Windows"])) + '<a class="btn" href="' + repo + '">' + t(["الكود على GitHub", "Source on GitHub"]) + "</a></p>" +
          (A.early ? '<p class="early">' + t(A.early) + "</p>" : "") + '<p class="trust">' + t(A.trust) + '<br><a href="#honest">' + t(A.warn) + "</a></p>" +
          '<p class="meta">' + t(["النسخة", "Version"]) + ' <b id="version">' + esc(version) + "</b><br>" + t(A.needs) + "</p>" +
          full(A.shot) + '<img class="window" src="' + pic(A.shot) + '" alt="' + esc(A.name) + '" width="' + size[0] + '" height="' + size[1] + '"></a></div>' +
        section("flow", t(A.flow.title), '<ol class="flow">' + A.flow.steps.map(function (s) { return "<li><h3>" + t(s[0]) + "</h3><p>" + t(s[1]) + "</p></li>"; }).join("") + "</ol>") +
        section("tour", t(A.tour.title), '<div class="tour"><div class="tabs" role="group">' +
          A.tour.items.map(function (it, i) { return '<button data-tab="' + i + '" aria-pressed="' + (i === picked) + '">' + t(it[0]) + "</button>"; }).join("") +
          '</div><figure><figcaption id="said">' + t(A.tour.items[picked][1]) + '</figcaption>' + full(A.tour.items[picked][2], "", ' id="whole"') + '<img id="shown" loading="lazy" src="' + pic(A.tour.items[picked][2]) + '" alt="' + t(A.tour.items[picked][0]) + '" width="' + size[0] + '" height="' + size[1] + '"></a></figure></div>') +
        section("honest", t(A.honest.title), '<ul class="honest">' + A.honest.items.map(function (h) { return "<li>" + t(h) + "</li>"; }).join("") + "</ul>") +
        section("faq", t(A.faq.title), A.faq.items.map(function (q) { return "<details><summary>" + t(q[0]) + "</summary><p>" + t(q[1]) + "</p></details>"; }).join("")) +
        '<section id="facts"><h2>' + t(A.factsTitle) + '</h2><ul class="facts">' + A.facts.map(function (f) {
          return '<li><p class="count"><b>' + esc(f[0]) + "</b> <span>" + t(f[1]) + "</span></p><p>" + t(f[2]) + "</p>" +
            (f[3].length ? '<ul class="chips">' + f[3].map(function (c) { return "<li" + (c[1] ? ' style="--c:' + c[1] + '"' : "") + ' dir="auto">' + t(c[0]) + "</li>"; }).join("") + "</ul>" : "") + "</li>";
        }).join("") + "</ul></section>" +
        section("also", t(A.cards.title), '<ul class="cards">' + A.cards.items.map(function (c) { return "<li><h3>" + t(c[0]) + "</h3><p>" + t(c[1]) + "</p></li>"; }).join("") + "</ul>") +
        '<div class="last"><h2>' + t(A.closing) + "</h2>" + getButton(t(["نزّل", "Download"]) + " " + esc(A.name)) + "</div>" +
      "</main>" +
      "<footer>" + swatches() + '<span class="flix"><img src="page/flix.png" alt=""> FLIX</span><a href="' + repo + '/issues">' + t(["مشكلة أو فكرة؟", "A problem or an idea?"]) + '</a><a href="' + repo + '/blob/HEAD/LICENSE">' + esc(A.license || "GPL-3.0") + "</a>" +
      (A.credit ? '<a href="' + A.credit[2] + '">' + t(A.credit) + "</a>" : "") + "</footer>";
    if (had) { var el = document.getElementById(had); if (el) el.focus({ preventScroll: true }); }
  }

  app.addEventListener("click", function (e) {
    var b = e.target.closest("button");
    if (!b) return;
    if (b.hasAttribute("data-send")) return send(b);
    if (b.id === "lang") { lang = lang === "ar" ? "en" : "ar"; keep("lang", lang); if (asked) history.replaceState(null, "", location.pathname + location.hash); draw(); }
    else if (b.id === "theme") { theme = theme === "dark" ? "light" : "dark"; keep("theme", theme); draw(); }
    else if (b.dataset.color) { choose(b.dataset.color); }
    else if (b.dataset.tab) {
      picked = +b.dataset.tab;
      var it = A.tour.items[picked], img = document.getElementById("shown");
      app.querySelectorAll("[data-tab]").forEach(function (x) { x.setAttribute("aria-pressed", x === b); });
      document.getElementById("said").textContent = it[1][lang === "ar" ? 0 : 1];
      img.src = pic(it[2]); document.getElementById("whole").href = img.src; img.alt = it[0][lang === "ar" ? 0 : 1];
    }
  });
  app.addEventListener("input", function (e) { if (e.target.id === "own") { accent = e.target.value; keep("accent-" + A.name, accent); paint(); } });
  app.addEventListener("change", function (e) { if (e.target.id === "own") choose(e.target.value); });

  // Recolors in place, so the page keeps its spot.
  function choose(c) {
    accent = c; keep("accent-" + A.name, c); paint();
    var inside = app.querySelector(".swatches").contains(document.activeElement);
    app.querySelector(".swatches").outerHTML = swatches();
    if (inside) (app.querySelector('.swatch[data-color="' + c + '"]') || document.getElementById("own")).focus({ preventScroll: true });
  }

  draw();

  fetch("https://api.github.com/repos/" + A.repo + "/releases/latest")
    .then(function (r) { return r.ok ? r.json() : null; })
    .then(function (j) {
      if (!j || !j.tag_name) return;
      version = j.tag_name.replace(/^v/, "");
      document.getElementById("version").textContent = version;
      var file = A.asset && (j.assets || []).filter(function (a) { return a.name.slice(-A.asset.length) === A.asset; })[0];
      if (file) { download = file.browser_download_url; app.querySelectorAll("[data-get]").forEach(function (a) { a.href = download; }); }
    })
    .catch(function () { });
})();
