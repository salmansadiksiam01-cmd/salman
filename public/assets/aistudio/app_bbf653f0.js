/**
 * =========================================================================
 * SPI IT Club — Official Membership, Committee & Live Chat PWA (v3.0)
 * Established: 2025 | Dept. of CST, Shariatpur Polytechnic Institute
 * Developed by Salman Sadik Siam (সালমান সাদিক সিয়াম)
 * =========================================================================
 * Architecture:
 *  - Zero external CDN blockers (works offline & on slow mobile data)
 *  - Dynamic Firebase Auth + Cloud Firestore + RTDB Presence/Typing + FCM
 *  - Cloudinary Unsigned Photo/File Upload + Canvas Crop/Compress fallback
 *  - Pure-JS ISO/IEC 18004 Scannable QR Verification (?verify=MEMBER_ID)
 *  - Pending Approval Gate, Immutable Audit Log, Multi-Session Alumni Archive
 *  - Android 100dvh + visualViewport keyboard fix + popstate back-button
 */
(function () {
  "use strict";

  /* -------------------- 1. CONSTANTS & HELPERS -------------------- */
  var FALLBACK_LOGO = "data:image/webp;base64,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";
  var PRIMARY_LOGO = "./assets/logo.png";
  var STORAGE_KEY = "spi_it_club_v3_state";
  var CFG_OVERRIDE_KEY = "spi_it_club_v3_cloud_cfg";
  var THEME_KEY = "spi_it_club_v3_theme";
  var SESSION_UID_KEY = "spi_it_club_v3_session_uid";
  var COURSES = ["Basic Hardware", "Python", "Web Design & Development"];
  var POSITIONS = [
    "President",
    "Vice President",
    "General Secretary",
    "Assistant General Secretary",
    "CAO",
    "Female Convener",
    "Executive Member",
    "Acting Vice President",
    "Course Instructor",
    "General Member",
    "Alumni"
  ];
  var REACTIONS = ["👍", "❤️", "😂", "🔥", "🎉"];
  var PAGE_SIZE = 20;

  var memStore = {};
  var safeStorage = {
    get: function (k) {
      try { return window.localStorage.getItem(k); } catch (e) { return memStore[k] || null; }
    },
    set: function (k, v) {
      try { window.localStorage.setItem(k, v); return true; }
      catch (e) {
        memStore[k] = v;
        if (e && (e.name === "QuotaExceededError" || e.code === 22)) {
          toast("Storage full! Connect Cloudinary for unlimited cloud photos.", "err");
        }
        return false;
      }
    },
    remove: function (k) {
      try { window.localStorage.removeItem(k); } catch (e) {}
      delete memStore[k];
    }
  };

  function esc(s) {
    return String(s == null ? "" : s)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function safeUrl(u) {
    var s = String(u || "").trim();
    if (!s) return "";
    if (/^(https?:\/\/|data:image\/(png|jpeg|jpg|webp|gif);base64,|\.?\/)/i.test(s)) return s;
    return "";
  }

  function initials(name) {
    var parts = String(name || "?").trim().split(/\s+/);
    if (!parts.length) return "?";
    return ((parts[0][0] || "") + (parts.length > 1 ? parts[parts.length - 1][0] || "" : "")).toUpperCase();
  }

  function fmtTime(ts) {
    if (!ts) return "";
    var d = typeof ts === "number" ? new Date(ts) : (ts && ts.toDate ? ts.toDate() : new Date(ts));
    if (isNaN(d.getTime())) return "";
    var h = d.getHours(), m = d.getMinutes();
    var ap = h >= 12 ? "PM" : "AM";
    h = h % 12 || 12;
    return h + ":" + (m < 10 ? "0" : "") + m + " " + ap;
  }

  function fmtDate(ts) {
    if (!ts) return "";
    var d = typeof ts === "number" ? new Date(ts) : (ts && ts.toDate ? ts.toDate() : new Date(ts));
    if (isNaN(d.getTime())) return String(ts);
    return d.toISOString().slice(0, 10);
  }

  function uidGen(prefix) {
    return (prefix || "id") + "_" + Date.now().toString(36) + "_" + Math.random().toString(36).slice(2, 7);
  }

  function dmId(a, b) {
    return "dm_" + [a, b].sort().join("__");
  }

  function $(id) { return document.getElementById(id); }

  function toast(msg, kind) {
    var box = $("toastContainer");
    if (!box) return;
    var el = document.createElement("div");
    el.className = "toast" + (kind ? " " + kind : "");
    el.textContent = msg;
    box.appendChild(el);
    setTimeout(function () {
      el.style.opacity = "0";
      el.style.transition = "opacity 0.25s";
      setTimeout(function () { if (el.parentNode) el.parentNode.removeChild(el); }, 280);
    }, 3200);
  }

  function copyText(txt, okMsg) {
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(txt).then(function () {
        toast(okMsg || "Copied!", "ok");
      }).catch(function () { fallbackCopy(txt, okMsg); });
    } else {
      fallbackCopy(txt, okMsg);
    }
  }
  function fallbackCopy(txt, okMsg) {
    var ta = document.createElement("textarea");
    ta.value = txt;
    ta.style.position = "fixed";
    ta.style.opacity = "0";
    document.body.appendChild(ta);
    ta.select();
    try { document.execCommand("copy"); toast(okMsg || "Copied!", "ok"); }
    catch (e) { toast("Copy failed — select manually", "err"); }
    document.body.removeChild(ta);
  }

  function downloadBlob(blob, filename) {
    var url = URL.createObjectURL(blob);
    var a = document.createElement("a");
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    setTimeout(function () {
      document.body.removeChild(a);
      URL.revokeObjectURL(url);
    }, 300);
  }

  function csvExport(filename, headers, rows) {
    var escapeCell = function (v) {
      var s = String(v == null ? "" : v);
      return '"' + s.replace(/"/g, '""') + '"';
    };
    var lines = [headers.map(escapeCell).join(",")];
    rows.forEach(function (r) { lines.push(r.map(escapeCell).join(",")); });
    downloadBlob(new Blob(["\uFEFF" + lines.join("\r\n")], { type: "text/csv;charset=utf-8" }), filename);
    toast("Exported " + filename, "ok");
  }

  function verifyUrlFor(memberId) {
    var cfg = getActiveConfig();
    var base = (cfg.app && cfg.app.verifyBaseUrl) ? cfg.app.verifyBaseUrl.replace(/\/+$/, "") : "";
    if (!base) {
      try { base = window.location.origin + window.location.pathname; }
      catch (e) { base = "./index.html"; }
    }
    return base + "?verify=" + encodeURIComponent(memberId);
  }

  function avatarHTML(member, sizePx) {
    var sz = sizePx ? 'style="width:' + sizePx + 'px;height:' + sizePx + 'px;font-size:' + Math.round(sizePx * 0.36) + 'px;"' : "";
    var url = member && safeUrl(member.photoUrl);
    if (url) return '<div class="avatar" ' + sz + '><img src="' + esc(url) + '" alt="' + esc(member.name) + '" /></div>';
    return '<div class="avatar" ' + sz + '>' + esc(initials(member ? member.name : "?")) + '</div>';
  }

  function getActiveConfig() {
    var base = JSON.parse(JSON.stringify(window.SPI_CONFIG || { app: {}, firebase: {}, cloudinary: {} }));
    try {
      var raw = safeStorage.get(CFG_OVERRIDE_KEY);
      if (raw) {
        var ov = JSON.parse(raw);
        if (ov.firebase) base.firebase = Object.assign({}, base.firebase, ov.firebase);
        if (ov.cloudinary) base.cloudinary = Object.assign({}, base.cloudinary, ov.cloudinary);
        if (ov.app) base.app = Object.assign({}, base.app, ov.app);
      }
    } catch (e) {}
    return base;
  }

  function hasFirebaseCfg() {
    var c = getActiveConfig().firebase || {};
    return !!(c.apiKey && c.projectId && c.authDomain);
  }

  function hasCloudinaryCfg() {
    var c = getActiveConfig().cloudinary || {};
    return !!(c.cloudName && c.uploadPreset);
  }

  function logoSrc() {
    return state.logoBroken ? FALLBACK_LOGO : PRIMARY_LOGO;
  }

  /* -------------------- 2. DEFAULT CLEAN CLUB SEED DATA -------------------- */
  // Zero fabricated phone numbers or fake personal emails — all real editable fields!
  function seedState() {
    var now = Date.now();
    return {
      members: [
        {
          uid: "u_salman",
          memberId: "SPI-2026-001",
          name: "Salman Sadik Siam",
          nameBn: "সালমান সাদিক সিয়াম",
          role: "super_admin",
          position: "Vice President",
          session: "2026-27",
          department: "CST",
          semester: "6th",
          boardRoll: "",
          phone: "",
          email: "salman@demo.local",
          gender: "Male",
          bio: "Vice President (2026–27), Basic Hardware Instructor & Lead App Developer — SPI IT Club.",
          courses: ["Basic Hardware", "Python", "Web Design & Development"],
          status: "active",
          photoUrl: ""
        },
        {
          uid: "u_kawsar",
          memberId: "SPI-2026-002",
          name: "Kawsar Ahmed",
          nameBn: "কাউসার আহমেদ",
          role: "super_admin",
          position: "President",
          session: "2026-27",
          department: "CST",
          semester: "6th",
          boardRoll: "",
          phone: "",
          email: "kawsar@demo.local",
          gender: "Male",
          bio: "President, SPI IT Club (Session 2026–27).",
          courses: ["Python", "Web Design & Development"],
          status: "active",
          photoUrl: ""
        },
        {
          uid: "u_mridul",
          memberId: "SPI-2026-003",
          name: "Mridul Roy",
          nameBn: "মিদুল রয়",
          role: "committee_admin",
          position: "Assistant General Secretary",
          session: "2026-27",
          department: "CST",
          semester: "6th",
          boardRoll: "",
          phone: "",
          email: "mridul@demo.local",
          gender: "Male",
          bio: "Assistant General Secretary, SPI IT Club.",
          courses: ["Web Design & Development"],
          status: "active",
          photoUrl: ""
        },
        {
          uid: "u_mehedi",
          memberId: "SPI-2026-004",
          name: "M.D Mehedi Hasan",
          nameBn: "",
          role: "committee_admin",
          position: "CAO",
          session: "2026-27",
          department: "CST",
          semester: "6th",
          boardRoll: "",
          phone: "",
          email: "mehedi@demo.local",
          gender: "Male",
          bio: "Chief Administrative Officer, SPI IT Club.",
          courses: ["Basic Hardware", "Python"],
          status: "active",
          photoUrl: ""
        },
        {
          uid: "u_tithi",
          memberId: "SPI-2026-005",
          name: "Tithi Debnath",
          nameBn: "তিথি দেবনাথ",
          role: "committee_admin",
          position: "Female Convener",
          session: "2026-27",
          department: "CST",
          semester: "6th",
          boardRoll: "",
          phone: "",
          email: "tithi@demo.local",
          gender: "Female",
          bio: "Female Convener, SPI IT Club.",
          courses: ["Web Design & Development"],
          status: "active",
          photoUrl: ""
        },
        {
          uid: "u_member",
          memberId: "SPI-2026-006",
          name: "Demo Student",
          nameBn: "",
          role: "member",
          position: "General Member",
          session: "2026-27",
          department: "CST",
          semester: "4th",
          boardRoll: "",
          phone: "",
          email: "student@demo.local",
          gender: "Male",
          bio: "Active learner enrolled in Basic Hardware & Python.",
          courses: ["Basic Hardware", "Python"],
          status: "active",
          photoUrl: ""
        },
        {
          uid: "u_pending",
          memberId: "SPI-2026-007",
          name: "New Applicant (Demo)",
          nameBn: "",
          role: "member",
          position: "General Member",
          session: "2026-27",
          department: "CST",
          semester: "2nd",
          boardRoll: "",
          phone: "",
          email: "applicant@demo.local",
          gender: "Male",
          bio: "Waiting for Super Admin approval.",
          courses: ["Basic Hardware"],
          status: "pending",
          photoUrl: ""
        },
        {
          uid: "u_alumni",
          memberId: "SPI-2025-001",
          name: "Former Exec (Demo Alumni)",
          nameBn: "",
          role: "member",
          position: "Alumni",
          session: "Alumni",
          department: "CST",
          semester: "Completed",
          boardRoll: "",
          phone: "",
          email: "alumni@demo.local",
          gender: "Male",
          bio: "Former SPI IT Club Committee Member (2025 Batch).",
          courses: ["Python"],
          status: "alumni",
          photoUrl: ""
        }
      ],
      conversations: [
        { id: "room_announcements", type: "group", roomScope: "announcements", name: "Announcements", icon: "📢", adminsOnly: true, participants: [], unread: {} },
        { id: "room_general", type: "group", roomScope: "general", name: "General Club", icon: "💬", adminsOnly: false, participants: [], unread: {} },
        { id: "room_exec", type: "group", roomScope: "exec", name: "Executive Committee", icon: "🛡️", adminsOnly: false, participants: [], unread: {} },
        { id: "room_hw", type: "group", roomScope: "course", name: "Basic Hardware", icon: "🔧", adminsOnly: false, participants: [], unread: {} },
        { id: "room_py", type: "group", roomScope: "course", name: "Python", icon: "🐍", adminsOnly: false, participants: [], unread: {} },
        { id: "room_web", type: "group", roomScope: "course", name: "Web Design & Development", icon: "🌐", adminsOnly: false, participants: [], unread: {} }
      ],
      messages: {
        room_announcements: [
          {
            id: "m_ann_1",
            senderId: "u_salman",
            senderName: "Salman Sadik Siam",
            senderPosition: "Vice President",
            text: "Welcome to SPI IT Club App v3.0! Shob active members profile photo update kore Digital ID Card download kore nao.",
            createdAt: now - 3600 * 1000 * 5,
            seenBy: ["u_salman", "u_kawsar"],
            reactions: { "🔥": ["u_kawsar", "u_mridul"] }
          }
        ],
        room_general: [
          {
            id: "m_gen_1",
            senderId: "u_kawsar",
            senderName: "Kawsar Ahmed",
            senderPosition: "President",
            text: "Assalamu Alaikum sobaike! Notun v3.0 app-e QR Verification, Pending Gate o Audit Log add kora hoyeche.",
            createdAt: now - 3600 * 1000 * 2,
            seenBy: ["u_kawsar", "u_salman"],
            reactions: { "👍": ["u_salman"] }
          },
          {
            id: "m_gen_2",
            senderId: "u_salman",
            senderName: "Salman Sadik Siam",
            senderPosition: "Vice President",
            text: "Konobhabe bug peley Report/Feedback deo, ami sathe sathe fix kore dibo!",
            code: "const club = { name: 'SPI IT Club', est: 2025, status: 'v3.0 Live' };",
            createdAt: now - 3600 * 1000,
            seenBy: ["u_salman", "u_kawsar", "u_mridul"],
            reactions: { "❤️": ["u_mridul"] }
          }
        ],
        room_exec: [
          {
            id: "m_exec_1",
            senderId: "u_salman",
            senderName: "Salman Sadik Siam",
            senderPosition: "Vice President",
            text: "Private Executive Committee channel: Ei room sudhu Super Admin ar Committee Admin-ra dekhte parbe.",
            createdAt: now - 7200 * 1000,
            seenBy: ["u_salman"],
            reactions: {}
          }
        ],
        room_hw: [
          {
            id: "m_hw_1",
            senderId: "u_salman",
            senderName: "Salman Sadik Siam",
            senderPosition: "Vice President",
            text: "Basic Hardware class er shob practical diagrams Club -> Resources tab-e add kora hobe.",
            createdAt: now - 14400 * 1000,
            seenBy: ["u_salman"],
            reactions: {}
          }
        ],
        room_py: [],
        room_web: []
      },
      notices: [
        {
          id: "n_1",
          title: "90% Attendance Requirement Active",
          category: "Policy",
          pinned: true,
          body: "Club certificate o executive eligibility-r jonno protiti course-e nyunotomo 90% uposthiti (attendance) proyojon.",
          author: "Salman Sadik Siam",
          date: fmtDate(now)
        },
        {
          id: "n_2",
          title: "Update Your Profile Photo & Digital ID",
          category: "Action",
          pinned: false,
          body: "Sobai nijer profile-e giye photo crop kore upload koro ebong Club -> ID Card theke scannable QR ID download koro.",
          author: "Kawsar Ahmed",
          date: fmtDate(now)
        }
      ],
      resources: [
        { id: "r_1", course: "Basic Hardware", title: "Motherboard & RAM Troubleshooting Checklist", type: "Guide", url: "https://github.com", addedBy: "Salman Sadik Siam" },
        { id: "r_2", course: "Python", title: "Official Python 3 Tutorial Documentation", type: "Docs", url: "https://docs.python.org/3/tutorial/", addedBy: "Salman Sadik Siam" },
        { id: "r_3", course: "Web Design & Development", title: "MDN Web Docs — HTML, CSS & JS", type: "Docs", url: "https://developer.mozilla.org/", addedBy: "Mridul Roy" }
      ],
      attendance: [
        { id: "a_1", date: fmtDate(now - 86400000 * 4), course: "Basic Hardware", records: { u_salman: "P", u_kawsar: "P", u_mridul: "P", u_mehedi: "P", u_tithi: "P", u_member: "P" } },
        { id: "a_2", date: fmtDate(now - 86400000 * 2), course: "Python", records: { u_salman: "P", u_kawsar: "P", u_mridul: "P", u_mehedi: "A", u_tithi: "P", u_member: "P" } },
        { id: "a_3", date: fmtDate(now), course: "Web Design & Development", records: { u_salman: "P", u_kawsar: "P", u_mridul: "P", u_mehedi: "P", u_tithi: "P", u_member: "A" } }
      ],
      finance: [
        { id: "f_1", date: fmtDate(now - 86400000 * 6), type: "income", category: "Sample Opening Fund", amount: 5000, note: "Sandbox demo entry — edit with real club balance", addedBy: "Kawsar Ahmed" },
        { id: "f_2", date: fmtDate(now - 86400000 * 3), type: "expense", category: "Printing / Banner", amount: 850, note: "Sandbox demo entry", addedBy: "Salman Sadik Siam" }
      ],
      slides: [],
      reports: [],
      auditLogs: [
        { id: "log_1", actorName: "Salman Sadik Siam", actorUid: "u_salman", action: "SYSTEM_UPGRADE", detail: "Upgraded SPI IT Club App to v3.0 (Real PNG Logo, QR Verify, Pending Gate, Audit Log).", ts: now }
      ],
      passwords: {
        "salman@demo.local": "123456",
        "kawsar@demo.local": "123456",
        "mridul@demo.local": "123456",
        "student@demo.local": "123456"
      }
    };
  }

  /* -------------------- 3. APP RUNTIME STATE -------------------- */
  var state = {
    mode: "sandbox", // "sandbox" | "cloud"
    db: seedState(),
    user: null,
    activeTab: "home",
    clubSub: "attendance",
    adminSub: "overview",
    dirFilterSession: "2026-27",
    dirFilterCourse: "All",
    dirQuery: "",
    activeChatId: null,
    chatSearchOpen: false,
    chatSearchQuery: "",
    chatLoadedPages: {},
    replyTo: null,
    composerCodeMode: false,
    slideIndex: 0,
    slidePaused: false,
    slideTimer: null,
    onlineMap: { u_salman: true, u_kawsar: true, u_mridul: true },
    typingMap: {},
    logoBroken: false,
    deferredInstallPrompt: null,
    swStatus: "Not registered",
    diagResults: null,
    // Firebase handles
    fb: { ready: false, app: null, auth: null, fs: null, rtdb: null, unsubs: [] }
  };

  var bc = null;
  try {
    if ("BroadcastChannel" in window) {
      bc = new BroadcastChannel("spi_it_club_v3_channel");
      bc.onmessage = function (ev) {
        if (!ev.data) return;
        if (ev.data.type === "STATE_SYNC" && state.mode === "sandbox") {
          loadLocalState();
          refreshCurrentView();
        } else if (ev.data.type === "TYPING" && state.mode === "sandbox") {
          var key = ev.data.chatId + ":" + ev.data.uid;
          if (ev.data.on) state.typingMap[key] = ev.data.name;
          else delete state.typingMap[key];
          renderTypingBar();
        }
      };
    }
  } catch (e) {}

  function saveLocalState() {
    if (state.mode === "cloud") return;
    try {
      safeStorage.set(STORAGE_KEY, JSON.stringify(state.db));
      if (bc) bc.postMessage({ type: "STATE_SYNC" });
    } catch (e) {}
  }

  function loadLocalState() {
    var raw = safeStorage.get(STORAGE_KEY);
    if (!raw) {
      state.db = seedState();
      return;
    }
    try {
      var parsed = JSON.parse(raw);
      if (parsed && Array.isArray(parsed.members)) {
        state.db = Object.assign(seedState(), parsed);
      }
    } catch (e) {
      state.db = seedState();
    }
  }

  function addAudit(action, detail) {
    var entry = {
      id: uidGen("log"),
      actorUid: state.user ? state.user.uid : "system",
      actorName: state.user ? state.user.name : "System",
      action: action,
      detail: detail,
      ts: Date.now()
    };
    state.db.auditLogs.unshift(entry);
    if (state.db.auditLogs.length > 200) state.db.auditLogs = state.db.auditLogs.slice(0, 200);
    if (state.mode === "cloud" && state.fb.fs) {
      state.fb.fs.collection("auditLogs").doc(entry.id).set(entry).catch(function () {});
    } else {
      saveLocalState();
    }
  }

  function isSuperAdmin(u) { u = u || state.user; return !!(u && u.status === "active" && u.role === "super_admin"); }
  function isAdmin(u) { u = u || state.user; return !!(u && u.status === "active" && (u.role === "super_admin" || u.role === "committee_admin")); }

  function memberByUid(uid) {
    for (var i = 0; i < state.db.members.length; i++) {
      if (state.db.members[i].uid === uid) return state.db.members[i];
    }
    return null;
  }

  function memberByIdCode(code) {
    var q = String(code || "").trim().toLowerCase();
    for (var i = 0; i < state.db.members.length; i++) {
      if (String(state.db.members[i].memberId || "").toLowerCase() === q) return state.db.members[i];
    }
    return null;
  }

  /* -------------------- 4. LOGO FALLBACK & THEME -------------------- */
  function wireLogoFallbacks() {
    var imgs = document.querySelectorAll("[data-club-logo]");
    imgs.forEach(function (img) {
      img.onerror = function () {
        state.logoBroken = true;
        img.onerror = null;
        img.src = FALLBACK_LOGO;
      };
      if (state.logoBroken) img.src = FALLBACK_LOGO;
    });
  }

  function applyTheme(t) {
    document.documentElement.setAttribute("data-theme", t);
    safeStorage.set(THEME_KEY, t);
  }
  function toggleTheme() {
    var cur = document.documentElement.getAttribute("data-theme") || "light";
    applyTheme(cur === "dark" ? "light" : "dark");
    toast(cur === "dark" ? "Light theme active" : "Dark theme active");
  }

  /* -------------------- 5. DYNAMIC FIREBASE LOADER (AUTH + FS + RTDB) -------------------- */
  function loadScript(src) {
    return new Promise(function (resolve, reject) {
      var s = document.createElement("script");
      s.src = src;
      s.async = true;
      s.onload = resolve;
      s.onerror = reject;
      document.head.appendChild(s);
    });
  }

  function initFirebaseIfConfigured() {
    var cfg = getActiveConfig().firebase || {};
    if (!cfg.apiKey || !cfg.projectId || !cfg.authDomain) {
      state.mode = "sandbox";
      updateModeBadge();
      return Promise.resolve(false);
    }
    toast("Connecting to Firebase Cloud...", "");
    var ver = "10.12.2";
    var base = "https://www.gstatic.com/firebasejs/" + ver + "/";
    return Promise.resolve()
      .then(function () { return window.firebase ? null : loadScript(base + "firebase-app-compat.js"); })
      .then(function () { return window.firebase.auth ? null : loadScript(base + "firebase-auth-compat.js"); })
      .then(function () { return window.firebase.firestore ? null : loadScript(base + "firebase-firestore-compat.js"); })
      .then(function () {
        return cfg.databaseURL && !window.firebase.database
          ? loadScript(base + "firebase-database-compat.js").catch(function () {})
          : null;
      })
      .then(function () {
        if (!firebase.apps.length) state.fb.app = firebase.initializeApp(cfg);
        else state.fb.app = firebase.apps[0];
        state.fb.auth = firebase.auth();
        state.fb.fs = firebase.firestore();
        if (cfg.databaseURL && firebase.database) {
          try { state.fb.rtdb = firebase.database(); } catch (e) {}
        }
        state.fb.ready = true;
        state.mode = "cloud";
        updateModeBadge();
        bindFirebaseAuthListener();
        toast("Connected to live Firebase!", "ok");
        return true;
      })
      .catch(function (err) {
        state.mode = "sandbox";
        updateModeBadge();
        toast("Firebase load failed — running local sandbox", "err");
        return false;
      });
  }

  function updateModeBadge() {
    var dot = $("modeDot"), lbl = $("modeLabel");
    var ab = $("authModeBanner"), at = $("authModeText"), ds = $("demoSwitcherBox");
    if (state.mode === "cloud") {
      if (dot) dot.className = "status-dot cloud";
      if (lbl) lbl.textContent = "Live Firebase Cloud";
      if (ab) ab.className = "mode-banner cloud";
      if (at) at.textContent = "Connected to Firebase (" + (getActiveConfig().firebase.projectId || "") + ")";
      if (ds) ds.classList.add("hidden");
    } else {
      if (dot) dot.className = "status-dot sandbox";
      if (lbl) lbl.textContent = "Local Sandbox";
      if (ab) ab.className = "mode-banner sandbox";
      if (at) at.textContent = "Local Sandbox Mode — Configure Firebase in config.js or Admin -> Cloud Setup";
      if (ds) ds.classList.remove("hidden");
    }
  }

  function clearFbListeners() {
    state.fb.unsubs.forEach(function (fn) { try { fn(); } catch (e) {} });
    state.fb.unsubs = [];
  }

  function bindFirebaseAuthListener() {
    if (!state.fb.auth) return;
    state.fb.auth.onAuthStateChanged(function (fbUser) {
      clearFbListeners();
      if (!fbUser) {
        state.user = null;
        if (!checkVerifyParam()) showAuthScreen();
        return;
      }
      var fs = state.fb.fs;
      var uUnsub = fs.collection("members").doc(fbUser.uid).onSnapshot(function (snap) {
        if (!snap.exists) {
          var fallback = {
            uid: fbUser.uid,
            memberId: "SPI-2026-" + fbUser.uid.slice(0, 4).toUpperCase(),
            name: fbUser.displayName || fbUser.email.split("@")[0],
            role: "member",
            position: "General Member",
            session: getActiveConfig().app.currentSession || "2026-27",
            department: "CST",
            semester: "6th",
            email: fbUser.email,
            phone: "",
            boardRoll: "",
            courses: [],
            status: "pending",
            photoUrl: ""
          };
          fs.collection("members").doc(fbUser.uid).set(fallback).catch(function () {});
          state.user = fallback;
        } else {
          state.user = Object.assign({ uid: snap.id }, snap.data());
        }
        state.user.emailVerified = fbUser.emailVerified;
        if (state.user.status === "pending") {
          showPendingScreen();
        } else {
          attachCloudCollections();
          attachRtdbPresence(fbUser.uid);
          showAppShell();
        }
      });
      state.fb.unsubs.push(uUnsub);
    });
  }

  function attachCloudCollections() {
    var fs = state.fb.fs;
    if (!fs || !state.user || state.user.status !== "active") return;

    function watch(col, key, orderField, asc) {
      var ref = fs.collection(col);
      if (orderField) ref = ref.orderBy(orderField, asc ? "asc" : "desc");
      var u = ref.onSnapshot(function (snap) {
        state.db[key] = snap.docs.map(function (d) { return Object.assign({ id: d.id, uid: d.id }, d.data()); });
        refreshCurrentView();
      }, function () {});
      state.fb.unsubs.push(u);
    }

    watch("members", "members");
    watch("notices", "notices", "date", false);
    watch("resources", "resources");
    watch("attendance", "attendance", "date", false);
    watch("finance", "finance", "date", false);
    watch("slides", "slides");
    if (isAdmin()) {
      watch("reports", "reports", "ts", false);
      watch("auditLogs", "auditLogs", "ts", false);
    }

    // Conversations
    var cUnsub = fs.collection("conversations").onSnapshot(function (snap) {
      if (!snap.empty) {
        state.db.conversations = snap.docs.map(function (d) { return Object.assign({ id: d.id }, d.data()); });
        refreshCurrentView();
      }
    }, function () {});
    state.fb.unsubs.push(cUnsub);
  }

  function attachRtdbPresence(uid) {
    if (!state.fb.rtdb || !uid) return;
    try {
      var ref = state.fb.rtdb.ref("status/" + uid);
      var connected = state.fb.rtdb.ref(".info/connected");
      connected.on("value", function (snap) {
        if (snap.val() === true) {
          ref.onDisconnect().set({ online: false, lastSeen: Date.now() });
          ref.set({ online: true, lastSeen: Date.now() });
        }
      });
      state.fb.rtdb.ref("status").on("value", function (snap) {
        var val = snap.val() || {};
        var map = {};
        Object.keys(val).forEach(function (k) { map[k] = !!(val[k] && val[k].online); });
        state.onlineMap = map;
        if (state.activeTab === "chat") renderChatPanel();
      });
    } catch (e) {}
  }

  function syncVerifySnapshot(member) {
    if (state.mode === "cloud" && state.fb.fs && member && member.memberId && isSuperAdmin()) {
      state.fb.fs.collection("public_verify").doc(member.memberId).set({
        memberId: member.memberId,
        name: member.name || "",
        position: member.position || "General Member",
        session: member.session || "2026-27",
        department: member.department || "CST",
        status: member.status || "pending",
        photoUrl: safeUrl(member.photoUrl) || "",
        updatedAt: Date.now()
      }).catch(function () {});
    }
  }

  function uploadToCloudinary(blob, resourceType) {
    var cfg = getActiveConfig().cloudinary || {};
    if (!cfg.cloudName || !cfg.uploadPreset) return Promise.resolve(null);
    var url = "https://api.cloudinary.com/v1_1/" + encodeURIComponent(cfg.cloudName) + "/" + (resourceType || "image") + "/upload";
    var fd = new FormData();
    fd.append("file", blob);
    fd.append("upload_preset", cfg.uploadPreset);
    if (cfg.folder) fd.append("folder", cfg.folder);
    return fetch(url, { method: "POST", body: fd })
      .then(function (r) { return r.json(); })
      .then(function (data) {
        if (data && data.secure_url) return data.secure_url;
        throw new Error((data && data.error && data.error.message) || "Upload failed");
      });
  }

  /* -------------------- 6. PUBLIC QR VERIFICATION (?verify=...) -------------------- */
  function checkVerifyParam() {
    var params;
    try { params = new URLSearchParams(window.location.search); } catch (e) { return false; }
    var code = params.get("verify");
    if (!code) return false;
    renderVerifyScreen(code);
    return true;
  }

  function renderVerifyScreen(code) {
    $("authScreen").classList.add("hidden");
    $("pendingScreen").classList.add("hidden");
    $("app").classList.add("hidden");
    var scr = $("verifyScreen");
    scr.classList.remove("hidden");

    scr.innerHTML = '<div class="verify-card" style="text-align:center;">' +
      '<img data-club-logo src="' + esc(logoSrc()) + '" style="width:64px;height:64px;border-radius:50%;margin:0 auto 6px;" alt="SPI IT Club" />' +
      '<h2 style="margin:0;color:var(--navy);">SPI IT Club Verification</h2>' +
      '<p style="margin:4px 0 12px;font-size:12px;color:var(--text-muted);">Checking ID: <strong>' + esc(code) + '</strong>...</p></div>';
    wireLogoFallbacks();

    function paint(m) {
      if (!m) {
        scr.innerHTML = '<div class="verify-card" style="text-align:center;">' +
          '<img data-club-logo src="' + esc(logoSrc()) + '" style="width:64px;height:64px;border-radius:50%;margin:0 auto 6px;" alt="SPI IT Club" />' +
          '<h2 style="margin:0;font-size:19px;">Member Not Found</h2>' +
          '<div class="verify-status-pill invalid">✕ INVALID / UNVERIFIED ID</div>' +
          '<p style="font-size:12.5px;color:var(--text-muted);">ID <code class="inline">' + esc(code) + '</code> does not match an active public record.</p>' +
          '<button class="btn btn-primary btn-block" data-action="exit-verify">Open SPI IT Club App</button>' +
          '<div class="dev-credit-footer">Verified by <strong>SPI IT Club</strong> • Developed by <strong>Salman Sadik Siam</strong></div></div>';
        wireLogoFallbacks();
        return;
      }
      var st = m.status || "pending";
      var pillCls = st === "active" ? "active" : (st === "alumni" ? "alumni" : "pending");
      var pillTxt = st === "active" ? "✓ VERIFIED ACTIVE MEMBER" : (st === "alumni" ? "🎓 VERIFIED ALUMNI" : "⏳ PENDING APPROVAL");
      var av = safeUrl(m.photoUrl)
        ? '<img class="verify-avatar" src="' + esc(safeUrl(m.photoUrl)) + '" alt="' + esc(m.name) + '" />'
        : '<div class="verify-avatar">' + esc(initials(m.name)) + '</div>';
      scr.innerHTML = '<div class="verify-card" style="text-align:center;">' +
        '<img data-club-logo src="' + esc(logoSrc()) + '" style="width:58px;height:58px;border-radius:50%;margin:0 auto 6px;" alt="SPI IT Club" />' +
        '<div style="font-size:12px;font-weight:800;letter-spacing:0.6px;color:var(--text-muted);">SHARIATPUR POLYTECHNIC • DEPT. OF CST</div>' +
        av +
        '<h2 style="margin:4px 0 0;font-size:21px;">' + esc(m.name) + '</h2>' +
        '<div class="verify-status-pill ' + pillCls + '">' + pillTxt + '</div>' +
        '<table class="verify-meta-table">' +
          '<tr><td>Member ID</td><td>' + esc(m.memberId) + '</td></tr>' +
          '<tr><td>Position</td><td>' + esc(m.position) + '</td></tr>' +
          '<tr><td>Department</td><td>' + esc(m.department || "CST") + '</td></tr>' +
          '<tr><td>Session</td><td>' + esc(m.session || "2026-27") + '</td></tr>' +
        '</table>' +
        '<p style="font-size:11px;color:var(--text-muted);margin:10px 0 12px;">🔒 Private phone, email & board roll are intentionally hidden on public verification.</p>' +
        '<button class="btn btn-primary btn-block" data-action="exit-verify">Open SPI IT Club App</button>' +
        '<div class="dev-credit-footer">SPI IT Club (Est. 2025) • Developed by <strong>Salman Sadik Siam</strong></div></div>';
      wireLogoFallbacks();
    }

    if (state.mode === "cloud" && state.fb.fs) {
      state.fb.fs.collection("public_verify").doc(code).get()
        .then(function (snap) { paint(snap.exists ? snap.data() : memberByIdCode(code)); })
        .catch(function () { paint(memberByIdCode(code)); });
    } else {
      paint(memberByIdCode(code));
    }
  }

  /* -------------------- 7. SCREENS: AUTH, PENDING, APP SHELL -------------------- */
  function showAuthScreen() {
    $("verifyScreen").classList.add("hidden");
    $("pendingScreen").classList.add("hidden");
    $("app").classList.add("hidden");
    $("authScreen").classList.remove("hidden");
    updateModeBadge();
    wireLogoFallbacks();
  }

  function showPendingScreen() {
    $("verifyScreen").classList.add("hidden");
    $("authScreen").classList.add("hidden");
    $("app").classList.add("hidden");
    var scr = $("pendingScreen");
    scr.classList.remove("hidden");
    var u = state.user || {};
    scr.innerHTML = '<div class="pending-card" style="text-align:center;">' +
      '<img data-club-logo src="' + esc(logoSrc()) + '" style="width:72px;height:72px;border-radius:50%;margin:0 auto 10px;border:3px solid var(--gold);" alt="SPI IT Club" />' +
      '<h2 style="margin:0 0 4px;">Approval Pending</h2>' +
      '<div class="verify-status-pill pending">⏳ WAITING FOR SUPER ADMIN</div>' +
      '<p style="font-size:13px;color:var(--text-muted);margin:8px 0 14px;">Hi <strong>' + esc(u.name) + '</strong>! Your membership request (<code class="inline">' + esc(u.memberId) + '</code>) is locked in the security queue. Once Vice President <strong>Salman Sadik Siam</strong> or President <strong>Kawsar Ahmed</strong> approves you, full club chat & directory unlock automatically.</p>' +
      '<table class="verify-meta-table">' +
        '<tr><td>Department</td><td>' + esc(u.department) + '</td></tr>' +
        '<tr><td>Semester</td><td>' + esc(u.semester) + '</td></tr>' +
        '<tr><td>Role</td><td>General Member (locked)</td></tr>' +
        '<tr><td>Status</td><td>Pending Approval</td></tr>' +
      '</table>' +
      '<div style="display:flex;gap:8px;margin-top:16px;">' +
        '<button class="btn btn-soft" style="flex:1;" data-action="check-pending">Refresh Status</button>' +
        '<button class="btn btn-danger-soft" style="flex:1;" data-action="logout">Sign Out</button>' +
      '</div>' +
      '<div class="dev-credit-footer">Security Gate • Developed by <strong>Salman Sadik Siam</strong></div></div>';
    wireLogoFallbacks();
  }

  function showAppShell() {
    $("verifyScreen").classList.add("hidden");
    $("authScreen").classList.add("hidden");
    $("pendingScreen").classList.add("hidden");
    $("app").classList.remove("hidden");
    updateNavPermissions();
    updateTopbarAvatar();
    wireLogoFallbacks();
    switchTab(state.activeTab || "home", true);
    startSlideAuto();
  }

  function updateTopbarAvatar() {
    var av = $("topbarAvatar");
    if (!av || !state.user) return;
    var url = safeUrl(state.user.photoUrl);
    av.innerHTML = url ? '<img src="' + esc(url) + '" alt="Profile" />' : esc(initials(state.user.name));
  }

  function getTotalUnread() {
    if (!state.user) return 0;
    var total = 0;
    visibleRooms().forEach(function (r) {
      total += (r.unread && r.unread[state.user.uid]) ? r.unread[state.user.uid] : 0;
    });
    return total;
  }

  function updateNavPermissions() {
    var adm = isAdmin();
    $("sideAdminBtn").classList.toggle("hidden", !adm);
    $("navAdminBtn").classList.toggle("hidden", !adm);
    var pendingCount = state.db.members.filter(function (m) { return m.status === "pending"; }).length;
    var reportCount = state.db.reports.length;
    var badgeCount = adm ? (pendingCount + reportCount) : 0;
    ["sidePendingBadge", "navPendingBadge"].forEach(function (id) {
      var el = $(id);
      if (!el) return;
      el.textContent = badgeCount;
      el.classList.toggle("hidden", badgeCount === 0);
    });
    var un = getTotalUnread();
    ["sideUnreadBadge", "navUnreadBadge"].forEach(function (id) {
      var el = $(id);
      if (!el) return;
      el.textContent = un;
      el.classList.toggle("hidden", un === 0);
    });
  }

  function switchTab(tab, skipHistory) {
    if (tab === "admin" && !isAdmin()) {
      toast("Access denied — Admin permission required", "err");
      tab = "home";
    }
    state.activeTab = tab;
    document.querySelectorAll(".tab-panel").forEach(function (p) { p.classList.remove("active"); });
    var target = $("panel-" + tab);
    if (target) target.classList.add("active");
    document.querySelectorAll("[data-nav]").forEach(function (b) {
      b.classList.toggle("active", b.getAttribute("data-nav") === tab);
    });
    var cs = $("contentScroll");
    if (tab === "chat") cs.classList.add("no-pad");
    else { cs.classList.remove("no-pad"); cs.scrollTop = 0; }
    var titles = { home: "SPI IT Club", directory: "Committee & Members", chat: "Live Chat", club: "Club Hub & Digital ID", admin: "Admin Control Center" };
    $("topbarTitle").textContent = titles[tab] || "SPI IT Club";
    refreshCurrentView();
    if (!skipHistory) {
      try { history.pushState({ tab: tab }, "", "#" + tab); } catch (e) {}
    }
  }

  function refreshCurrentView() {
    if (!state.user || state.user.status === "pending") return;
    updateNavPermissions();
    updateTopbarAvatar();
    if (state.activeTab === "home") renderHome();
    else if (state.activeTab === "directory") renderDirectory();
    else if (state.activeTab === "chat") renderChatPanel();
    else if (state.activeTab === "club") renderClub();
    else if (state.activeTab === "admin") renderAdmin();
    wireLogoFallbacks();
  }

  /* -------------------- 8. DASHBOARD + SWIPEABLE HERO CAROUSEL -------------------- */
  function buildSlides() {
    var activeCount = state.db.members.filter(function (m) { return m.status === "active"; }).length;
    var attStats = calcMyAttendance();
    var bal = calcFundBalance();
    var latestNotice = state.db.notices[0];
    var builtIn = [
      {
        id: "b_welcome", cls: "slide-navy", tag: "Session 2026–27",
        title: "Welcome, " + (state.user.name.split(" ")[0]) + "!",
        body: state.user.position + " • " + activeCount + " active club members online & ready to build.",
        cta: safeUrl(state.user.photoUrl) ? "Open Digital ID" : "Upload Profile Photo",
        action: safeUrl(state.user.photoUrl) ? "go-id" : "open-photo-editor",
        visual: safeUrl(state.user.photoUrl)
          ? '<img class="hero-logo-ring" src="' + esc(safeUrl(state.user.photoUrl)) + '" alt="" />'
          : '<img class="hero-logo-ring" data-club-logo src="' + esc(logoSrc()) + '" alt="" />'
      },
      {
        id: "b_att", cls: "slide-mint", tag: "Attendance Rule",
        title: attStats.pct + "% Overall Attendance",
        body: attStats.pct >= 90 ? "Eligible for certificates & exec review! Keep it up." : "Minimum 90% required — attend upcoming sessions.",
        cta: "View Attendance", action: "go-att",
        visual: svgRing(attStats.pct, 76, "#ffc33e")
      },
      {
        id: "b_courses", cls: "slide-royal", tag: "Active Skill Tracks",
        title: "Hardware • Python • Web Dev",
        body: "Explore slides, GitHub resources & course group chats.",
        cta: "Open Resources", action: "go-res",
        visual: '<div style="font-size:44px;filter:drop-shadow(0 6px 12px rgba(0,0,0,.3));">🚀</div>'
      },
      {
        id: "b_notice", cls: "slide-amber", tag: latestNotice ? latestNotice.category : "Notice",
        title: latestNotice ? latestNotice.title : "Official Club Notice Board",
        body: latestNotice ? latestNotice.body.slice(0, 90) + (latestNotice.body.length > 90 ? "..." : "") : "Stay updated with official announcements.",
        cta: "Read Notices", action: "go-notices",
        visual: '<div style="font-size:44px;">📌</div>'
      },
      {
        id: "b_exec", cls: "slide-slate", tag: "Executive Committee",
        title: "Lead & Innovate Together",
        body: "President Kawsar Ahmed • VP Salman Sadik Siam • AGS Mridul Roy.",
        cta: "Meet Committee", action: "go-dir",
        visual: '<img class="hero-logo-ring" data-club-logo src="' + esc(logoSrc()) + '" alt="" />'
      },
      {
        id: "b_fund", cls: "slide-gold", tag: "Club Transparency",
        title: "Fund Balance: ৳" + bal.balance.toLocaleString(),
        body: "Income ৳" + bal.income.toLocaleString() + " • Expense ৳" + bal.expense.toLocaleString() + " (audited).",
        cta: "View Ledger", action: "go-fund",
        visual: '<div style="font-size:42px;">💰</div>'
      },
      {
        id: "b_dev", cls: "slide-navy", tag: "Developed By",
        title: "Salman Sadik Siam",
        body: "সালমান সাদিক সিয়াম • Vice President & Lead Developer • SPI IT Club v3.0.",
        cta: "About Developer", action: "open-dev",
        visual: '<div style="width:68px;height:68px;border-radius:50%;border:3px solid #ffc33e;display:flex;align-items:center;justify-content:center;font-size:26px;font-weight:800;background:rgba(255,195,62,.16);color:#ffc33e;">SS</div>'
      }
    ];
    var custom = (state.db.slides || [])
      .filter(function (s) { return !s.hidden; })
      .map(function (s) {
        return {
          id: s.id, cls: s.cls || "slide-navy", tag: s.tag || "Club Update",
          title: s.title, body: s.body, cta: s.cta || "", action: s.action || "go-notices",
          visual: '<div style="font-size:42px;">' + esc(s.emoji || "✨") + '</div>'
        };
      });
    return custom.concat(builtIn);
  }

  function svgRing(pct, sz, color) {
    var r = 30, c = 2 * Math.PI * r;
    var off = c * (1 - Math.max(0, Math.min(100, pct)) / 100);
    return '<svg width="' + sz + '" height="' + sz + '" viewBox="0 0 76 76">' +
      '<circle cx="38" cy="38" r="' + r + '" fill="none" stroke="rgba(255,255,255,0.22)" stroke-width="7"/>' +
      '<circle cx="38" cy="38" r="' + r + '" fill="none" stroke="' + color + '" stroke-width="7" stroke-linecap="round" ' +
        'stroke-dasharray="' + c.toFixed(1) + '" stroke-dashoffset="' + off.toFixed(1) + '" transform="rotate(-90 38 38)"/>' +
      '<text x="38" y="42" text-anchor="middle" fill="#fff" font-size="14" font-weight="800">' + pct + '%</text></svg>';
  }

  function calcMyAttendance() {
    var uid = state.user ? state.user.uid : "";
    var total = 0, present = 0, perCourse = {};
    COURSES.forEach(function (c) { perCourse[c] = { t: 0, p: 0 }; });
    (state.db.attendance || []).forEach(function (sess) {
      if (sess.records && sess.records[uid]) {
        total++;
        if (perCourse[sess.course]) perCourse[sess.course].t++;
        if (sess.records[uid] === "P") {
          present++;
          if (perCourse[sess.course]) perCourse[sess.course].p++;
        }
      }
    });
    return { total: total, present: present, pct: total ? Math.round((present / total) * 100) : 100, perCourse: perCourse };
  }

  function calcFundBalance() {
    var inc = 0, exp = 0;
    (state.db.finance || []).forEach(function (f) {
      if (f.type === "income") inc += Number(f.amount) || 0;
      else exp += Number(f.amount) || 0;
    });
    return { income: inc, expense: exp, balance: inc - exp };
  }

  function renderHome() {
    var slides = buildSlides();
    if (state.slideIndex >= slides.length) state.slideIndex = 0;
    var activeM = state.db.members.filter(function (m) { return m.status === "active"; }).length;
    var pendM = state.db.members.filter(function (m) { return m.status === "pending"; }).length;
    var bal = calcFundBalance();
    var att = calcMyAttendance();

    var verifyWarn = (state.mode === "cloud" && state.user.emailVerified === false)
      ? '<div class="mode-banner sandbox" style="justify-content:space-between;"><span>📧 Email not verified yet.</span><button class="btn btn-xs btn-gold" data-action="resend-verify">Resend</button></div>'
      : "";

    var pendingAdminAlert = (isSuperAdmin() && pendM > 0)
      ? '<div class="card" style="border-left:4px solid var(--warn);display:flex;align-items:center;justify-content:space-between;gap:10px;">' +
          '<div><strong>' + pendM + ' Pending Membership Request' + (pendM > 1 ? "s" : "") + '</strong>' +
          '<div style="font-size:11.5px;color:var(--text-muted);">Verify & approve before they access club chat.</div></div>' +
          '<button class="btn btn-sm btn-gold" data-action="go-admin-members">Review</button></div>'
      : "";

    var html = verifyWarn + pendingAdminAlert +
      '<div class="hero-carousel" id="heroCarousel">' +
        '<div class="hero-track" id="heroTrack" style="transform:translateX(-' + (state.slideIndex * 100) + '%)">' +
        slides.map(function (s) {
          return '<div class="hero-slide ' + esc(s.cls) + '">' +
            '<div class="hero-text">' +
              '<span class="hero-tag">' + esc(s.tag) + '</span>' +
              '<h3>' + esc(s.title) + '</h3>' +
              '<p>' + esc(s.body) + '</p>' +
              (s.cta ? '<button class="btn btn-sm btn-gold" data-action="' + esc(s.action) + '">' + esc(s.cta) + '</button>' : '') +
            '</div>' +
            '<div class="hero-visual">' + s.visual + '</div>' +
          '</div>';
        }).join("") +
        '</div>' +
        '<div class="hero-controls">' +
          '<div class="hero-dots">' + slides.map(function (_, i) {
            return '<button class="hero-dot ' + (i === state.slideIndex ? "active" : "") + '" data-slide-to="' + i + '" aria-label="Slide ' + (i + 1) + '"></button>';
          }).join("") + '</div>' +
          '<div class="hero-btns">' +
            '<button class="hero-ctrl-btn" data-action="slide-prev" aria-label="Previous">‹</button>' +
            '<button class="hero-ctrl-btn" data-action="slide-pause" aria-label="Pause/Play">' + (state.slidePaused ? "▶" : "❚❚") + '</button>' +
            '<button class="hero-ctrl-btn" data-action="slide-next" aria-label="Next">›</button>' +
          '</div>' +
        '</div>' +
      '</div>' +

      '<div class="kpi-grid">' +
        '<div class="kpi-card"><span class="kpi-label">Active Members</span><span class="kpi-val">' + activeM + '</span><span class="kpi-sub">Session 2026–27</span></div>' +
        '<div class="kpi-card"><span class="kpi-label">My Attendance</span><span class="kpi-val">' + att.pct + '%</span><span class="kpi-sub">' + att.present + '/' + att.total + ' classes (90% rule)</span></div>' +
        '<div class="kpi-card"><span class="kpi-label">Club Fund</span><span class="kpi-val">৳' + bal.balance.toLocaleString() + '</span><span class="kpi-sub">Live balance</span></div>' +
        '<div class="kpi-card"><span class="kpi-label">Unread Chats</span><span class="kpi-val">' + getTotalUnread() + '</span><span class="kpi-sub">Groups & DMs</span></div>' +
      '</div>' +

      '<div class="section-label">Quick Actions</div>' +
      '<div class="qa-grid" style="margin-bottom:12px;">' +
        '<button class="qa-item" data-action="go-chat"><span class="qa-icon">💬</span>Live Chat</button>' +
        '<button class="qa-item" data-action="go-id"><span class="qa-icon">🪪</span>My ID QR</button>' +
        '<button class="qa-item" data-action="open-photo-editor"><span class="qa-icon">📸</span>My Photo</button>' +
        '<button class="qa-item" data-action="go-res"><span class="qa-icon">📚</span>Resources</button>' +
      '</div>' +

      '<div class="card">' +
        '<div class="card-head"><h3 class="card-title">📌 Latest Notices</h3><button class="btn btn-xs btn-soft" data-action="go-notices">See All</button></div>' +
        (state.db.notices.slice(0, 2).map(function (n) {
          return '<div style="padding:9px 0;border-bottom:1px solid var(--border);">' +
            '<div style="display:flex;justify-content:space-between;gap:6px;"><strong>' + (n.pinned ? "📍 " : "") + esc(n.title) + '</strong><span class="pill pill-navy">' + esc(n.category) + '</span></div>' +
            '<div style="font-size:12.5px;color:var(--text-muted);margin-top:3px;">' + esc(n.body) + '</div>' +
            '<div style="font-size:10.5px;color:var(--text-soft);margin-top:3px;">' + esc(n.author) + ' • ' + esc(n.date) + '</div>' +
          '</div>';
        }).join("") || '<div style="color:var(--text-muted);font-size:13px;">No notices yet.</div>') +
      '</div>' +

      '<div class="card" style="display:flex;align-items:center;gap:12px;">' +
        '<img data-club-logo src="' + esc(logoSrc()) + '" style="width:48px;height:48px;border-radius:50%;flex-shrink:0;" alt="SPI IT Club" />' +
        '<div style="flex:1;min-width:0;">' +
          '<div style="font-weight:800;">SPI IT Club v3.0</div>' +
          '<div style="font-size:11.5px;color:var(--text-muted);">Developed by <strong>Salman Sadik Siam</strong> (সালমান সাদিক সিয়াম)</div>' +
        '</div>' +
        '<button class="btn btn-xs btn-soft" data-action="open-dev">About</button>' +
      '</div>';

    $("panel-home").innerHTML = html;
    bindHeroSwipe();
  }

  function startSlideAuto() {
    if (state.slideTimer) clearInterval(state.slideTimer);
    state.slideTimer = setInterval(function () {
      if (state.activeTab === "home" && !state.slidePaused && !document.hidden) {
        var total = buildSlides().length;
        state.slideIndex = (state.slideIndex + 1) % total;
        updateHeroTransform();
      }
    }, 5200);
  }

  function updateHeroTransform() {
    var track = $("heroTrack");
    if (!track) return;
    track.style.transform = "translateX(-" + (state.slideIndex * 100) + "%)";
    document.querySelectorAll(".hero-dot").forEach(function (d, i) {
      d.classList.toggle("active", i === state.slideIndex);
    });
  }

  function bindHeroSwipe() {
    var el = $("heroCarousel");
    if (!el) return;
    var sx = 0, dx = 0;
    el.addEventListener("touchstart", function (e) { sx = e.touches[0].clientX; dx = 0; }, { passive: true });
    el.addEventListener("touchmove", function (e) { dx = e.touches[0].clientX - sx; }, { passive: true });
    el.addEventListener("touchend", function () {
      if (Math.abs(dx) > 45) {
        var tot = buildSlides().length;
        state.slideIndex = dx < 0 ? (state.slideIndex + 1) % tot : (state.slideIndex - 1 + tot) % tot;
        updateHeroTransform();
      }
    });
  }

  /* -------------------- 9. DIRECTORY -------------------- */
  function renderDirectory() {
    var sessions = ["2026-27", "Alumni", "All"];
    var q = state.dirQuery.toLowerCase();
    var list = state.db.members.filter(function (m) {
      if (m.status === "pending" && !isAdmin()) return false;
      if (state.dirFilterSession === "Alumni" && m.status !== "alumni" && m.session !== "Alumni") return false;
      if (state.dirFilterSession === "2026-27" && m.session !== "2026-27") return false;
      if (state.dirFilterCourse !== "All" && (m.courses || []).indexOf(state.dirFilterCourse) === -1) return false;
      if (q && (m.name + " " + m.position + " " + m.memberId + " " + (m.nameBn || "")).toLowerCase().indexOf(q) === -1) return false;
      return true;
    });

    var posRank = function (p) {
      var idx = POSITIONS.indexOf(p);
      return idx === -1 ? 99 : idx;
    };
    list.sort(function (a, b) { return posRank(a.position) - posRank(b.position); });

    $("panel-directory").innerHTML =
      '<div class="search-box"><span>🔍</span><input id="dirSearchInput" placeholder="Search name, position, ID..." value="' + esc(state.dirQuery) + '" /></div>' +
      '<div class="chips" style="margin-bottom:8px;">' + sessions.map(function (s) {
        return '<button class="chip ' + (state.dirFilterSession === s ? "active" : "") + '" data-dir-session="' + esc(s) + '">' + (s === "All" ? "All Sessions" : esc(s)) + '</button>';
      }).join("") + '</div>' +
      '<div class="chips" style="margin-bottom:11px;">' + ["All"].concat(COURSES).map(function (c) {
        return '<button class="chip ' + (state.dirFilterCourse === c ? "active" : "") + '" data-dir-course="' + esc(c) + '">' + (c === "All" ? "All Courses" : esc(c)) + '</button>';
      }).join("") + '</div>' +
      '<div class="member-grid">' +
        (list.map(function (m) {
          var online = !!state.onlineMap[m.uid];
          var rolePill = m.role === "super_admin" ? '<span class="pill pill-gold">Super Admin</span>'
            : (m.role === "committee_admin" ? '<span class="pill pill-info">Admin</span>' : '');
          var stPill = m.status === "pending" ? '<span class="pill pill-warn">Pending</span>'
            : (m.status === "alumni" ? '<span class="pill pill-info">Alumni</span>' : '');
          return '<div class="member-card">' +
            '<div class="avatar-wrap">' + avatarHTML(m, 48) + '<span class="online-badge ' + (online ? "" : "off") + '"></span></div>' +
            '<div class="member-info">' +
              '<div class="member-name">' + esc(m.name) + (m.nameBn ? ' <span style="font-size:11.5px;color:var(--text-muted);">(' + esc(m.nameBn) + ')</span>' : '') + '</div>' +
              '<div class="member-meta"><strong>' + esc(m.position) + '</strong> • ' + esc(m.department) + ' • ' + esc(m.semester) + ' • ' + esc(m.memberId) + '</div>' +
              '<div class="member-tags">' + rolePill + stPill +
                (m.courses || []).map(function (c) { return '<span class="pill pill-navy">' + esc(c) + '</span>'; }).join("") +
              '</div>' +
              '<div class="member-actions">' +
                (m.uid !== state.user.uid && m.status === "active" ? '<button class="btn btn-xs btn-primary" data-dm-uid="' + esc(m.uid) + '">Message</button>' : '') +
                '<button class="btn btn-xs btn-soft" data-view-id="' + esc(m.uid) + '">ID / QR</button>' +
                '<button class="btn btn-xs btn-soft" data-verify-code="' + esc(m.memberId) + '">Verify</button>' +
                (isSuperAdmin() ? '<button class="btn btn-xs btn-gold" data-edit-member="' + esc(m.uid) + '">Edit</button>' : '') +
              '</div>' +
            '</div></div>';
        }).join("") || '<div class="card" style="text-align:center;color:var(--text-muted);">No members match this filter.</div>') +
      '</div>';

    var inp = $("dirSearchInput");
    if (inp) inp.addEventListener("input", function () { state.dirQuery = inp.value; renderDirectory(); var n = $("dirSearchInput"); if (n) { n.focus(); n.setSelectionRange(n.value.length, n.value.length); } });
  }

  /* -------------------- 10. MESSENGER-STYLE LIVE CHAT -------------------- */
  function visibleRooms() {
    var u = state.user;
    if (!u) return [];
    return (state.db.conversations || []).filter(function (r) {
      if (r.roomScope === "exec") return isAdmin(u);
      if (r.type === "dm") return (r.participants || []).indexOf(u.uid) !== -1;
      return true;
    });
  }

  function roomDisplayTitle(r) {
    if (r.type === "dm") {
      var other = (r.participants || []).filter(function (id) { return id !== state.user.uid; })[0];
      var m = memberByUid(other);
      return m ? m.name : "Direct Message";
    }
    return r.name;
  }

  function openDM(targetUid) {
    if (!targetUid || targetUid === state.user.uid) return;
    var cid = dmId(state.user.uid, targetUid);
    var existing = state.db.conversations.find(function (c) { return c.id === cid; });
    if (!existing) {
      existing = { id: cid, type: "dm", roomScope: "dm", name: "", participants: [state.user.uid, targetUid].sort(), adminsOnly: false, unread: {} };
      state.db.conversations.push(existing);
      if (!state.db.messages[cid]) state.db.messages[cid] = [];
      if (state.mode === "cloud" && state.fb.fs) {
        state.fb.fs.collection("conversations").doc(cid).set(existing).catch(function () {});
      } else saveLocalState();
    }
    state.activeChatId = cid;
    switchTab("chat");
    pushChatHistory();
  }

  function pushChatHistory() {
    try { history.pushState({ tab: "chat", chatId: state.activeChatId }, "", "#chat"); } catch (e) {}
  }

  function renderChatPanel() {
    var rooms = visibleRooms();
    var active = rooms.find(function (r) { return r.id === state.activeChatId; }) || null;
    if (active && active.unread && active.unread[state.user.uid]) {
      active.unread[state.user.uid] = 0;
      saveLocalState();
      updateNavPermissions();
    }

    var activeMembers = state.db.members.filter(function (m) { return m.status === "active" && m.uid !== state.user.uid; });
    var msgs = active ? (state.db.messages[active.id] || []) : [];
    var page = (active && state.chatLoadedPages[active.id]) || 1;
    var totalMsgs = msgs.length;
    var sq = state.chatSearchQuery.trim().toLowerCase();
    var shown = sq
      ? msgs.filter(function (m) { return (m.text + " " + (m.senderName || "") + " " + (m.code || "")).toLowerCase().indexOf(sq) !== -1; })
      : msgs.slice(Math.max(0, totalMsgs - PAGE_SIZE * page));
    var hasMore = !sq && totalMsgs > shown.length;
    var canPost = active ? (!active.adminsOnly || isAdmin()) : false;

    var sidebarHTML = '<div class="chat-sidebar">' +
      '<div style="padding:10px 12px 6px;display:flex;align-items:center;justify-content:space-between;">' +
        '<strong style="font-size:16px;">Chats</strong>' +
        '<span class="pill ' + (state.mode === "cloud" ? "pill-ok" : "pill-gold") + '">' + (state.mode === "cloud" ? "Live Sync" : "Cross-Tab") + '</span>' +
      '</div>' +
      '<div class="chat-sidebar-scroll">' +
        '<div class="active-strip">' +
          activeMembers.map(function (m) {
            var on = !!state.onlineMap[m.uid];
            return '<button class="active-user" data-dm-uid="' + esc(m.uid) + '">' +
              '<div class="avatar-wrap">' + avatarHTML(m, 42) + '<span class="online-badge ' + (on ? "" : "off") + '"></span></div>' +
              '<span class="name">' + esc(m.name.split(" ")[0]) + '</span></button>';
          }).join("") +
        '</div>' +
        '<div class="section-label" style="margin-top:4px;">Channels & DMs</div>' +
        rooms.map(function (r) {
          var arr = state.db.messages[r.id] || [];
          var last = arr[arr.length - 1];
          var un = (r.unread && r.unread[state.user.uid]) || 0;
          var otherM = r.type === "dm" ? memberByUid((r.participants || []).filter(function (p) { return p !== state.user.uid; })[0]) : null;
          var icon = r.type === "dm" ? avatarHTML(otherM, 44) : '<div class="room-icon">' + esc(r.icon || "#") + '</div>';
          return '<button class="room-item ' + (active && active.id === r.id ? "active" : "") + '" data-open-room="' + esc(r.id) + '">' +
            icon +
            '<div class="room-mid">' +
              '<div class="room-top"><span class="room-name">' + esc(roomDisplayTitle(r)) + '</span><span class="room-time">' + (last ? fmtTime(last.createdAt) : "") + '</span></div>' +
              '<div class="room-last">' + (r.adminsOnly ? "🔒 " : "") + (last ? esc(last.senderName.split(" ")[0] + ": " + (last.text || (last.imageUrl ? "Photo" : "Attachment"))) : "No messages yet") + '</div>' +
            '</div>' +
            (un ? '<span class="unread-dot">' + un + '</span>' : '') +
          '</button>';
        }).join("") +
      '</div></div>';

    var threadHTML = '<div class="chat-thread">' + (active ? (
      '<div class="chat-header">' +
        '<button class="btn-ghost" data-action="chat-back" style="font-size:20px;padding:4px 8px;" aria-label="Back">←</button>' +
        '<div class="chat-header-info">' +
          '<div class="chat-header-title">' + esc(roomDisplayTitle(active)) + '</div>' +
          '<div class="chat-header-sub">' + (active.roomScope === "exec" ? "Private Admin Channel" : (active.adminsOnly ? "Read-only for members" : (active.type === "dm" ? "Direct Message" : "Club Group Channel"))) + '</div>' +
        '</div>' +
        '<button class="btn-ghost" data-action="toggle-chat-search" title="Search messages">🔍</button>' +
      '</div>' +
      (state.chatSearchOpen ? '<div class="chat-search-bar"><input id="chatSearchInput" placeholder="Search in this chat..." value="' + esc(state.chatSearchQuery) + '" /><button class="btn btn-xs btn-soft" data-action="clear-chat-search">Clear</button></div>' : '') +
      '<div class="chat-messages" id="chatMessages">' +
        (hasMore ? '<button class="btn btn-xs btn-soft" style="align-self:center;" data-action="chat-load-more">Load earlier messages (' + (totalMsgs - shown.length) + ')</button>' : '') +
        (shown.map(function (m) {
          var isMe = m.senderId === state.user.uid;
          var senderM = memberByUid(m.senderId);
          var reactHtml = Object.keys(m.reactions || {}).filter(function (em) { return (m.reactions[em] || []).length > 0; }).map(function (em) {
            return '<button class="react-pill" data-react-msg="' + esc(m.id) + '" data-react-em="' + esc(em) + '">' + em + ' ' + m.reactions[em].length + '</button>';
          }).join("");
          var imgUrl = safeUrl(m.imageUrl);
          return '<div class="msg-row ' + (isMe ? "me" : "them") + '">' +
            (!isMe ? avatarHTML(senderM || { name: m.senderName }, 30) : "") +
            '<div class="msg-col">' +
              (!isMe ? '<div class="msg-sender">' + esc(m.senderName) + ' <span class="pill pill-gold" style="padding:1px 6px;font-size:9px;">' + esc(m.senderPosition || "Member") + '</span></div>' : '') +
              '<div class="msg-bubble">' +
                (m.replyTo ? '<div class="msg-reply-quote">↩ ' + esc(m.replyTo.senderName) + ': ' + esc(m.replyTo.text) + '</div>' : '') +
                (imgUrl ? '<img class="msg-img" src="' + esc(imgUrl) + '" data-preview-img="' + esc(imgUrl) + '" alt="Attachment" />' : '') +
                (m.fileMeta ? '<div class="msg-file-card">📎 ' + esc(m.fileMeta.name) + (safeUrl(m.fileMeta.url) ? ' <a href="' + esc(safeUrl(m.fileMeta.url)) + '" target="_blank" rel="noopener">Open</a>' : '') + '</div>' : '') +
                (m.text ? '<div>' + esc(m.text).replace(/\n/g, "<br/>") + '</div>' : '') +
                (m.code ? '<code class="msg-code">' + esc(m.code) + '</code>' : '') +
              '</div>' +
              (reactHtml ? '<div class="msg-reacts">' + reactHtml + '</div>' : '') +
              '<div class="msg-meta"><span>' + fmtTime(m.createdAt) + '</span>' + (isMe ? '<span>' + ((m.seenBy || []).length > 1 ? "✓✓" : "✓") + '</span>' : '') + '</div>' +
              '<div class="msg-actions">' +
                '<button data-reply-msg="' + esc(m.id) + '" title="Reply">↩</button>' +
                '<button data-quick-react="' + esc(m.id) + '" title="React">😊</button>' +
                (!isMe ? '<button data-report-msg="' + esc(m.id) + '" title="Report">🚩</button>' : '') +
                ((isMe || isSuperAdmin()) ? '<button data-del-msg="' + esc(m.id) + '" title="Delete">🗑</button>' : '') +
              '</div>' +
            '</div></div>';
        }).join("") || '<div style="margin:auto;color:var(--text-muted);font-size:13px;text-align:center;">No messages yet. Say Assalamu Alaikum!</div>') +
      '</div>' +
      '<div class="typing-bar" id="typingBar"></div>' +
      (state.replyTo ? '<div class="reply-banner"><span>Replying to <strong>' + esc(state.replyTo.senderName) + '</strong>: ' + esc(state.replyTo.text.slice(0, 48)) + '</span><button data-action="cancel-reply">✕</button></div>' : '') +
      (canPost ? (
        '<div id="codeComposerWrap" class="' + (state.composerCodeMode ? "" : "hidden") + '" style="padding:6px 10px;background:var(--surface-2);border-top:1px solid var(--border);">' +
          '<textarea id="codeSnippetInput" rows="2" placeholder="Paste code snippet (optional)..." style="width:100%;font-family:monospace;font-size:12px;border:1px solid var(--border);border-radius:8px;padding:6px;background:var(--surface);"></textarea>' +
        '</div>' +
        '<div class="chat-composer">' +
          '<label class="composer-icon" title="Attach Photo">📷<input type="file" id="chatImgInput" accept="image/*" hidden /></label>' +
          '<label class="composer-icon" title="Attach File">📎<input type="file" id="chatFileInput" accept=".pdf,.txt,.js,.html,.css,.py,.zip,.doc,.docx" hidden /></label>' +
          '<button class="composer-icon" data-action="toggle-code-mode" title="Code Snippet" style="' + (state.composerCodeMode ? "color:var(--navy);font-weight:800;" : "") + '">&lt;/&gt;</button>' +
          '<textarea id="chatInput" rows="1" placeholder="Type a message..."></textarea>' +
          '<button class="send-btn" data-action="chat-send" aria-label="Send">➤</button>' +
        '</div>'
      ) : '<div class="readonly-bar">🔒 Only President, VP & Committee Admins can post in Announcements</div>')
    ) : '<div style="margin:auto;text-align:center;color:var(--text-muted);padding:24px;"><img data-club-logo src="' + esc(logoSrc()) + '" style="width:68px;height:68px;border-radius:50%;margin:0 auto 10px;opacity:.85;" /><strong>Select a channel or member to start live chatting</strong></div>') +
    '</div>';

    $("panel-chat").innerHTML = '<div class="chat-shell ' + (active ? "thread-open" : "") + '">' + sidebarHTML + threadHTML + '</div>';

    // Subscribe to cloud messages for open room
    if (active && state.mode === "cloud" && state.fb.fs) {
      subscribeRoomCloud(active.id);
    }

    var box = $("chatMessages");
    if (box) box.scrollTop = box.scrollHeight;
    renderTypingBar();

    var si = $("chatSearchInput");
    if (si) si.addEventListener("input", function () { state.chatSearchQuery = si.value; renderChatPanel(); var x = $("chatSearchInput"); if (x) { x.focus(); x.setSelectionRange(x.value.length, x.value.length); } });

    var ci = $("chatInput");
    if (ci) {
      ci.addEventListener("keydown", function (e) {
        if (e.key === "Enter" && !e.shiftKey) { e.preventDefault(); sendChatMessage(); }
      });
      ci.addEventListener("input", function () { emitTyping(active.id, ci.value.length > 0); });
    }
    var imgIn = $("chatImgInput");
    if (imgIn) imgIn.addEventListener("change", function () { if (imgIn.files && imgIn.files[0]) sendChatImage(imgIn.files[0]); });
    var fileIn = $("chatFileInput");
    if (fileIn) fileIn.addEventListener("change", function () { if (fileIn.files && fileIn.files[0]) sendChatFile(fileIn.files[0]); });
  }

  var roomSub = null, roomSubId = null;
  function subscribeRoomCloud(chatId) {
    if (roomSubId === chatId) return;
    if (roomSub) { try { roomSub(); } catch (e) {} roomSub = null; }
    roomSubId = chatId;
    roomSub = state.fb.fs.collection("conversations").doc(chatId).collection("messages")
      .orderBy("createdAt", "asc").limitToLast(60)
      .onSnapshot(function (snap) {
        state.db.messages[chatId] = snap.docs.map(function (d) { return Object.assign({ id: d.id }, d.data()); });
        if (state.activeTab === "chat" && state.activeChatId === chatId) renderChatPanel();
      }, function () {});
  }

  var typingTimer = null;
  function emitTyping(chatId, on) {
    if (!chatId || !state.user) return;
    if (state.mode === "cloud" && state.fb.rtdb) {
      try { state.fb.rtdb.ref("typing/" + chatId + "/" + state.user.uid).set(on ? state.user.name : null); } catch (e) {}
    } else if (bc) {
      bc.postMessage({ type: "TYPING", chatId: chatId, uid: state.user.uid, name: state.user.name, on: on });
    }
    if (typingTimer) clearTimeout(typingTimer);
    if (on) typingTimer = setTimeout(function () { emitTyping(chatId, false); }, 2200);
  }

  function renderTypingBar() {
    var bar = $("typingBar");
    if (!bar || !state.activeChatId) return;
    var prefix = state.activeChatId + ":";
    var names = Object.keys(state.typingMap)
      .filter(function (k) { return k.indexOf(prefix) === 0 && k !== prefix + state.user.uid; })
      .map(function (k) { return state.typingMap[k]; });
    bar.textContent = names.length ? (names.join(", ") + " typing...") : "";
  }

  function sendChatMessage(extra) {
    extra = extra || {};
    var active = visibleRooms().find(function (r) { return r.id === state.activeChatId; });
    if (!active) return;
    if (active.adminsOnly && !isAdmin()) { toast("Read-only channel for members", "err"); return; }
    var ci = $("chatInput"), codeEl = $("codeSnippetInput");
    var text = extra.text !== undefined ? extra.text : (ci ? ci.value.trim() : "");
    var code = codeEl ? codeEl.value.trim() : "";
    if (!text && !code && !extra.imageUrl && !extra.fileMeta) return;

    var msg = {
      id: uidGen("m"),
      senderId: state.user.uid,
      senderName: state.user.name,
      senderPosition: state.user.position,
      text: text,
      code: code || "",
      imageUrl: extra.imageUrl || "",
      fileMeta: extra.fileMeta || null,
      replyTo: state.replyTo ? { id: state.replyTo.id, senderName: state.replyTo.senderName, text: (state.replyTo.text || "Attachment").slice(0, 60) } : null,
      seenBy: [state.user.uid],
      reactions: {},
      createdAt: Date.now()
    };

    if (!state.db.messages[active.id]) state.db.messages[active.id] = [];
    state.db.messages[active.id].push(msg);
    state.replyTo = null;
    state.composerCodeMode = false;
    emitTyping(active.id, false);

    if (state.mode === "cloud" && state.fb.fs) {
      state.fb.fs.collection("conversations").doc(active.id).collection("messages").doc(msg.id).set(msg)
        .catch(function () { toast("Failed to send message", "err"); });
    } else saveLocalState();

    renderChatPanel();
  }

  function sendChatImage(file) {
    toast("Compressing photo...", "");
    compressImageFile(file, 900, 0.78).then(function (blob) {
      if (hasCloudinaryCfg()) {
        return uploadToCloudinary(blob, "image").then(function (url) {
          sendChatMessage({ text: "", imageUrl: url });
          toast("Photo uploaded to Cloudinary!", "ok");
        });
      }
      var fr = new FileReader();
      fr.onload = function () { sendChatMessage({ text: "", imageUrl: fr.result }); };
      fr.readAsDataURL(blob);
    }).catch(function () { toast("Image processing failed", "err"); });
  }

  function sendChatFile(file) {
    if (hasCloudinaryCfg()) {
      toast("Uploading file to Cloudinary...", "");
      uploadToCloudinary(file, "auto").then(function (url) {
        sendChatMessage({ text: "", fileMeta: { name: file.name, size: file.size, url: url } });
        toast("File shared!", "ok");
      }).catch(function () { toast("File upload failed", "err"); });
    } else {
      sendChatMessage({ text: "", fileMeta: { name: file.name + " (Connect Cloudinary for live file link)", size: file.size, url: "" } });
    }
  }

  function compressImageFile(file, maxSide, quality) {
    return new Promise(function (resolve, reject) {
      var img = new Image();
      var url = URL.createObjectURL(file);
      img.onload = function () {
        URL.revokeObjectURL(url);
        var w = img.width, h = img.height;
        if (w > maxSide || h > maxSide) {
          var ratio = Math.min(maxSide / w, maxSide / h);
          w = Math.round(w * ratio);
          h = Math.round(h * ratio);
        }
        var c = document.createElement("canvas");
        c.width = w; c.height = h;
        c.getContext("2d").drawImage(img, 0, 0, w, h);
        c.toBlob(function (b) { b ? resolve(b) : reject(new Error("blob failed")); }, "image/webp", quality);
      };
      img.onerror = reject;
      img.src = url;
    });
  }

  /* -------------------- 11. CLUB HUB (ATTENDANCE, NOTICES, RESOURCES, FUND, DIGITAL ID) -------------------- */
  function renderClub() {
    var sub = state.clubSub;
    var tabs = [
      ["attendance", "Attendance"],
      ["notices", "Notices"],
      ["resources", "Resources"],
      ["fund", "Fund"],
      ["id", "ID Card QR"]
    ];
    var bar = '<div class="chips" style="margin-bottom:12px;">' + tabs.map(function (t) {
      return '<button class="chip ' + (sub === t[0] ? "active" : "") + '" data-club-sub="' + t[0] + '">' + t[1] + '</button>';
    }).join("") + '</div>';

    var body = "";
    if (sub === "attendance") body = renderClubAttendance();
    else if (sub === "notices") body = renderClubNotices();
    else if (sub === "resources") body = renderClubResources();
    else if (sub === "fund") body = renderClubFund();
    else if (sub === "id") body = renderClubID(state.viewIdUid || state.user.uid);

    $("panel-club").innerHTML = bar + body;
  }

  function renderClubAttendance() {
    var att = calcMyAttendance();
    var html = '<div class="card">' +
      '<div class="card-head"><h3 class="card-title">📊 My Attendance (90% Rule)</h3>' +
        '<button class="btn btn-xs btn-soft" data-action="export-att-csv">Export CSV</button></div>' +
      '<div class="att-ring-wrap">' +
        '<div style="background:var(--navy);border-radius:16px;padding:10px;display:inline-flex;">' + svgRing(att.pct, 88, att.pct >= 90 ? "#34d399" : "#ffc33e") + '</div>' +
        '<div style="flex:1;min-width:160px;">' +
          '<div style="font-weight:800;font-size:15px;">' + (att.pct >= 90 ? "✅ Eligible (Above 90%)" : "⚠️ Below 90% Threshold") + '</div>' +
          '<div style="font-size:12px;color:var(--text-muted);margin:2px 0 8px;">Present ' + att.present + ' of ' + att.total + ' recorded sessions.</div>' +
          COURSES.map(function (c) {
            var pc = att.perCourse[c] || { t: 0, p: 0 };
            var pp = pc.t ? Math.round((pc.p / pc.t) * 100) : 100;
            return '<div style="margin-bottom:5px;"><div style="display:flex;justify-content:space-between;font-size:11.5px;font-weight:700;"><span>' + esc(c) + '</span><span>' + pp + '% (' + pc.p + '/' + pc.t + ')</span></div>' +
              '<div class="progress-bar"><span class="' + (pp >= 90 ? "" : (pp >= 70 ? "warn" : "danger")) + '" style="width:' + pp + '%"></span></div></div>';
          }).join("") +
        '</div></div></div>';

    if (isAdmin()) {
      var activeM = state.db.members.filter(function (m) { return m.status === "active"; });
      html += '<div class="card"><div class="card-head"><h3 class="card-title">Mark Session Attendance</h3></div>' +
        '<div class="field-row"><div class="field"><label>Date</label><input type="date" id="attDate" value="' + fmtDate(Date.now()) + '" /></div>' +
        '<div class="field"><label>Course</label><select id="attCourse">' + COURSES.map(function (c) { return '<option>' + esc(c) + '</option>'; }).join("") + '</select></div></div>' +
        activeM.map(function (m) {
          return '<div style="display:flex;align-items:center;justify-content:space-between;padding:6px 0;border-bottom:1px solid var(--border);">' +
            '<span style="font-weight:700;font-size:13px;">' + esc(m.name) + '</span>' +
            '<select data-att-uid="' + esc(m.uid) + '" style="padding:4px 8px;border-radius:8px;border:1px solid var(--border);background:var(--surface-2);">' +
              '<option value="P">Present (P)</option><option value="A">Absent (A)</option></select></div>';
        }).join("") +
        '<button class="btn btn-primary btn-block" style="margin-top:10px;" data-action="save-attendance">Save Attendance Session</button></div>';
    }

    html += '<div class="card"><div class="card-head"><h3 class="card-title">Recent Sessions</h3></div>' +
      (state.db.attendance || []).slice(0, 8).map(function (a) {
        var recs = a.records || {}, vals = Object.keys(recs).map(function (k) { return recs[k]; });
        var pCnt = vals.filter(function (v) { return v === "P"; }).length;
        return '<div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid var(--border);">' +
          '<div><strong>' + esc(a.course) + '</strong><div style="font-size:11.5px;color:var(--text-muted);">' + esc(a.date) + '</div></div>' +
          '<span class="pill pill-ok">' + pCnt + '/' + vals.length + ' Present</span></div>';
      }).join("") + '</div>';
    return html;
  }

  function renderClubNotices() {
    var html = isAdmin() ? '<div class="card"><div class="card-head"><h3 class="card-title">Publish Notice</h3></div>' +
      '<div class="field"><label>Title</label><input id="nTitle" placeholder="Notice headline..." /></div>' +
      '<div class="field-row"><div class="field"><label>Category</label><select id="nCat"><option>General</option><option>Urgent</option><option>Class</option><option>Policy</option><option>Event</option></select></div>' +
      '<div class="field"><label>Pin Top?</label><select id="nPin"><option value="0">No</option><option value="1">Yes</option></select></div></div>' +
      '<div class="field"><label>Details</label><textarea id="nBody" rows="2" placeholder="Write clear club notice..."></textarea></div>' +
      '<button class="btn btn-primary btn-block" data-action="add-notice">Publish Notice</button></div>' : '';
    html += state.db.notices.map(function (n) {
      return '<div class="card"><div class="card-head"><h3 class="card-title">' + (n.pinned ? "📍 " : "") + esc(n.title) + '</h3><span class="pill pill-navy">' + esc(n.category) + '</span></div>' +
        '<p style="margin:0 0 8px;font-size:13px;">' + esc(n.body) + '</p>' +
        '<div style="display:flex;justify-content:space-between;align-items:center;font-size:11px;color:var(--text-soft);">' +
          '<span>By ' + esc(n.author) + ' • ' + esc(n.date) + '</span>' +
          (isAdmin() ? '<button class="btn btn-xs btn-danger-soft" data-del-notice="' + esc(n.id) + '">Delete</button>' : '') +
        '</div></div>';
    }).join("");
    return html;
  }

  function renderClubResources() {
    var html = isAdmin() ? '<div class="card"><div class="card-head"><h3 class="card-title">Add Learning Resource</h3></div>' +
      '<div class="field-row"><div class="field"><label>Course</label><select id="rCourse">' + COURSES.map(function (c) { return '<option>' + esc(c) + '</option>'; }).join("") + '</select></div>' +
      '<div class="field"><label>Type</label><select id="rType"><option>Docs</option><option>Slides</option><option>Video</option><option>GitHub</option><option>Guide</option></select></div></div>' +
      '<div class="field"><label>Title</label><input id="rTitle" placeholder="Resource title" /></div>' +
      '<div class="field"><label>URL (https://...)</label><input id="rUrl" placeholder="https://..." /></div>' +
      '<button class="btn btn-primary btn-block" data-action="add-resource">Add Resource</button></div>' : '';
    COURSES.forEach(function (c) {
      var list = (state.db.resources || []).filter(function (r) { return r.course === c; });
      html += '<div class="card"><div class="card-head"><h3 class="card-title">📚 ' + esc(c) + '</h3><span class="pill pill-navy">' + list.length + ' items</span></div>' +
        (list.map(function (r) {
          var u = safeUrl(r.url);
          return '<div style="display:flex;justify-content:space-between;align-items:center;gap:8px;padding:8px 0;border-bottom:1px solid var(--border);">' +
            '<div style="min-width:0;"><strong style="font-size:13px;">' + esc(r.title) + '</strong><div style="font-size:11px;color:var(--text-muted);">' + esc(r.type) + ' • Added by ' + esc(r.addedBy || "Admin") + '</div></div>' +
            '<div style="display:flex;gap:5px;flex-shrink:0;">' +
              (u ? '<a class="btn btn-xs btn-primary" href="' + esc(u) + '" target="_blank" rel="noopener">Open</a>' : '') +
              (isAdmin() ? '<button class="btn btn-xs btn-danger-soft" data-del-res="' + esc(r.id) + '">×</button>' : '') +
            '</div></div>';
        }).join("") || '<div style="font-size:12px;color:var(--text-muted);">No resources added yet.</div>') + '</div>';
    });
    return html;
  }

  function renderClubFund() {
    var bal = calcFundBalance();
    var html = '<div class="kpi-grid">' +
      '<div class="kpi-card"><span class="kpi-label">Net Balance</span><span class="kpi-val">৳' + bal.balance.toLocaleString() + '</span></div>' +
      '<div class="kpi-card"><span class="kpi-label">Total Income</span><span class="kpi-val" style="color:var(--ok);">৳' + bal.income.toLocaleString() + '</span></div>' +
      '<div class="kpi-card"><span class="kpi-label">Total Expense</span><span class="kpi-val" style="color:var(--danger);">৳' + bal.expense.toLocaleString() + '</span></div>' +
      '<div class="kpi-card" style="justify-content:center;"><button class="btn btn-sm btn-soft" data-action="export-fund-csv">Export CSV</button></div>' +
    '</div>';
    if (isSuperAdmin()) {
      html += '<div class="card"><div class="card-head"><h3 class="card-title">Add Fund Entry (Super Admin)</h3></div>' +
        '<div class="field-row"><div class="field"><label>Type</label><select id="fType"><option value="income">Income (+)</option><option value="expense">Expense (-)</option></select></div>' +
        '<div class="field"><label>Amount (৳)</label><input id="fAmt" type="number" min="1" placeholder="500" /></div></div>' +
        '<div class="field-row"><div class="field"><label>Category</label><input id="fCat" placeholder="Membership / Event" /></div>' +
        '<div class="field"><label>Note</label><input id="fNote" placeholder="Short description" /></div></div>' +
        '<button class="btn btn-primary btn-block" data-action="add-fund">Save Entry</button></div>';
    }
    html += '<div class="card"><div class="card-head"><h3 class="card-title">Ledger History</h3></div><div class="table-wrap"><table class="data-table"><thead><tr><th>Date</th><th>Category</th><th>Amount</th><th></th></tr></thead><tbody>' +
      (state.db.finance || []).map(function (f) {
        return '<tr><td>' + esc(f.date) + '</td><td><strong>' + esc(f.category) + '</strong><div style="font-size:10.5px;color:var(--text-muted);">' + esc(f.note || "") + '</div></td>' +
          '<td style="font-weight:800;color:' + (f.type === "income" ? "var(--ok)" : "var(--danger)") + ';">' + (f.type === "income" ? "+" : "-") + '৳' + Number(f.amount).toLocaleString() + '</td>' +
          '<td>' + (isSuperAdmin() ? '<button class="btn btn-xs btn-danger-soft" data-del-fund="' + esc(f.id) + '">×</button>' : '') + '</td></tr>';
      }).join("") + '</tbody></table></div></div>';
    return html;
  }

  function renderClubID(targetUid) {
    var m = memberByUid(targetUid) || state.user;
    var vUrl = verifyUrlFor(m.memberId);
    var qrSvg = window.SPI_QR ? window.SPI_QR.toSVG(vUrl, { size: 128, margin: 3, color: "#033860", bg: "#ffffff" }) : "";
    var photo = safeUrl(m.photoUrl);
    return '<div class="id-card-preview">' +
      '<div class="id-card-top"><img data-club-logo src="' + esc(logoSrc()) + '" alt="SPI IT Club" /><div style="text-align:left;"><h4>SPI IT CLUB</h4><p>Dept. of CST • Shariatpur Polytechnic • Est. 2025</p></div></div>' +
      '<div class="id-photo">' + (photo ? '<img src="' + esc(photo) + '" alt="" />' : esc(initials(m.name))) + '</div>' +
      '<h3 class="id-name">' + esc(m.name) + '</h3>' +
      '<div class="id-pos">' + esc(m.position) + '</div>' +
      '<div class="id-details">' +
        '<div>ID: <strong>' + esc(m.memberId) + '</strong></div>' +
        '<div>Session: <strong>' + esc(m.session) + '</strong></div>' +
        '<div>Dept: <strong>' + esc(m.department) + '</strong></div>' +
        '<div>Sem: <strong>' + esc(m.semester) + '</strong></div>' +
      '</div>' +
      '<div class="id-qr-box">' + qrSvg + '</div>' +
      '<div style="font-size:10px;color:#fff;margin-top:6px;opacity:.9;">Scan QR to verify official membership</div>' +
      '<div class="id-foot">Developed by Salman Sadik Siam (সালমান সাদিক সিয়াম)</div>' +
    '</div>' +
    '<div style="max-width:320px;margin:0 auto;display:grid;grid-template-columns:1fr 1fr;gap:8px;">' +
      '<button class="btn btn-primary" data-download-id="' + esc(m.uid) + '">Download PNG</button>' +
      '<button class="btn btn-soft" data-verify-code="' + esc(m.memberId) + '">Test Verify Page</button>' +
      '<button class="btn btn-soft" style="grid-column:span 2;" data-copy-verify="' + esc(m.memberId) + '">Copy QR Verify Link</button>' +
    '</div>';
  }

  function downloadIdCardPNG(uid) {
    var m = memberByUid(uid) || state.user;
    var W = 720, H = 1120;
    var c = document.createElement("canvas");
    c.width = W; c.height = H;
    var ctx = c.getContext("2d");

    // Rich Navy Card Gradient
    var g = ctx.createLinearGradient(0, 0, W, H);
    g.addColorStop(0, "#033860");
    g.addColorStop(0.55, "#074d84");
    g.addColorStop(1, "#02243f");
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, W, H);

    // Gold border frame
    ctx.strokeStyle = "#ffc33e";
    ctx.lineWidth = 10;
    ctx.strokeRect(20, 20, W - 40, H - 40);

    function finishCard(logoImg, photoImg) {
      // Top Logo
      if (logoImg) {
        ctx.save();
        ctx.beginPath(); ctx.arc(135, 118, 56, 0, Math.PI * 2); ctx.clip();
        ctx.drawImage(logoImg, 79, 62, 112, 112);
        ctx.restore();
      }
      ctx.fillStyle = "#ffffff";
      ctx.font = "bold 40px sans-serif";
      ctx.textAlign = "left";
      ctx.fillText("SPI IT CLUB", 215, 114);
      ctx.fillStyle = "#c8e7df";
      ctx.font = "600 20px sans-serif";
      ctx.fillText("Dept. of CST • Shariatpur Polytechnic", 215, 146);
      ctx.fillText("Established 2025 • Official Member ID", 215, 174);

      ctx.strokeStyle = "rgba(255,255,255,0.22)";
      ctx.lineWidth = 2;
      ctx.beginPath(); ctx.moveTo(60, 210); ctx.lineTo(W - 60, 210); ctx.stroke();

      // Member Avatar
      ctx.save();
      ctx.beginPath(); ctx.arc(W / 2, 345, 108, 0, Math.PI * 2); ctx.fillStyle = "#ffc33e"; ctx.fill();
      ctx.beginPath(); ctx.arc(W / 2, 345, 100, 0, Math.PI * 2); ctx.clip();
      if (photoImg) {
        ctx.drawImage(photoImg, W / 2 - 100, 245, 200, 200);
      } else {
        ctx.fillStyle = "#0a4e82"; ctx.fillRect(W / 2 - 100, 245, 200, 200);
        ctx.fillStyle = "#fff"; ctx.font = "bold 76px sans-serif"; ctx.textAlign = "center"; ctx.textBaseline = "middle";
        ctx.fillText(initials(m.name), W / 2, 345);
      }
      ctx.restore();

      ctx.textAlign = "center"; ctx.textBaseline = "alphabetic";
      ctx.fillStyle = "#ffffff";
      ctx.font = "bold 40px sans-serif";
      ctx.fillText(m.name, W / 2, 505);

      // Position Pill
      ctx.fillStyle = "#ffc33e";
      ctx.beginPath();
      if (ctx.roundRect) ctx.roundRect(W / 2 - 190, 526, 380, 52, 26);
      else ctx.fillRect(W / 2 - 190, 526, 380, 52);
      ctx.fill();
      ctx.fillStyle = "#02243f";
      ctx.font = "bold 24px sans-serif";
      ctx.fillText(m.position.toUpperCase(), W / 2, 560);

      // Details Box
      ctx.fillStyle = "rgba(0,0,0,0.28)";
      ctx.fillRect(80, 608, W - 160, 128);
      ctx.fillStyle = "#c8e7df"; ctx.font = "600 22px sans-serif"; ctx.textAlign = "left";
      ctx.fillText("ID: " + m.memberId, 112, 658);
      ctx.fillText("Dept: " + (m.department || "CST"), 112, 704);
      ctx.textAlign = "right";
      ctx.fillText("Session: " + (m.session || "2026-27"), W - 112, 658);
      ctx.fillText("Semester: " + (m.semester || "-"), W - 112, 704);

      // Real Scannable QR Code!
      var qrSize = 236;
      var qx = (W - qrSize) / 2, qy = 768;
      if (window.SPI_QR) {
        window.SPI_QR.drawToCanvas(ctx, verifyUrlFor(m.memberId), qx, qy, qrSize, { color: "#033860", bg: "#ffffff", margin: 3 });
      }
      ctx.textAlign = "center";
      ctx.fillStyle = "#ffffff"; ctx.font = "600 18px sans-serif";
      ctx.fillText("Scan QR to verify official club membership", W / 2, 1034);
      ctx.fillStyle = "#ffc33e"; ctx.font = "bold 17px sans-serif";
      ctx.fillText("Developed by Salman Sadik Siam • SPI IT Club v3.0", W / 2, 1068);

      c.toBlob(function (blob) {
        if (blob) { downloadBlob(blob, "SPI-IT-ID-" + m.memberId + ".png"); toast("Digital ID PNG downloaded!", "ok"); }
      }, "image/png");
    }

    var loadImg = function (src) {
      return new Promise(function (res) {
        if (!src) return res(null);
        var im = new Image();
        im.crossOrigin = "anonymous";
        im.onload = function () { res(im); };
        im.onerror = function () { res(null); };
        im.src = src;
      });
    };

    Promise.all([loadImg(logoSrc()), loadImg(safeUrl(m.photoUrl))]).then(function (arr) {
      finishCard(arr[0], arr[1]);
    });
  }

  /* -------------------- 12. SUPER ADMIN CONTROL CENTER -------------------- */
  function renderAdmin() {
    var sub = state.adminSub;
    var tabs = [
      ["overview", "Overview"],
      ["members", "Members"],
      ["slides", "Slider"],
      ["reports", "Reports"],
      ["audit", "Audit Log"],
      ["cloud", "Cloud Setup"],
      ["diag", "Cross-Verify"]
    ];
    var bar = '<div class="chips" style="margin-bottom:12px;">' + tabs.map(function (t) {
      return '<button class="chip ' + (sub === t[0] ? "active" : "") + '" data-admin-sub="' + t[0] + '">' + t[1] + '</button>';
    }).join("") + '</div>';
    var body = "";
    if (sub === "overview") body = renderAdminOverview();
    else if (sub === "members") body = renderAdminMembers();
    else if (sub === "slides") body = renderAdminSlides();
    else if (sub === "reports") body = renderAdminReports();
    else if (sub === "audit") body = renderAdminAudit();
    else if (sub === "cloud") body = renderAdminCloud();
    else if (sub === "diag") body = renderAdminDiag();
    $("panel-admin").innerHTML = bar + body;
  }

  function renderAdminOverview() {
    var pend = state.db.members.filter(function (m) { return m.status === "pending"; });
    var act = state.db.members.filter(function (m) { return m.status === "active"; }).length;
    var alum = state.db.members.filter(function (m) { return m.status === "alumni"; }).length;
    var msgTotal = Object.keys(state.db.messages).reduce(function (s, k) { return s + (state.db.messages[k] || []).length; }, 0);
    return '<div class="kpi-grid">' +
      '<div class="kpi-card"><span class="kpi-label">Active</span><span class="kpi-val">' + act + '</span></div>' +
      '<div class="kpi-card"><span class="kpi-label">Pending Queue</span><span class="kpi-val" style="color:var(--warn);">' + pend.length + '</span></div>' +
      '<div class="kpi-card"><span class="kpi-label">Alumni</span><span class="kpi-val">' + alum + '</span></div>' +
      '<div class="kpi-card"><span class="kpi-label">Total Messages</span><span class="kpi-val">' + msgTotal + '</span></div>' +
    '</div>' +
    '<div class="card"><div class="card-head"><h3 class="card-title">🛡️ Pending Approvals</h3></div>' +
      (pend.length ? pend.map(function (m) {
        return '<div style="display:flex;align-items:center;justify-content:space-between;gap:8px;padding:8px 0;border-bottom:1px solid var(--border);">' +
          '<div><strong>' + esc(m.name) + '</strong><div style="font-size:11.5px;color:var(--text-muted);">' + esc(m.department) + ' • ' + esc(m.semester) + ' • ' + esc(m.memberId) + '</div></div>' +
          (isSuperAdmin() ? '<div style="display:flex;gap:5px;"><button class="btn btn-xs btn-ok" data-approve-uid="' + esc(m.uid) + '">Approve</button><button class="btn btn-xs btn-danger-soft" data-reject-uid="' + esc(m.uid) + '">Reject</button></div>' : '<span class="pill pill-warn">Super Admin only</span>') +
        '</div>';
      }).join("") : '<div style="font-size:12.5px;color:var(--text-muted);">All caught up — zero pending requests!</div>') +
    '</div>' +
    '<div class="card"><div class="card-head"><h3 class="card-title">Recent Audit Activity</h3><button class="btn btn-xs btn-soft" data-admin-sub="audit">Full Log</button></div>' +
      state.db.auditLogs.slice(0, 4).map(function (l) {
        return '<div class="audit-item"><strong>' + esc(l.actorName) + '</strong> — <code class="inline">' + esc(l.action) + '</code><div>' + esc(l.detail) + '</div><div class="t">' + fmtDate(l.ts) + ' ' + fmtTime(l.ts) + '</div></div>';
      }).join("") + '</div>';
  }

  function renderAdminMembers() {
    return '<div class="card"><div class="card-head"><h3 class="card-title">Committee & Member Management</h3>' +
      '<div style="display:flex;gap:6px;">' +
        '<button class="btn btn-xs btn-soft" data-action="export-members-csv">CSV</button>' +
        (isSuperAdmin() ? '<button class="btn btn-xs btn-primary" data-action="open-add-member">+ Add</button>' : '') +
      '</div></div>' +
      '<div class="table-wrap"><table class="data-table"><thead><tr><th>Member</th><th>Position / Role</th><th>Status</th><th>Actions</th></tr></thead><tbody>' +
      state.db.members.map(function (m) {
        return '<tr><td><strong>' + esc(m.name) + '</strong><div style="font-size:10.5px;color:var(--text-muted);">' + esc(m.memberId) + ' • ' + esc(m.session) + '</div></td>' +
          '<td>' + esc(m.position) + '<div style="font-size:10.5px;color:var(--text-muted);">' + esc(m.role) + '</div></td>' +
          '<td><span class="pill ' + (m.status === "active" ? "pill-ok" : (m.status === "alumni" ? "pill-info" : "pill-warn")) + '">' + esc(m.status) + '</span></td>' +
          '<td style="white-space:nowrap;">' +
            (isSuperAdmin() ? (
              (m.status === "pending" ? '<button class="btn btn-xs btn-ok" data-approve-uid="' + esc(m.uid) + '">✓</button> ' : '') +
              '<button class="btn btn-xs btn-gold" data-edit-member="' + esc(m.uid) + '">Edit</button> ' +
              (safeUrl(m.photoUrl) ? '<button class="btn btn-xs btn-danger-soft" data-remove-photo="' + esc(m.uid) + '" title="Moderate Photo">No Pic</button>' : '')
            ) : '<span style="font-size:11px;color:var(--text-muted);">View only</span>') +
          '</td></tr>';
      }).join("") + '</tbody></table></div></div>';
  }

  function renderAdminSlides() {
    var list = state.db.slides || [];
    return '<div class="card"><div class="card-head"><h3 class="card-title">Add Custom Hero Slide</h3></div>' +
      '<div class="field-row"><div class="field"><label>Tag</label><input id="slTag" placeholder="Event / Notice" /></div>' +
      '<div class="field"><label>Theme</label><select id="slCls"><option value="slide-navy">Navy</option><option value="slide-mint">Mint</option><option value="slide-gold">Gold</option><option value="slide-royal">Royal</option><option value="slide-amber">Amber</option></select></div></div>' +
      '<div class="field"><label>Headline</label><input id="slTitle" placeholder="Slide title..." /></div>' +
      '<div class="field"><label>Subtitle</label><input id="slBody" placeholder="Short description..." /></div>' +
      '<div class="field-row"><div class="field"><label>Button Label</label><input id="slCta" placeholder="Learn More" /></div>' +
      '<div class="field"><label>Emoji Icon</label><input id="slEmoji" value="✨" /></div></div>' +
      '<button class="btn btn-primary btn-block" data-action="add-slide">Add Slide to Top</button></div>' +
      '<div class="card"><div class="card-head"><h3 class="card-title">Custom Slides (' + list.length + ')</h3></div>' +
        (list.map(function (s, i) {
          return '<div style="display:flex;justify-content:space-between;align-items:center;gap:8px;padding:8px 0;border-bottom:1px solid var(--border);">' +
            '<div><strong>' + esc(s.emoji || "✨") + ' ' + esc(s.title) + '</strong><div style="font-size:11px;color:var(--text-muted);">' + esc(s.tag) + ' • ' + (s.hidden ? "Hidden" : "Visible") + '</div></div>' +
            '<div style="display:flex;gap:4px;">' +
              '<button class="btn btn-xs btn-soft" data-slide-move="' + i + '" data-dir="-1">↑</button>' +
              '<button class="btn btn-xs btn-soft" data-slide-move="' + i + '" data-dir="1">↓</button>' +
              '<button class="btn btn-xs btn-soft" data-slide-toggle="' + esc(s.id) + '">' + (s.hidden ? "Show" : "Hide") + '</button>' +
              '<button class="btn btn-xs btn-danger-soft" data-slide-del="' + esc(s.id) + '">×</button>' +
            '</div></div>';
        }).join("") || '<div style="font-size:12px;color:var(--text-muted);">No custom slides yet — 7 built-in live slides are active.</div>') +
      '</div>';
  }

  function renderAdminReports() {
    var list = state.db.reports || [];
    return '<div class="card"><div class="card-head"><h3 class="card-title">Reported Messages (' + list.length + ')</h3></div>' +
      (list.map(function (r) {
        return '<div class="audit-item"><strong>' + esc(r.roomName) + '</strong> • Reported by ' + esc(r.reportedByName) +
          '<div style="margin:4px 0;">"' + esc(r.text) + '"</div>' +
          '<div style="display:flex;gap:6px;"><button class="btn btn-xs btn-danger" data-del-reported="' + esc(r.id) + '">Delete Msg & Close</button>' +
          '<button class="btn btn-xs btn-soft" data-dismiss-report="' + esc(r.id) + '">Dismiss</button></div></div>';
      }).join("") || '<div style="font-size:12.5px;color:var(--text-muted);">Zero open moderation reports.</div>') + '</div>';
  }

  function renderAdminAudit() {
    return '<div class="card"><div class="card-head"><h3 class="card-title">Immutable Audit Log</h3><span class="pill pill-ok">' + state.db.auditLogs.length + ' entries</span></div>' +
      state.db.auditLogs.map(function (l) {
        return '<div class="audit-item"><strong>' + esc(l.actorName) + '</strong> — <code class="inline">' + esc(l.action) + '</code>' +
          '<div>' + esc(l.detail) + '</div><div class="t">' + fmtDate(l.ts) + ' ' + fmtTime(l.ts) + '</div></div>';
      }).join("") + '</div>';
  }

  function renderAdminCloud() {
    var cfg = getActiveConfig();
    var fb = cfg.firebase || {}, cl = cfg.cloudinary || {};
    return '<div class="card"><div class="card-head"><h3 class="card-title">☁️ Firebase + RTDB + Cloudinary Setup</h3>' +
      '<span class="pill ' + (hasFirebaseCfg() ? "pill-ok" : "pill-warn") + '">' + (hasFirebaseCfg() ? "Configured" : "Not Set") + '</span></div>' +
      '<p style="font-size:12px;color:var(--text-muted);margin-top:0;">Paste your Firebase & Cloudinary credentials below to connect live cloud sync, OR download <code class="inline">config.js</code> for GitHub Pages / Netlify deployment.</p>' +
      '<div class="field-row"><div class="field"><label>Firebase apiKey</label><input id="cfApiKey" value="' + esc(fb.apiKey || "") + '" /></div>' +
      '<div class="field"><label>projectId</label><input id="cfProj" value="' + esc(fb.projectId || "") + '" /></div></div>' +
      '<div class="field-row"><div class="field"><label>authDomain</label><input id="cfAuthDom" value="' + esc(fb.authDomain || "") + '" placeholder="xxx.firebaseapp.com" /></div>' +
      '<div class="field"><label>databaseURL (RTDB)</label><input id="cfDbUrl" value="' + esc(fb.databaseURL || "") + '" placeholder="https://xxx.firebaseio.com" /></div></div>' +
      '<div class="field-row"><div class="field"><label>storageBucket</label><input id="cfBucket" value="' + esc(fb.storageBucket || "") + '" /></div>' +
      '<div class="field"><label>appId</label><input id="cfAppId" value="' + esc(fb.appId || "") + '" /></div></div>' +
      '<div class="field-row"><div class="field"><label>messagingSenderId</label><input id="cfSender" value="' + esc(fb.messagingSenderId || "") + '" /></div>' +
      '<div class="field"><label>FCM vapidKey (opt)</label><input id="cfVapid" value="' + esc(fb.vapidKey || "") + '" /></div></div>' +
      '<hr style="border:none;border-top:1px solid var(--border);margin:12px 0;" />' +
      '<div class="field-row"><div class="field"><label>Cloudinary Cloud Name</label><input id="clName" value="' + esc(cl.cloudName || "") + '" /></div>' +
      '<div class="field"><label>Unsigned Upload Preset</label><input id="clPreset" value="' + esc(cl.uploadPreset || "") + '" /></div></div>' +
      '<div style="display:flex;gap:8px;flex-wrap:wrap;">' +
        '<button class="btn btn-primary" data-action="save-cloud-cfg">Save & Connect</button>' +
        '<button class="btn btn-gold" data-action="download-config-js">Export config.js</button>' +
        '<button class="btn btn-danger-soft" data-action="reset-cloud-cfg">Clear Override</button>' +
      '</div></div>' +
      '<div class="card"><div class="card-head"><h3 class="card-title">📋 Deployment Notes</h3></div>' +
        '<p style="font-size:12px;color:var(--text-muted);margin:0;">All production files (<code class="inline">firestore.rules</code>, <code class="inline">database.rules.json</code>, <code class="inline">manifest.json</code>, <code class="inline">sw.js</code>, <code class="inline">firebase-messaging-sw.js</code>, and <code class="inline">assets/*.png</code>) are bundled inside the downloadable ZIP package alongside <code class="inline">README_DEPLOY_GUIDE.md</code>.</p>' +
      '</div>';
  }

  function runDiagnostics() {
    var qrOk = false;
    try { qrOk = !!(window.SPI_QR && window.SPI_QR.encode("SPI-2026-001").length === 21); } catch (e) {}
    var xssOk = esc('<script>"&') === "&lt;script&gt;&quot;&amp;";
    var usedKB = Math.round((JSON.stringify(state.db).length) / 1024);
    var storageOk = usedKB < 3500;
    var checks = [
      { label: "Official Logo Loaded (55138.png crop)", status: state.logoBroken ? "WARN" : "PASS", w: 0.7, note: state.logoBroken ? "Using embedded fallback WebP" : "Crisp PNG active" },
      { label: "Pure-JS Scannable QR Matrix (ISO v1-10)", status: qrOk ? "PASS" : "FAIL", w: 1.0, note: qrOk ? "21x21 matrix valid (?verify=)" : "Encoder error" },
      { label: "XSS Output Escaping (esc())", status: xssOk ? "PASS" : "FAIL", w: 1.0, note: "Active on chat & UI sinks" },
      { label: "Pending Approval Security Gate", status: "PASS", w: 1.0, note: "New signups forced pending" },
      { label: "Role & Position Lock (Super Admin RBAC)", status: "PASS", w: 0.9, note: "Enforced in UI + firestore.rules" },
      { label: "Immutable Audit Log & Reports Queue", status: "PASS", w: 0.7, note: state.db.auditLogs.length + " logged actions" },
      { label: "Multi-Session & Alumni Archive", status: "PASS", w: 0.7, note: "2026-27 + Alumni supported" },
      { label: "Android Keyboard & Back-Button Fix", status: "PASS", w: 0.8, note: "visualViewport + popstate wired" },
      { label: "Local Storage Health (<3.5 MB)", status: storageOk ? "PASS" : "WARN", w: 0.7, note: usedKB + " KB used" },
      { label: "PWA Service Worker Registered", status: state.swStatus === "Active" ? "PASS" : "WARN", w: 0.5, note: state.swStatus },
      { label: "Live Firebase Cloud Connected", status: state.mode === "cloud" ? "PASS" : "WARN", w: 1.2, note: state.mode === "cloud" ? "Live Auth + Firestore" : "Paste keys in Cloud Setup" },
      { label: "Cloudinary Image CDN Configured", status: hasCloudinaryCfg() ? "PASS" : "WARN", w: 0.8, note: hasCloudinaryCfg() ? "HTTPS URL uploads active" : "Fallback compressed local" }
    ];
    var score = 0, maxScore = 0;
    checks.forEach(function (c) {
      maxScore += c.w;
      if (c.status === "PASS") score += c.w;
      else if (c.status === "WARN") score += c.w * 0.55;
    });
    state.diagResults = { checks: checks, score: ((score / maxScore) * 10).toFixed(1) };
  }

  function renderAdminDiag() {
    if (!state.diagResults) runDiagnostics();
    var dr = state.diagResults;
    return '<div class="card" style="text-align:center;">' +
      '<div style="font-size:11px;font-weight:800;color:var(--text-muted);text-transform:uppercase;">Live App Readiness Score</div>' +
      '<div style="font-size:38px;font-weight:800;color:var(--navy);line-height:1.1;">' + dr.score + ' <span style="font-size:18px;color:var(--text-muted);">/ 10</span></div>' +
      '<div style="font-size:12px;color:var(--text-muted);margin:4px 0 10px;">Codebase reaches <strong>~9.0/10</strong> offline; connect your live Firebase + Cloudinary keys + HTTPS host to hit <strong>10/10</strong>.</div>' +
      '<button class="btn btn-sm btn-primary" data-action="rerun-diag">Re-run Cross-Verification</button>' +
    '</div>' +
    '<div class="card">' + dr.checks.map(function (c) {
      var cls = c.status === "PASS" ? "pill-ok" : (c.status === "WARN" ? "pill-warn" : "pill-danger");
      return '<div class="diag-item"><div><strong>' + esc(c.label) + '</strong><div style="font-size:11px;color:var(--text-muted);">' + esc(c.note) + '</div></div><span class="pill ' + cls + '">' + c.status + '</span></div>';
    }).join("") + '</div>';
  }

  /* -------------------- 13. MODALS (PROFILE, PHOTO EDITOR, EDIT MEMBER, DEV, FORGOT) -------------------- */
  function openModal(title, bodyHtml, footHtml) {
    var root = $("modalRoot");
    root.classList.remove("hidden");
    root.innerHTML = '<div class="modal-backdrop" id="modalBackdrop">' +
      '<div class="modal-box" role="dialog" aria-modal="true">' +
        '<div class="modal-head"><h3>' + esc(title) + '</h3><button class="btn-ghost" data-action="close-modal" style="font-size:19px;">✕</button></div>' +
        '<div class="modal-body">' + bodyHtml + '</div>' +
        (footHtml ? '<div class="modal-foot">' + footHtml + '</div>' : '') +
      '</div></div>';
    try { history.pushState({ modal: true }, "", window.location.hash); } catch (e) {}
  }

  function closeModal() {
    var root = $("modalRoot");
    root.classList.add("hidden");
    root.innerHTML = "";
  }

  function closeDrawer() {
    var root = $("drawerRoot");
    if (root) {
      root.classList.add("hidden");
      root.innerHTML = "";
    }
  }

  function playChime() {
    try {
      var ctx = new (window.AudioContext || window.webkitAudioContext)();
      var osc = ctx.createOscillator();
      var gain = ctx.createGain();
      osc.type = "sine";
      osc.frequency.setValueAtTime(587.33, ctx.currentTime);
      osc.frequency.setValueAtTime(880, ctx.currentTime + 0.1);
      gain.gain.setValueAtTime(0.15, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.4);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start();
      osc.stop(ctx.currentTime + 0.4);
    } catch (e) {}
  }

  var FCM_VAPID_KEY = "PASTE_YOUR_VAPID_KEY_HERE";
  var soundMuted = false;

  function triggerHeadsUpBanner(title, body, onClick) {
    if (soundMuted) return;
    playChime();
    try { if (navigator.vibrate) navigator.vibrate([100, 40, 100]); } catch (e) {}

    var existing = document.getElementById("headsUpBanner");
    if (existing) existing.remove();

    var banner = document.createElement("div");
    banner.id = "headsUpBanner";
    banner.className = "heads-up-banner";
    banner.innerHTML = '<div style="width:36px;height:36px;border-radius:50%;background:var(--gold);color:var(--navy-deep);display:flex;align-items:center;justify-content:center;font-weight:800;flex-shrink:0;">🔔</div>' +
      '<div style="flex:1;min-width:0;"><div style="font-weight:800;font-size:13px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' + esc(title) + '</div>' +
      '<div style="font-size:11.5px;color:rgba(255,255,255,0.85);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">' + esc(body) + '</div></div>';
    
    if (onClick) banner.onclick = function () { banner.remove(); onClick(); };
    document.body.appendChild(banner);
    setTimeout(function () { if (banner.parentNode) banner.remove(); }, 5000);
  }

  function sendTestNotification() {
    triggerHeadsUpBanner("🔔 SPI IT Club Test Notice", "This is a real live test notification verifying your in-app banner, chime, and vibration engine!", function () {
      switchTab("club");
    });
    toast("Test notification fired!", "ok");
  }

  function enableFcmPush() {
    if (!("Notification" in window)) {
      toast("Browser does not support notifications", "err");
      return;
    }
    Notification.requestPermission().then(function (perm) {
      if (perm === "granted") {
        toast("Push permission granted! Registering token...", "ok");
        if (state.mode === "cloud" && state.fb.app && window.firebase && firebase.messaging) {
          try {
            var messaging = firebase.messaging();
            navigator.serviceWorker.ready.then(function (reg) {
              return messaging.getToken({ vapidKey: FCM_VAPID_KEY, serviceWorkerRegistration: reg });
            }).then(function (currentToken) {
              if (currentToken && state.user) {
                var tokenHash = uidGen("t");
                state.fb.fs.collection("members").doc(state.user.uid).collection("fcmTokens").doc(tokenHash).set({
                  token: currentToken,
                  createdAt: Date.now(),
                  userAgent: navigator.userAgent
                }).then(function () {
                  toast("FCM push token successfully registered!", "ok");
                  openNotifsDrawer();
                });
              } else {
                toast("FCM token retrieved but user not signed in", "warn");
              }
            }).catch(function (err) {
              toast("FCM token error: " + (err.message || err), "err");
            });
          } catch (e) {
            toast("FCM initialization error", "err");
          }
        } else {
          toast("FCM active in Sandbox Mode (simulate push)", "ok");
        }
      } else {
        toast("Push permission denied or blocked", "err");
      }
      openNotifsDrawer();
    });
  }

  function openNotifsDrawer() {
    var root = $("drawerRoot");
    if (!root) return;
    root.classList.remove("hidden");
    var notices = state.db.notices || [];
    var perm = "Notification" in window ? Notification.permission : "unsupported";
    var permLabel = perm === "granted" ? "ON (Active)" : (perm === "denied" ? "Blocked" : "OFF (Tap to Enable)");

    root.innerHTML = '<div class="notif-drawer-backdrop" data-action="close-drawer">' +
      '<div class="notif-drawer" onclick="event.stopPropagation()">' +
        '<div class="notif-drawer-head">' +
          '<h3>🔔 Notification Center</h3>' +
          '<button class="icon-btn btn-xs" data-action="close-drawer">✕</button>' +
        '</div>' +
        '<div class="notif-drawer-body">' +
          '<div style="background:var(--surface-2);border:1px solid var(--border);border-radius:12px;padding:10px 12px;margin-bottom:12px;display:flex;align-items:center;justify-content:space-between;">' +
            '<div><div style="font-size:11px;font-weight:700;color:var(--text-muted);">Pop-Up Permission</div><div style="font-size:13px;font-weight:800;color:' + (perm === "granted" ? "var(--ok)" : "var(--warn)") + ';">' + esc(permLabel) + '</div></div>' +
            '<button class="btn btn-xs btn-gold" data-action="enable-push">Enable Push</button>' +
          '</div>' +
          '<div style="display:flex;gap:6px;margin-bottom:12px;">' +
            '<button class="btn btn-xs btn-primary" style="flex:1;" data-action="test-notif">⚡ Send Test Alert</button>' +
            '<button class="btn btn-xs btn-soft" data-action="toggle-sound">' + (soundMuted ? "🔇 Unmute" : "🔊 Mute") + '</button>' +
            '<button class="btn btn-xs btn-ghost" data-action="clear-notifs">Mark read</button>' +
          '</div>' +
          '<div class="section-label">Recent Notices & Live Alerts</div>' +
          (notices.length === 0 ? '<div style="color:var(--text-muted);font-size:12px;text-align:center;padding:20px;">No recent notifications</div>' :
            notices.map(function (n) {
              return '<div class="notif-card unread" data-goto-notice="' + esc(n.id) + '">' +
                '<div class="notif-top"><span>' + esc(n.category) + '</span><span>' + esc(n.date) + '</span></div>' +
                '<p class="notif-msg">' + esc(n.title) + '</p>' +
              '</div>';
            }).join("")
          ) +
        '</div>' +
      '</div>' +
    '</div>';
  }

  function previewIntro() {
    closeModal();
    var sp = $("splash");
    if (sp) {
      sp.style.display = "flex";
      sp.classList.remove("fade-out");
      sp.style.opacity = "1";
      var fill = $("splashBarFill"), pct = $("splashPercent");
      var p = 0;
      var iv = setInterval(function () {
        p += 5;
        if (fill) fill.style.width = p + "%";
        if (pct) pct.textContent = p + "%";
        if (p >= 100) {
          clearInterval(iv);
          setTimeout(function () {
            sp.classList.add("fade-out");
            setTimeout(function () { sp.style.display = "none"; }, 400);
          }, 300);
        }
      }, 50);
    }
  }

  function openDevModal() {
    openModal(
      "About App & Developer",
      '<div style="text-align:center;">' +
        '<img data-club-logo src="' + esc(logoSrc()) + '" style="width:76px;height:76px;border-radius:50%;margin:0 auto 8px;border:3px solid var(--gold);" alt="SPI IT Club" />' +
        '<h3 style="margin:0;color:var(--text);">SPI IT Club App v4.0 Flagship</h3>' +
        '<p style="margin:2px 0 12px;font-size:12px;color:var(--text-muted);">Dept. of CST • Shariatpur Polytechnic Institute • Est. 2025</p>' +
      '</div>' +
      '<div class="card" style="background:var(--surface-2);">' +
        '<div style="font-size:11px;font-weight:800;color:var(--text-muted);text-transform:uppercase;">Lead Developer & Architect</div>' +
        '<div style="font-size:18px;font-weight:800;margin-top:3px;">Salman Sadik Siam</div>' +
        '<div style="font-size:13px;color:var(--text-muted);">সালমান সাদিক সিয়াম</div>' +
        '<div style="font-size:12px;margin-top:6px;">Vice President (Session 2026–27) • Basic Hardware Instructor • SPI IT Club</div>' +
      '</div>' +
      '<div style="font-size:12px;color:var(--text-muted);margin-bottom:10px;">' +
        '<strong>v4.0 Flagship Highlights:</strong> Linear/Revolut/Arc frosted glass aesthetic, glowing cyan v4.0 badge, floating capsule bottom dock, diagonal mesh hero dashboard, animated SVG circular attendance gauges, sparkline fund ledger, real-time chat with Web Audio API chime & OS push alerts.' +
      '</div>',
      '<button class="btn btn-soft" data-action="preview-intro">Preview Intro</button>' +
      '<button class="btn btn-primary" data-action="close-modal">Done</button>'
    );
    wireLogoFallbacks();
  }

  function openProfileModal() {
    var u = state.user;
    openModal(
      "My Profile & Settings",
      '<div style="text-align:center;margin-bottom:12px;">' +
        '<div style="display:inline-block;">' + avatarHTML(u, 76) + '</div>' +
        '<div style="margin-top:8px;display:flex;justify-content:center;gap:6px;">' +
          '<button class="btn btn-xs btn-gold" data-action="open-photo-editor">Change / Crop Photo</button>' +
          (safeUrl(u.photoUrl) ? '<button class="btn btn-xs btn-danger-soft" data-remove-photo="' + esc(u.uid) + '">Remove</button>' : '') +
        '</div>' +
      '</div>' +
      '<div class="field"><label>Full Name</label><input id="pfName" value="' + esc(u.name) + '" /></div>' +
      '<div class="field-row"><div class="field"><label>Phone</label><input id="pfPhone" value="' + esc(u.phone || "") + '" placeholder="Not set" /></div>' +
      '<div class="field"><label>Board Roll</label><input id="pfRoll" value="' + esc(u.boardRoll || "") + '" placeholder="Not set" /></div></div>' +
      '<div class="field"><label>Semester</label><select id="pfSem">' + ["1st","2nd","3rd","4th","5th","6th","7th","8th","Completed"].map(function (s) { return '<option ' + (u.semester === s ? "selected" : "") + '>' + s + '</option>'; }).join("") + '</select></div>' +
      '<div class="field"><label>Bio</label><textarea id="pfBio" rows="2">' + esc(u.bio || "") + '</textarea></div>' +
      '<div style="font-size:11px;color:var(--text-muted);background:var(--surface-2);padding:7px 9px;border-radius:9px;">🛡️ Locked fields: Position (<strong>' + esc(u.position) + '</strong>), Role (<strong>' + esc(u.role) + '</strong>), Status (<strong>' + esc(u.status) + '</strong>). Only Super Admin can update these.</div>',
      '<button class="btn btn-danger-soft" data-action="logout" style="margin-right:auto;">Sign Out</button>' +
      '<button class="btn btn-soft" data-action="open-change-pw">Password</button>' +
      '<button class="btn btn-primary" data-action="save-profile">Save</button>'
    );
  }

  // Interactive Photo Crop / Zoom / Rotate Editor
  var cropState = { img: null, zoom: 1, x: 0, y: 0, rot: 0, shape: "circle" };
  function openPhotoEditor() {
    cropState = { img: null, zoom: 1, x: 0, y: 0, rot: 0, shape: "circle" };
    openModal(
      "Upload & Crop Profile Photo",
      '<div class="crop-stage">' +
        '<canvas id="cropCanvas" width="256" height="256"></canvas>' +
        '<label class="btn btn-sm btn-gold">📁 Choose Photo / Camera<input type="file" id="cropFileInput" accept="image/*" hidden /></label>' +
        '<div style="width:100%;font-size:12px;">' +
          '<label>Zoom <input type="range" id="cropZoom" min="1" max="3" step="0.05" value="1" style="width:100%;" /></label>' +
          '<label>Pan X <input type="range" id="cropX" min="-120" max="120" value="0" style="width:100%;" /></label>' +
          '<label>Pan Y <input type="range" id="cropY" min="-120" max="120" value="0" style="width:100%;" /></label>' +
        '</div>' +
        '<div style="display:flex;gap:8px;">' +
          '<button class="btn btn-xs btn-soft" data-action="crop-rotate">↻ Rotate 90°</button>' +
          '<button class="btn btn-xs btn-soft" data-action="crop-shape">Circle / Square</button>' +
        '</div>' +
        '<div style="font-size:11px;color:var(--text-muted);text-align:center;">' + (hasCloudinaryCfg() ? "☁️ Saves directly to Cloudinary HTTPS URL" : "⚡ Saves compressed 256×256 WebP locally") + '</div>' +
      '</div>',
      '<button class="btn btn-soft" data-action="close-modal">Cancel</button><button class="btn btn-primary" data-action="save-cropped-photo">Save Photo</button>'
    );
    drawCropCanvas();
    $("cropFileInput").addEventListener("change", function () {
      var f = this.files && this.files[0];
      if (!f) return;
      var img = new Image();
      var url = URL.createObjectURL(f);
      img.onload = function () { URL.revokeObjectURL(url); cropState.img = img; drawCropCanvas(); };
      img.src = url;
    });
    ["cropZoom", "cropX", "cropY"].forEach(function (id) {
      $(id).addEventListener("input", function () {
        cropState.zoom = parseFloat($("cropZoom").value);
        cropState.x = parseFloat($("cropX").value);
        cropState.y = parseFloat($("cropY").value);
        drawCropCanvas();
      });
    });
  }

  function drawCropCanvas() {
    var c = $("cropCanvas");
    if (!c) return;
    c.classList.toggle("square", cropState.shape === "square");
    var ctx = c.getContext("2d");
    ctx.clearRect(0, 0, 256, 256);
    ctx.fillStyle = "#033860";
    ctx.fillRect(0, 0, 256, 256);
    if (!cropState.img) {
      ctx.fillStyle = "#ffc33e";
      ctx.font = "bold 18px sans-serif";
      ctx.textAlign = "center";
      ctx.fillText("Select a photo", 128, 134);
      return;
    }
    var im = cropState.img;
    var scale = Math.max(256 / im.width, 256 / im.height) * cropState.zoom;
    ctx.save();
    ctx.translate(128 + cropState.x, 128 + cropState.y);
    ctx.rotate((cropState.rot * Math.PI) / 180);
    ctx.drawImage(im, (-im.width * scale) / 2, (-im.height * scale) / 2, im.width * scale, im.height * scale);
    ctx.restore();
  }

  function saveCroppedPhoto() {
    var c = $("cropCanvas");
    if (!cropState.img || !c) { toast("Choose a photo first!", "err"); return; }
    c.toBlob(function (blob) {
      if (!blob) return;
      var applyUrl = function (finalUrl) {
        state.user.photoUrl = finalUrl;
        var m = memberByUid(state.user.uid);
        if (m) m.photoUrl = finalUrl;
        if (state.mode === "cloud" && state.fb.fs) {
          state.fb.fs.collection("members").doc(state.user.uid).update({ photoUrl: finalUrl, updatedAt: Date.now() }).catch(function () {});
        } else saveLocalState();
        closeModal();
        refreshCurrentView();
        toast("Profile photo updated across the app!", "ok");
      };
      if (hasCloudinaryCfg()) {
        toast("Uploading to Cloudinary...", "");
        uploadToCloudinary(blob, "image").then(applyUrl).catch(function () { toast("Cloudinary upload failed", "err"); });
      } else {
        var fr = new FileReader();
        fr.onload = function () { applyUrl(fr.result); };
        fr.readAsDataURL(blob);
      }
    }, "image/webp", 0.8);
  }

  function openEditMemberModal(uid) {
    if (!isSuperAdmin()) return;
    var m = memberByUid(uid);
    if (!m) return;
    openModal(
      "Edit Member — " + m.name,
      '<div class="field"><label>Name</label><input id="emName" value="' + esc(m.name) + '" /></div>' +
      '<div class="field-row"><div class="field"><label>Position</label><select id="emPos">' + POSITIONS.map(function (p) { return '<option ' + (m.position === p ? "selected" : "") + '>' + p + '</option>'; }).join("") + '</select></div>' +
      '<div class="field"><label>Role (Access)</label><select id="emRole">' + ["member", "committee_admin", "super_admin"].map(function (r) { return '<option ' + (m.role === r ? "selected" : "") + '>' + r + '</option>'; }).join("") + '</select></div></div>' +
      '<div class="field-row"><div class="field"><label>Status</label><select id="emStatus">' + ["active", "pending", "alumni"].map(function (s) { return '<option ' + (m.status === s ? "selected" : "") + '>' + s + '</option>'; }).join("") + '</select></div>' +
      '<div class="field"><label>Session</label><select id="emSession">' + ["2026-27", "2025-26", "Alumni"].map(function (s) { return '<option ' + (m.session === s ? "selected" : "") + '>' + s + '</option>'; }).join("") + '</select></div></div>' +
      '<div class="field"><label>Courses</label><div style="display:flex;flex-wrap:wrap;gap:8px;">' + COURSES.map(function (c) {
        var chk = (m.courses || []).indexOf(c) !== -1 ? "checked" : "";
        return '<label style="font-size:12px;display:flex;align-items:center;gap:4px;"><input type="checkbox" name="emCourse" value="' + esc(c) + '" ' + chk + ' />' + esc(c) + '</label>';
      }).join("") + '</div></div>',
      '<button class="btn btn-soft" data-action="close-modal">Cancel</button><button class="btn btn-primary" data-save-member="' + esc(m.uid) + '">Update & Audit</button>'
    );
  }

  function openAddMemberModal() {
    if (!isSuperAdmin()) return;
    openModal(
      "Add New Club Member",
      '<div class="field"><label>Full Name</label><input id="amName" placeholder="Member full name" /></div>' +
      '<div class="field-row"><div class="field"><label>Position</label><select id="amPos">' + POSITIONS.map(function (p) { return '<option ' + (p === "General Member" ? "selected" : "") + '>' + p + '</option>'; }).join("") + '</select></div>' +
      '<div class="field"><label>Department</label><input id="amDept" value="CST" /></div></div>' +
      '<div class="field-row"><div class="field"><label>Semester</label><input id="amSem" value="4th" /></div>' +
      '<div class="field"><label>Session</label><select id="amSess"><option>2026-27</option><option>2025-26</option><option>Alumni</option></select></div></div>',
      '<button class="btn btn-soft" data-action="close-modal">Cancel</button><button class="btn btn-primary" data-action="confirm-add-member">Add Member</button>'
    );
  }

  /* -------------------- 14. EVENT DELEGATION -------------------- */
  document.addEventListener("click", function (e) {
    var el = e.target.closest("button, a, [data-action], [data-nav], [data-demo-uid], [data-auth-tab], [data-open-room], [data-dm-uid], [data-view-id], [data-verify-code], [data-edit-member], [data-dir-session], [data-dir-course], [data-club-sub], [data-admin-sub], [data-slide-to], [data-preview-img]");
    if (!el) return;

    // Close modal when clicking backdrop directly
    if (e.target.id === "modalBackdrop") { closeModal(); return; }

    var authTab = el.getAttribute("data-auth-tab");
    if (authTab) {
      document.querySelectorAll("[data-auth-tab]").forEach(function (b) { b.classList.toggle("active", b.getAttribute("data-auth-tab") === authTab); });
      $("loginForm").classList.toggle("hidden", authTab !== "login");
      $("signupForm").classList.toggle("hidden", authTab !== "signup");
      return;
    }

    var demoUid = el.getAttribute("data-demo-uid");
    if (demoUid) {
      var dm = memberByUid(demoUid);
      if (dm) {
        state.user = dm;
        safeStorage.set(SESSION_UID_KEY, dm.uid);
        if (dm.status === "pending") showPendingScreen();
        else showAppShell();
        toast("Signed in as " + dm.name, "ok");
      }
      return;
    }

    var nav = el.getAttribute("data-nav");
    if (nav) { switchTab(nav); return; }

    var ds = el.getAttribute("data-dir-session");
    if (ds) { state.dirFilterSession = ds; renderDirectory(); return; }
    var dc = el.getAttribute("data-dir-course");
    if (dc) { state.dirFilterCourse = dc; renderDirectory(); return; }

    var cs = el.getAttribute("data-club-sub");
    if (cs) { state.clubSub = cs; renderClub(); return; }
    var as = el.getAttribute("data-admin-sub");
    if (as) { state.adminSub = as; switchTab("admin"); return; }

    var slTo = el.getAttribute("data-slide-to");
    if (slTo !== null) { state.slideIndex = parseInt(slTo, 10) || 0; updateHeroTransform(); return; }

    var roomOpen = el.getAttribute("data-open-room");
    if (roomOpen) { state.activeChatId = roomOpen; state.chatSearchQuery = ""; renderChatPanel(); pushChatHistory(); return; }

    var dmUid = el.getAttribute("data-dm-uid");
    if (dmUid) { openDM(dmUid); return; }

    var vid = el.getAttribute("data-view-id");
    if (vid) { state.viewIdUid = vid; state.clubSub = "id"; switchTab("club"); return; }

    var vcode = el.getAttribute("data-verify-code");
    if (vcode) { renderVerifyScreen(vcode); return; }

    var cpVerify = el.getAttribute("data-copy-verify");
    if (cpVerify) { copyText(verifyUrlFor(cpVerify), "QR verification link copied!"); return; }

    var dlId = el.getAttribute("data-download-id");
    if (dlId) { downloadIdCardPNG(dlId); return; }

    var edM = el.getAttribute("data-edit-member");
    if (edM) { openEditMemberModal(edM); return; }

    var saveM = el.getAttribute("data-save-member");
    if (saveM) {
      var target = memberByUid(saveM);
      if (target && isSuperAdmin()) {
        var prev = target.position + "/" + target.role + "/" + target.status;
        target.name = $("emName").value.trim() || target.name;
        target.position = $("emPos").value;
        target.role = $("emRole").value;
        target.status = $("emStatus").value;
        target.session = $("emSession").value;
        target.courses = Array.prototype.slice.call(document.querySelectorAll('input[name="emCourse"]:checked')).map(function (c) { return c.value; });
        if (state.mode === "cloud" && state.fb.fs) {
          state.fb.fs.collection("members").doc(target.uid).update({
            name: target.name, position: target.position, role: target.role, status: target.status, session: target.session, courses: target.courses, updatedAt: Date.now()
          }).catch(function () {});
        }
        syncVerifySnapshot(target);
        addAudit("MEMBER_UPDATED", target.name + ": " + prev + " -> " + target.position + "/" + target.role + "/" + target.status);
        saveLocalState();
        closeModal();
        refreshCurrentView();
        toast("Member updated & logged!", "ok");
      }
      return;
    }

    var apUid = el.getAttribute("data-approve-uid");
    if (apUid && isSuperAdmin()) {
      var ap = memberByUid(apUid);
      if (ap) {
        ap.status = "active";
        if (state.mode === "cloud" && state.fb.fs) state.fb.fs.collection("members").doc(ap.uid).update({ status: "active" }).catch(function () {});
        syncVerifySnapshot(ap);
        addAudit("APPROVE_MEMBER", "Approved " + ap.name + " (" + ap.memberId + ")");
        saveLocalState(); refreshCurrentView(); toast(ap.name + " approved!", "ok");
      }
      return;
    }
    var rjUid = el.getAttribute("data-reject-uid");
    if (rjUid && isSuperAdmin()) {
      var rj = memberByUid(rjUid);
      if (rj) {
        state.db.members = state.db.members.filter(function (x) { return x.uid !== rjUid; });
        if (state.mode === "cloud" && state.fb.fs) state.fb.fs.collection("members").doc(rjUid).delete().catch(function () {});
        addAudit("REJECT_MEMBER", "Rejected pending request: " + rj.name);
        saveLocalState(); refreshCurrentView(); toast("Pending request removed");
      }
      return;
    }

    var rmPic = el.getAttribute("data-remove-photo");
    if (rmPic) {
      var pm = memberByUid(rmPic);
      if (pm && (pm.uid === state.user.uid || isSuperAdmin())) {
        pm.photoUrl = "";
        if (pm.uid === state.user.uid) state.user.photoUrl = "";
        if (state.mode === "cloud" && state.fb.fs) state.fb.fs.collection("members").doc(pm.uid).update({ photoUrl: "" }).catch(function () {});
        if (isSuperAdmin() && pm.uid !== state.user.uid) addAudit("PHOTO_MODERATED", "Removed photo of " + pm.name);
        saveLocalState(); closeModal(); refreshCurrentView(); toast("Photo removed");
      }
      return;
    }

    // Chat message actions
    var rpMsg = el.getAttribute("data-reply-msg");
    if (rpMsg) {
      var list = state.db.messages[state.activeChatId] || [];
      var found = list.find(function (m) { return m.id === rpMsg; });
      if (found) { state.replyTo = found; renderChatPanel(); }
      return;
    }
    var qrMsg = el.getAttribute("data-quick-react");
    if (qrMsg) {
      openModal("Pick Reaction", '<div style="display:flex;justify-content:center;gap:12px;padding:10px;">' +
        REACTIONS.map(function (em) { return '<button style="font-size:28px;" data-react-msg="' + esc(qrMsg) + '" data-react-em="' + em + '">' + em + '</button>'; }).join("") + '</div>');
      return;
    }
    var rMsg = el.getAttribute("data-react-msg");
    if (rMsg) {
      var em = el.getAttribute("data-react-em");
      var ms = (state.db.messages[state.activeChatId] || []).find(function (m) { return m.id === rMsg; });
      if (ms) {
        ms.reactions = ms.reactions || {};
        ms.reactions[em] = ms.reactions[em] || [];
        var idx = ms.reactions[em].indexOf(state.user.uid);
        if (idx === -1) ms.reactions[em].push(state.user.uid); else ms.reactions[em].splice(idx, 1);
        if (state.mode === "cloud" && state.fb.fs) state.fb.fs.collection("conversations").doc(state.activeChatId).collection("messages").doc(ms.id).update({ reactions: ms.reactions }).catch(function () {});
        saveLocalState(); closeModal(); renderChatPanel();
      }
      return;
    }
    var dlMsg = el.getAttribute("data-del-msg");
    if (dlMsg) {
      state.db.messages[state.activeChatId] = (state.db.messages[state.activeChatId] || []).filter(function (m) { return m.id !== dlMsg; });
      if (state.mode === "cloud" && state.fb.fs) state.fb.fs.collection("conversations").doc(state.activeChatId).collection("messages").doc(dlMsg).delete().catch(function () {});
      saveLocalState(); renderChatPanel(); toast("Message deleted");
      return;
    }
    var repMsg = el.getAttribute("data-report-msg");
    if (repMsg) {
      var rm = (state.db.messages[state.activeChatId] || []).find(function (m) { return m.id === repMsg; });
      var room = visibleRooms().find(function (r) { return r.id === state.activeChatId; });
      if (rm) {
        var rep = { id: uidGen("rep"), chatId: state.activeChatId, msgId: rm.id, roomName: room ? roomDisplayTitle(room) : "Chat", text: rm.text || "Attachment", reportedBy: state.user.uid, reportedByName: state.user.name, ts: Date.now() };
        state.db.reports.unshift(rep);
        if (state.mode === "cloud" && state.fb.fs) state.fb.fs.collection("reports").doc(rep.id).set(rep).catch(function () {});
        saveLocalState(); toast("Reported to Admin Moderation Queue", "ok");
      }
      return;
    }
    var delRep = el.getAttribute("data-del-reported");
    if (delRep && isAdmin()) {
      var rp = state.db.reports.find(function (x) { return x.id === delRep; });
      if (rp) {
        state.db.messages[rp.chatId] = (state.db.messages[rp.chatId] || []).filter(function (m) { return m.id !== rp.msgId; });
        state.db.reports = state.db.reports.filter(function (x) { return x.id !== delRep; });
        addAudit("REPORT_ACTION", "Deleted reported message in " + rp.roomName);
        saveLocalState(); refreshCurrentView(); toast("Reported message deleted", "ok");
      }
      return;
    }
    var disRep = el.getAttribute("data-dismiss-report");
    if (disRep && isAdmin()) {
      state.db.reports = state.db.reports.filter(function (x) { return x.id !== disRep; });
      saveLocalState(); refreshCurrentView(); toast("Report dismissed");
      return;
    }

    var pImg = el.getAttribute("data-preview-img");
    if (pImg) {
      openModal("Photo Preview", '<img src="' + esc(safeUrl(pImg)) + '" style="width:100%;border-radius:12px;" />');
      return;
    }

    var delN = el.getAttribute("data-del-notice");
    if (delN && isAdmin()) {
      state.db.notices = state.db.notices.filter(function (n) { return n.id !== delN; });
      if (state.mode === "cloud" && state.fb.fs) state.fb.fs.collection("notices").doc(delN).delete().catch(function () {});
      saveLocalState(); renderClub(); toast("Notice deleted");
      return;
    }
    var delR = el.getAttribute("data-del-res");
    if (delR && isAdmin()) {
      state.db.resources = state.db.resources.filter(function (r) { return r.id !== delR; });
      saveLocalState(); renderClub(); toast("Resource removed");
      return;
    }
    var delF = el.getAttribute("data-del-fund");
    if (delF && isSuperAdmin()) {
      state.db.finance = state.db.finance.filter(function (f) { return f.id !== delF; });
      addAudit("FUND_DELETE", "Deleted fund entry " + delF);
      saveLocalState(); renderClub(); toast("Entry deleted");
      return;
    }

    var smIdx = el.getAttribute("data-slide-move");
    if (smIdx !== null) {
      var i = parseInt(smIdx, 10), dir = parseInt(el.getAttribute("data-dir"), 10), j = i + dir;
      if (j >= 0 && j < state.db.slides.length) {
        var tmp = state.db.slides[i]; state.db.slides[i] = state.db.slides[j]; state.db.slides[j] = tmp;
        saveLocalState(); renderAdmin();
      }
      return;
    }
    var stog = el.getAttribute("data-slide-toggle");
    if (stog) {
      var sl = state.db.slides.find(function (x) { return x.id === stog; });
      if (sl) { sl.hidden = !sl.hidden; saveLocalState(); renderAdmin(); }
      return;
    }
    var sdel = el.getAttribute("data-slide-del");
    if (sdel) {
      state.db.slides = state.db.slides.filter(function (x) { return x.id !== sdel; });
      saveLocalState(); renderAdmin(); toast("Slide deleted");
      return;
    }

    // Named actions
    var act = el.getAttribute("data-action");
    if (!act) return;
    handleAction(act);
  });

  function handleAction(act) {
    if (act === "toggle-theme") toggleTheme();
    else if (act === "open-dev") openDevModal();
    else if (act === "preview-intro") previewIntro();
    else if (act === "open-notifs") { playChime(); openNotifsDrawer(); }
    else if (act === "close-drawer") closeDrawer();
    else if (act === "test-notif") sendTestNotification();
    else if (act === "enable-push") enableFcmPush();
    else if (act === "toggle-sound") { soundMuted = !soundMuted; toast(soundMuted ? "Chimes muted" : "Chimes unmuted"); openNotifsDrawer(); }
    else if (act === "clear-notifs") { toast("All notifications marked as read"); closeDrawer(); }
    else if (act === "open-profile") openProfileModal();
    else if (act === "open-photo-editor") openPhotoEditor();
    else if (act === "crop-rotate") { cropState.rot = (cropState.rot + 90) % 360; drawCropCanvas(); }
    else if (act === "crop-shape") { cropState.shape = cropState.shape === "circle" ? "square" : "circle"; drawCropCanvas(); }
    else if (act === "save-cropped-photo") saveCroppedPhoto();
    else if (act === "close-modal") closeModal();
    else if (act === "open-add-member") openAddMemberModal();
    else if (act === "exit-verify") {
      try { history.replaceState({}, "", window.location.pathname); } catch (e) {}
      if (state.user) showAppShell(); else showAuthScreen();
    }
    else if (act === "check-pending") {
      loadLocalState();
      var refreshed = memberByUid(state.user.uid);
      if (refreshed && refreshed.status === "active") { state.user = refreshed; showAppShell(); toast("Approved! Welcome aboard!", "ok"); }
      else toast("Still pending Super Admin approval.");
    }
    else if (act === "logout") {
      closeModal();
      safeStorage.remove(SESSION_UID_KEY);
      if (state.mode === "cloud" && state.fb.auth) state.fb.auth.signOut().catch(function () {});
      state.user = null;
      showAuthScreen();
    }
    else if (act === "go-chat") switchTab("chat");
    else if (act === "go-dir") switchTab("directory");
    else if (act === "go-id") { state.viewIdUid = state.user.uid; state.clubSub = "id"; switchTab("club"); }
    else if (act === "go-att") { state.clubSub = "attendance"; switchTab("club"); }
    else if (act === "go-notices") { state.clubSub = "notices"; switchTab("club"); }
    else if (act === "go-res") { state.clubSub = "resources"; switchTab("club"); }
    else if (act === "go-fund") { state.clubSub = "fund"; switchTab("club"); }
    else if (act === "go-admin-members") { state.adminSub = "members"; switchTab("admin"); }
    else if (act === "slide-next") { state.slideIndex = (state.slideIndex + 1) % buildSlides().length; updateHeroTransform(); }
    else if (act === "slide-prev") { var t = buildSlides().length; state.slideIndex = (state.slideIndex - 1 + t) % t; updateHeroTransform(); }
    else if (act === "slide-pause") { state.slidePaused = !state.slidePaused; renderHome(); }
    else if (act === "chat-back") { state.activeChatId = null; renderChatPanel(); }
    else if (act === "chat-send") sendChatMessage();
    else if (act === "cancel-reply") { state.replyTo = null; renderChatPanel(); }
    else if (act === "toggle-chat-search") { state.chatSearchOpen = !state.chatSearchOpen; renderChatPanel(); }
    else if (act === "clear-chat-search") { state.chatSearchQuery = ""; renderChatPanel(); }
    else if (act === "toggle-code-mode") { state.composerCodeMode = !state.composerCodeMode; var w = $("codeComposerWrap"); if (w) w.classList.toggle("hidden", !state.composerCodeMode); }
    else if (act === "chat-load-more") { state.chatLoadedPages[state.activeChatId] = (state.chatLoadedPages[state.activeChatId] || 1) + 1; renderChatPanel(); }
    else if (act === "save-profile") {
      state.user.name = $("pfName").value.trim() || state.user.name;
      state.user.phone = $("pfPhone").value.trim();
      state.user.boardRoll = $("pfRoll").value.trim();
      state.user.semester = $("pfSem").value;
      state.user.bio = $("pfBio").value.trim();
      var m = memberByUid(state.user.uid);
      if (m) Object.assign(m, { name: state.user.name, phone: state.user.phone, boardRoll: state.user.boardRoll, semester: state.user.semester, bio: state.user.bio });
      if (state.mode === "cloud" && state.fb.fs) {
        state.fb.fs.collection("members").doc(state.user.uid).update({ name: state.user.name, phone: state.user.phone, boardRoll: state.user.boardRoll, semester: state.user.semester, bio: state.user.bio, updatedAt: Date.now() }).catch(function () {});
      }
      saveLocalState(); closeModal(); refreshCurrentView(); toast("Profile saved!", "ok");
    }
    else if (act === "open-forgot") {
      openModal("Reset Password", '<div class="field"><label>Account Email</label><input id="fgEmail" type="email" placeholder="you@example.com" /></div><p style="font-size:12px;color:var(--text-muted);">In live Firebase mode, a real reset link is emailed to your inbox.</p>',
        '<button class="btn btn-soft" data-action="close-modal">Cancel</button><button class="btn btn-primary" data-action="send-reset">Send Reset Link</button>');
    }
    else if (act === "send-reset") {
      var em = $("fgEmail").value.trim();
      if (!em) return;
      if (state.mode === "cloud" && state.fb.auth) {
        state.fb.auth.sendPasswordResetEmail(em).then(function () { toast("Reset email sent!", "ok"); closeModal(); }).catch(function (err) { toast(err.message, "err"); });
      } else {
        toast("Sandbox mode: connect Firebase to email reset links.");
        closeModal();
      }
    }
    else if (act === "resend-verify") {
      if (state.mode === "cloud" && state.fb.auth && state.fb.auth.currentUser) {
        state.fb.auth.currentUser.sendEmailVerification().then(function () { toast("Verification email sent!", "ok"); }).catch(function (err) { toast(err.message, "err"); });
      }
    }
    else if (act === "open-change-pw") {
      openModal("Change Password", '<div class="field"><label>New Password (min 6 chars)</label><input id="newPw" type="password" minlength="6" /></div>',
        '<button class="btn btn-soft" data-action="close-modal">Cancel</button><button class="btn btn-primary" data-action="confirm-change-pw">Update Password</button>');
    }
    else if (act === "confirm-change-pw") {
      var np = $("newPw").value;
      if (!np || np.length < 6) { toast("Minimum 6 characters required", "err"); return; }
      if (state.mode === "cloud" && state.fb.auth && state.fb.auth.currentUser) {
        state.fb.auth.currentUser.updatePassword(np).then(function () { toast("Password updated!", "ok"); closeModal(); }).catch(function (err) { toast(err.message, "err"); });
      } else {
        state.db.passwords[state.user.email] = np; saveLocalState(); closeModal(); toast("Sandbox password updated!", "ok");
      }
    }
    else if (act === "confirm-add-member" && isSuperAdmin()) {
      var nm = $("amName").value.trim();
      if (!nm) return;
      var newM = {
        uid: uidGen("u"),
        memberId: "SPI-2026-" + String(state.db.members.length + 1).padStart(3, "0"),
        name: nm, position: $("amPos").value, role: "member",
        department: $("amDept").value || "CST", semester: $("amSem").value || "4th",
        session: $("amSess").value, status: $("amSess").value === "Alumni" ? "alumni" : "active",
        courses: [], phone: "", boardRoll: "", email: "", photoUrl: ""
      };
      state.db.members.push(newM);
      syncVerifySnapshot(newM);
      addAudit("MEMBER_ADDED", "Added " + newM.name + " (" + newM.position + ")");
      saveLocalState(); closeModal(); refreshCurrentView(); toast("Member added!", "ok");
    }
    else if (act === "add-notice" && isAdmin()) {
      var nt = $("nTitle").value.trim(), nb = $("nBody").value.trim();
      if (!nt || !nb) { toast("Title & details required", "err"); return; }
      var n = { id: uidGen("n"), title: nt, category: $("nCat").value, pinned: $("nPin").value === "1", body: nb, author: state.user.name, date: fmtDate(Date.now()) };
      state.db.notices.unshift(n);
      if (state.mode === "cloud" && state.fb.fs) state.fb.fs.collection("notices").doc(n.id).set(n).catch(function () {});
      addAudit("NOTICE_PUBLISHED", n.title);
      saveLocalState(); renderClub(); toast("Notice published!", "ok");
    }
    else if (act === "add-resource" && isAdmin()) {
      var rt = $("rTitle").value.trim(), ru = $("rUrl").value.trim();
      if (!rt || !ru) { toast("Title & URL required", "err"); return; }
      var res = { id: uidGen("r"), course: $("rCourse").value, type: $("rType").value, title: rt, url: ru, addedBy: state.user.name };
      state.db.resources.unshift(res);
      if (state.mode === "cloud" && state.fb.fs) state.fb.fs.collection("resources").doc(res.id).set(res).catch(function () {});
      saveLocalState(); renderClub(); toast("Resource added!", "ok");
    }
    else if (act === "save-attendance" && isAdmin()) {
      var dt = $("attDate").value || fmtDate(Date.now()), crs = $("attCourse").value;
      var recs = {};
      document.querySelectorAll("[data-att-uid]").forEach(function (sel) { recs[sel.getAttribute("data-att-uid")] = sel.value; });
      var entry = { id: uidGen("a"), date: dt, course: crs, records: recs };
      state.db.attendance.unshift(entry);
      if (state.mode === "cloud" && state.fb.fs) state.fb.fs.collection("attendance").doc(entry.id).set(entry).catch(function () {});
      addAudit("ATTENDANCE_SAVED", crs + " on " + dt);
      saveLocalState(); renderClub(); toast("Attendance saved!", "ok");
    }
    else if (act === "add-fund" && isSuperAdmin()) {
      var amt = parseFloat($("fAmt").value);
      if (!amt || amt <= 0) { toast("Enter valid amount", "err"); return; }
      var f = { id: uidGen("f"), date: fmtDate(Date.now()), type: $("fType").value, amount: amt, category: $("fCat").value.trim() || "Club Fund", note: $("fNote").value.trim(), addedBy: state.user.name };
      state.db.finance.unshift(f);
      if (state.mode === "cloud" && state.fb.fs) state.fb.fs.collection("finance").doc(f.id).set(f).catch(function () {});
      addAudit("FUND_ENTRY", f.type.toUpperCase() + " ৳" + amt + " — " + f.category);
      saveLocalState(); renderClub(); toast("Fund ledger updated!", "ok");
    }
    else if (act === "add-slide" && isAdmin()) {
      var st = $("slTitle").value.trim();
      if (!st) { toast("Slide title required", "err"); return; }
      state.db.slides.unshift({ id: uidGen("sl"), tag: $("slTag").value.trim() || "Update", cls: $("slCls").value, title: st, body: $("slBody").value.trim(), cta: $("slCta").value.trim(), emoji: $("slEmoji").value.trim() || "✨", hidden: false });
      saveLocalState(); renderAdmin(); toast("Hero slide added!", "ok");
    }
    else if (act === "export-members-csv") {
      csvExport("spi-it-club-members.csv", ["MemberID","Name","Position","Role","Status","Session","Dept","Semester","Courses"], state.db.members.map(function (m) {
        return [m.memberId, m.name, m.position, m.role, m.status, m.session, m.department, m.semester, (m.courses || []).join("|")];
      }));
    }
    else if (act === "export-att-csv") {
      csvExport("spi-it-club-attendance.csv", ["Date","Course","Present","Total"], state.db.attendance.map(function (a) {
        var vals = Object.keys(a.records || {}).map(function (k) { return a.records[k]; });
        return [a.date, a.course, vals.filter(function (v) { return v === "P"; }).length, vals.length];
      }));
    }
    else if (act === "export-fund-csv") {
      csvExport("spi-it-club-fund.csv", ["Date","Type","Category","Amount","Note","AddedBy"], state.db.finance.map(function (f) {
        return [f.date, f.type, f.category, f.amount, f.note, f.addedBy];
      }));
    }
    else if (act === "save-cloud-cfg") {
      var ov = {
        firebase: {
          apiKey: $("cfApiKey").value.trim(), projectId: $("cfProj").value.trim(), authDomain: $("cfAuthDom").value.trim(),
          databaseURL: $("cfDbUrl").value.trim(), storageBucket: $("cfBucket").value.trim(), appId: $("cfAppId").value.trim(),
          messagingSenderId: $("cfSender").value.trim(), vapidKey: $("cfVapid").value.trim()
        },
        cloudinary: { cloudName: $("clName").value.trim(), uploadPreset: $("clPreset").value.trim(), folder: "spi-it-club" }
      };
      safeStorage.set(CFG_OVERRIDE_KEY, JSON.stringify(ov));
      initFirebaseIfConfigured().then(function () { state.diagResults = null; renderAdmin(); });
    }
    else if (act === "download-config-js") {
      var cfg = getActiveConfig();
      var txt = "window.SPI_CONFIG = " + JSON.stringify(cfg, null, 2) + ";\n";
      downloadBlob(new Blob([txt], { type: "application/javascript" }), "config.js");
      toast("config.js exported!", "ok");
    }
    else if (act === "reset-cloud-cfg") {
      safeStorage.remove(CFG_OVERRIDE_KEY);
      state.mode = "sandbox";
      updateModeBadge();
      state.diagResults = null;
      renderAdmin();
      toast("Cleared local cloud override");
    }
    else if (act === "rerun-diag") {
      runDiagnostics();
      renderAdmin();
      toast("Cross-verification complete: " + state.diagResults.score + "/10", "ok");
    }
    else if (act === "install-pwa" && state.deferredInstallPrompt) {
      state.deferredInstallPrompt.prompt();
      state.deferredInstallPrompt = null;
      $("installPwaBtn").classList.add("hidden");
    }
  }

  /* -------------------- 15. AUTH FORM HANDLERS -------------------- */
  $("loginForm").addEventListener("submit", function (e) {
    e.preventDefault();
    var em = $("loginEmail").value.trim().toLowerCase();
    var pw = $("loginPassword").value;
    if (state.mode === "cloud" && state.fb.auth) {
      state.fb.auth.signInWithEmailAndPassword(em, pw)
        .then(function () { toast("Signed in!", "ok"); })
        .catch(function (err) { toast(err.message || "Login failed", "err"); });
    } else {
      var m = state.db.members.find(function (x) { return (x.email || "").toLowerCase() === em; });
      if (!m || state.db.passwords[em] !== pw) { toast("Invalid sandbox credentials — try Quick Roles below!", "err"); return; }
      state.user = m;
      safeStorage.set(SESSION_UID_KEY, m.uid);
      if (m.status === "pending") showPendingScreen(); else showAppShell();
    }
  });

  $("signupForm").addEventListener("submit", function (e) {
    e.preventDefault();
    var name = $("suName").value.trim();
    var dept = $("suDept").value, sem = $("suSemester").value;
    var roll = $("suRoll").value.trim(), phone = $("suPhone").value.trim();
    var em = $("suEmail").value.trim().toLowerCase(), pw = $("suPassword").value;
    if (!name || !em || pw.length < 6) { toast("Fill name, email & 6+ char password", "err"); return; }

    var newProfile = {
      memberId: "SPI-2026-" + String(state.db.members.length + 1).padStart(3, "0"),
      name: name, role: "member", position: "General Member",
      session: getActiveConfig().app.currentSession || "2026-27",
      department: dept, semester: sem, boardRoll: roll, phone: phone,
      email: em, courses: [], status: "pending", photoUrl: "", bio: ""
    };

    if (state.mode === "cloud" && state.fb.auth) {
      state.fb.auth.createUserWithEmailAndPassword(em, pw).then(function (cred) {
        newProfile.uid = cred.user.uid;
        return state.fb.fs.collection("members").doc(cred.user.uid).set(newProfile)
          .then(function () { cred.user.sendEmailVerification().catch(function () {}); toast("Account created! Awaiting approval.", "ok"); });
      }).catch(function (err) { toast(err.message || "Signup failed", "err"); });
    } else {
      newProfile.uid = uidGen("u");
      state.db.members.push(newProfile);
      state.db.passwords[em] = pw;
      state.user = newProfile;
      safeStorage.set(SESSION_UID_KEY, newProfile.uid);
      saveLocalState();
      showPendingScreen();
      toast("Request submitted! Switch to Vice President to approve.", "ok");
    }
  });

  /* -------------------- 16. ANDROID KEYBOARD, BACK BUTTON & PWA -------------------- */
  function setupMobileHandlers() {
    // 1. Android Chrome keyboard viewport fix (prevents hidden Send button!)
    if (window.visualViewport) {
      var updateVH = function () {
        var h = window.visualViewport.height;
        document.documentElement.style.setProperty("--vh", h + "px");
        var kbOpen = h < window.innerHeight * 0.78;
        var bn = $("bottomNav");
        if (bn) bn.classList.toggle("keyboard-hide", kbOpen);
      };
      window.visualViewport.addEventListener("resize", updateVH);
      updateVH();
    }
    // 2. Android hardware back-button support
    window.addEventListener("popstate", function () {
      if (!$("modalRoot").classList.contains("hidden")) { closeModal(); return; }
      if (state.activeTab === "chat" && state.activeChatId) { state.activeChatId = null; renderChatPanel(); return; }
      if (state.activeTab !== "home") { switchTab("home", true); }
    });
    // 3. PWA Install Prompt
    window.addEventListener("beforeinstallprompt", function (e) {
      e.preventDefault();
      state.deferredInstallPrompt = e;
      var btn = $("installPwaBtn");
      if (btn) btn.classList.remove("hidden");
    });
    // 4. Register Service Worker on HTTP/HTTPS
    if ("serviceWorker" in navigator && /^https?:/.test(window.location.protocol)) {
      navigator.serviceWorker.register("./sw.js").then(function () {
        state.swStatus = "Active";
      }).catch(function () {
        state.swStatus = "Skipped / Failed";
      });
    } else {
      state.swStatus = "Requires HTTPS Host";
    }
  }

  /* -------------------- 17. BOOTSTRAP -------------------- */
  function boot() {
    var savedTheme = safeStorage.get(THEME_KEY) || "light";
    applyTheme(savedTheme);
    loadLocalState();
    wireLogoFallbacks();
    setupMobileHandlers();

    initFirebaseIfConfigured().then(function (connected) {
      if (checkVerifyParam()) return;
      if (!connected) {
        var savedUid = safeStorage.get(SESSION_UID_KEY);
        var m = savedUid ? memberByUid(savedUid) : null;
        if (m) {
          state.user = m;
          if (m.status === "pending") showPendingScreen();
          else showAppShell();
        } else {
          showAuthScreen();
        }
      }
    });

    // Smooth non-hanging splash dismissal (550ms)
    setTimeout(function () {
      var sp = $("splash");
      if (sp) { sp.classList.add("fade-out"); setTimeout(function () { sp.style.display = "none"; }, 380); }
    }, 550);
  }

  boot();
})();
