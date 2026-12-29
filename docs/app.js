// Everything about this app. For another app: copy index.html, en/ and page/, rewrite this file, change the
// title, description, link preview (og:, canonical) and GitHub link in index.html and en/index.html, and take
// new preview pictures with page/card.html (page/share-ar.jpg, page/share-en.jpg).
// Every text is [Arabic, English]. {lang} in a picture path becomes ar or en.
window.APP = {
  name: "FDM",
  repo: "Sattout-Flix/flix-download-manager",
  asset: "_windows_x64.exe",              // the setup's name carries the version, so it is found by its ending
  version: "1.0.6",
  accent: "#FF7A00",
  colors: ["#FF7A00", "#2F7DF6", "#F5B800", "#20B254", "#8B5CF6"],   // the app's own five
  anyColor: false,
  license: "Apache-2.0",
  credit: ["مبني على AB Download Manager", "Based on AB Download Manager", "https://github.com/amir1376/ab-download-manager"],
  size: [1300, 850],
  crop: [220, 53],                        // on a phone: picture width, and how far it moves past the sidebar (%)
  headline: ["أعجبك فيديو؟ نزّله بالجودة التي تريدها", "Like a video? Save it in the quality you want"],
  tagline: ["فيديو وموسيقى وملفات، في مكان واحد", "Videos, music and files, in one place"],
  intro: [
    "مدير تنزيلات سريع لويندوز، مع زر تنزيل على فيديوهات يوتيوب: حتى 4K، أو الصوت وحده.",
    "A fast download manager for Windows, with a download button on YouTube videos: up to 4K, or only the sound."
  ],
  trust: ["مجاني ومفتوح المصدر · بلا حساب ولا إعلانات", "Free and open source · No account, no ads"],
  warn: ["قد يظهر تحذير SmartScreen لأن الملف غير موقّع. اقرأ السبب", "SmartScreen may warn you because the setup is unsigned. See why"],
  closing: ["الفيديو القادم، نزّله بضغطة واحدة", "Your next video, one press away"],
  needs: ["ويندوز 10 و11 (64 بت) · حوالي 80 ميغابايت · بدون صلاحيات مسؤول", "Windows 10 and 11 (64-bit) · about 80 MB · no administrator needed"],
  shot: "readme/{lang}/cover.webp",
  factsTitle: ["باختصار", "At a glance"],
  facts: [                                // [number, title, one line, chips: [[Arabic, English], color]]
    ["4K", ["أعلى جودة للفيديو", "the highest video quality"], ["اختر من القائمة التي على الفيديو نفسه.", "Choose from the list on the video itself."], [
      [["2160p", "2160p"], "#FF7A00"], [["1440p", "1440p"], "#FF9F45"], [["1080p", "1080p"], "#FFC83D"], [["720p", "720p"], "#3DDC84"],
      [["480p", "480p"], "#38D5E8"], [["360p", "360p"], "#4DA3FF"], [["240p", "240p"], "#7C9CFF"], [["144p", "144p"], "#B57BFF"],
      [["MP3", "MP3"], "#FF5C8A"], [["M4A", "M4A"], "#FF8A73"]]],
    ["4", ["متصفحات", "browsers"], ["الإضافة تأتي مع البرنامج.", "The extension comes with the app."],
      ["Chrome", "Edge", "Brave", "Opera"].map(function (n) { return [[n, n]]; })],
    ["16", ["اتصال لكل تنزيل", "connections per download"], ["يُنزَّل الملف على أجزاء، ويمكنك إيقافه وإكماله من المكان نفسه.", "Files come in parts; pause and go on from the same place."], []],
    ["5", ["ألوان", "colors"], ["بضغطة واحدة تأخذ النافذة كلها اللون.", "One press, and the whole window follows."], []]
  ],
  flow: {
    title: ["ثلاث خطوات", "Three steps"],
    steps: [
      [["ثبّت البرنامج", "Install"], ["نزّل ملف التثبيت وافتحه. لا يحتاج إلى صلاحيات المسؤول.", "Download the setup and open it. No administrator needed."]],
      [["أضف الإضافة", "Add the extension"], ["من «الأدوات» ثم «تثبيت إضافة المتصفح»، ويعرض لك البرنامج الخطوات.", "Tools, then Install Browser Extension; the app walks you through it."]],
      [["اضغط «تنزيل»", "Press Download"], ["زر في زاوية الفيديو: اختر الجودة، والباقي على البرنامج.", "A button on the corner of the video: choose a quality, the app does the rest."]]
    ]
  },
  tour: {
    title: ["جولة في البرنامج", "A look inside"],
    items: [
      [["التنزيلات", "Downloads"], ["كل تنزيلاتك بفئاتها، مع السرعة والوقت المتبقي.", "All your downloads by category, with speed and time left."], "readme/{lang}/cover.webp"],
      [["زر يوتيوب", "YouTube button"], ["من 144p حتى 4K، أو الصوت وحده.", "From 144p to 4K, or only the sound."], "readme/{lang}/youtube.webp"],
      [["الألوان", "Colors"], ["خمسة ألوان، والأشكال القديمة ما زالت في الإعدادات.", "Five colors, and the older themes are still in Settings."], "readme/{lang}/colors.webp"],
      [["الإعدادات", "Settings"], ["العربية من اليمين إلى اليسار، والإنجليزية، ولغات كثيرة غيرها.", "Arabic from right to left, English and many more."], "readme/{lang}/settings.webp"]
    ]
  },
  cards: {
    title: ["وأيضًا", "Also in the box"],
    items: [
      [["قوائم انتظار", "Queues"], ["رتّب التنزيلات واجعلها تبدأ في الوقت الذي تريده.", "Line downloads up and start them at a time you choose."]],
      [["تحديد السرعة", "Speed limit"], ["حدّد سرعة التنزيل لتبقى الشبكة لك.", "Limit the speed and keep your line usable."]],
      [["مجلد لكل فئة", "A folder per category"], ["يذهب كل ملف إلى مكانه.", "Every file goes where it belongs."]],
      [["تحديث من البرنامج", "Updates in the app"], ["يعرض النسخة الجديدة ويتأكد من بصمتها.", "Offers the new version and checks its checksum."]]
    ]
  },
  honest: {
    title: ["قبل أن تنزّله", "Before you install"],
    items: [
      ["ملف التثبيت غير موقّع بشهادة مدفوعة. إذا ظهر SmartScreen اضغط More info ثم Run anyway.", "The setup is not signed with a paid certificate. If SmartScreen appears: More info, then Run anyway."],
      ["تُثبَّت الإضافة يدويًا: عليك تشغيل Developer mode في المتصفح.", "The extension is added by hand: you switch on Developer mode in your browser."],
      ["أول تنزيل من يوتيوب أبطأ قليلًا، لأن البرنامج يجلب yt-dlp وDeno وFFmpeg مرة واحدة.", "The first YouTube download takes longer: the app fetches yt-dlp, Deno and FFmpeg once."],
      ["نزّل فقط ما يُسمح لك بتنزيله.", "Download only what you are allowed to."]
    ]
  },
  faq: {
    title: ["أسئلة", "Questions"],
    items: [
      [["هل هو من صنعكم بالكامل؟", "Is it all your own work?"], ["لا. هو نسخة معدّلة من AB Download Manager (رخصة Apache-2.0): اسم وشكل جديدان، وتنزيل من يوتيوب، ومعه إضافة المتصفح. لا علاقة رسمية له بالمشروع الأصلي.", "No. It is a modified version of AB Download Manager (Apache-2.0): a new name and look, YouTube downloads and the extension bundled. It is not affiliated with the original."]],
      [["أين تُحفظ تنزيلاتي وإعداداتي؟", "Where are my settings kept?"], ["في مجلد ‎.flixdm داخل ملف المستخدم، بعيدًا عن ملفات البرنامج.", "In the .flixdm folder of your user profile, away from the program."]],
      [["بماذا يتصل البرنامج على الإنترنت؟", "What goes online?"], ["بالمواقع التي تنزّل منها، وبـ github.com للتحديثات وأدوات الفيديو. لا يُجمع عنك شيء.", "The sites you download from, and github.com for updates and the video tools. Nothing about you is collected."]]
    ]
  }
};
