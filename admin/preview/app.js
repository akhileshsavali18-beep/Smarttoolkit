(() => {
  "use strict";

  // Firebase REST configuration. This uses the existing Firebase project used by APS TOOLS.
  // Admin access is still enforced by the Firestore "admins/{uid}" allowlist/rules.
  const FIREBASE = {
    apiKey: "AIzaSyBhu35r2I63ofPgwLO4RshlYoH8g9v_qmA",
    projectId: "aps-tools",
    databaseId: "default"
  };

  const state = {
    idToken: sessionStorage.getItem("aps_admin_id_token") || "",
    uid: sessionStorage.getItem("aps_admin_uid") || "",
    email: sessionStorage.getItem("aps_admin_email") || "",
    range: "today"
  };

  const $ = (id) => document.getElementById(id);

  function setStatus(message, error = false) {
    const el = $("loginView").hidden ? $("status") : ($("loginStatus") || $("status"));
    el.textContent = message || "";
    el.className = error ? "status error" : "status";
  }

  let reportRequest = 0;
  function clearReport() {
    reportRequest++;
    for (const id of ["totalUsers","activeUsers","newUsers","toolUses","appOpens","mostUsedTool","lastVersion"]) setCard(id,"—");
    for (const id of ["userReport","toolAnalytics","categoryAnalytics","recentActivity","reportNote"]) if ($(id)) $(id).textContent = "";
  }
  function setAuthed(authed) {
    if (!authed) {
      clearReport();

    }
    $("loginView").hidden = authed;
    document.querySelector("nav").style.display = authed ? "" : "none";
    $("dashboardView").hidden = !authed;
    $("signOutBtn").hidden = !authed;
    $("adminEmail").textContent = state.email || "";
  }

  function authStore(data) {
    state.idToken = data.idToken || "";
    state.uid = data.localId || "";
    state.email = data.email || "";
    sessionStorage.setItem("aps_admin_id_token", state.idToken);
    sessionStorage.setItem("aps_admin_uid", state.uid);
    sessionStorage.setItem("aps_admin_email", state.email);
  }

  function clearAuth() {
    state.idToken = "";
    state.uid = "";
    state.email = "";
    sessionStorage.removeItem("aps_admin_id_token");
    sessionStorage.removeItem("aps_admin_uid");
    sessionStorage.removeItem("aps_admin_email");
  }

  async function signIn(email, password) {
    const url = `https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=${encodeURIComponent(FIREBASE.apiKey)}`;
    const res = await fetch(url, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password, returnSecureToken: true })
    });
    const data = await res.json();
    if (!res.ok) {
      const code = data?.error?.message || "LOGIN_FAILED";
      throw new Error(code.replaceAll("_", " ").toLowerCase());
    }
    authStore(data);
    return data;
  }

  async function getAdminDoc() {
    if (!state.idToken || !state.uid) throw new Error("Not signed in");
    const url = `https://firestore.googleapis.com/v1/projects/${FIREBASE.projectId}/databases/${FIREBASE.databaseId}/documents/admins/${encodeURIComponent(state.uid)}`;
    const res = await fetch(url, { cache: "no-store", headers: { Authorization: `Bearer ${state.idToken}` } });
    if (res.status === 404) throw new Error("Admin record not found (404). Check the database and account UID.");
    if (res.status === 403) throw new Error("Admin access denied by Firestore (403).");
    if (res.status === 401) throw new Error("Session expired. Please sign in again.");
    const data = await res.json();
    if (!res.ok) throw new Error(data?.error?.message || "Admin check failed");
    return data;
  }

  function firestoreValue(v) {
    if (Object.prototype.hasOwnProperty.call(v, "stringValue")) return v.stringValue;
    if (Object.prototype.hasOwnProperty.call(v, "integerValue")) return Number(v.integerValue);
    if (Object.prototype.hasOwnProperty.call(v, "doubleValue")) return Number(v.doubleValue);
    if (Object.prototype.hasOwnProperty.call(v, "booleanValue")) return !!v.booleanValue;
    if (Object.prototype.hasOwnProperty.call(v, "timestampValue")) return new Date(v.timestampValue);
    if (Object.prototype.hasOwnProperty.call(v, "nullValue")) return null;
    if (v.arrayValue) return (v.arrayValue.values || []).map(firestoreValue);
    if (v.mapValue) return Object.fromEntries(Object.entries(v.mapValue.fields || {}).map(([k, x]) => [k, firestoreValue(x)]));
    return null;
  }

  function docToObject(doc) {
    return Object.fromEntries(Object.entries(doc?.fields || {}).map(([k, v]) => [k, firestoreValue(v)]));
  }

  async function runQuery(collectionId, from, to, orderField = "timestamp") {
    if (!state.idToken) throw new Error("Session expired");
    const structuredQuery = {
      from: [{ collectionId }],
      orderBy: [{ field: { fieldPath: orderField }, direction: "DESCENDING" }],
      limit: 500
    };

    if (from && to) {
      structuredQuery.where = {
        compositeFilter: {
          op: "AND",
          filters: [
            { fieldFilter: { field: { fieldPath: "timestamp" }, op: "GREATER_THAN_OR_EQUAL", value: { timestampValue: from.toISOString() } } },
            { fieldFilter: { field: { fieldPath: "timestamp" }, op: "LESS_THAN", value: { timestampValue: to.toISOString() } } }
          ]
        }
      };
    }

    const url = `https://firestore.googleapis.com/v1/projects/${FIREBASE.projectId}/databases/${FIREBASE.databaseId}/documents:runQuery`;
    const res = await fetch(url, {
      method: "POST",
      headers: {
        Authorization: `Bearer ${state.idToken}`,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({ structuredQuery })
    });

    const data = await res.json();
    if (!res.ok || !Array.isArray(data) || data.some(row => row.error)) {
      throw new Error(data?.error?.message || `Failed to query ${collectionId}`);
    }
    return (Array.isArray(data) ? data : [])
      .filter(x => x.document)
      .map(x => ({ name: x.document.name, ...docToObject(x.document) }));
  }

  function rangeBounds(key) {
    const day = 86400000, offset = 330 * 60000;
    const now = Date.now();
    const start = Math.floor((now + offset) / day) * day - offset;
    if (key === "yesterday") return [new Date(start-day),new Date(start)];
    const month = new Date(start+offset);
    month.setUTCDate(1);
    const first = key === "month" ? +month-offset : start-(key==="7d"?6:key==="30d"?29:0)*day;
    return [new Date(first),new Date(now+1000)];
  }

  function dateLabel(key) {
    return ({
      today: "Today",
      yesterday: "Yesterday",
      "7d": "7 Days",
      "30d": "30 Days",
      month: "This Month",
      custom: "Custom"
    })[key] || "Today";
  }

  function setCard(id, value) {
    const el = $(id);
    if (el) el.textContent = value;
  }

  function renderList(id, rows, emptyText) {
    const box = $(id);
    if (!rows.length) {
      box.innerHTML = `<p>${emptyText}</p>`;
      return;
    }
    box.innerHTML = rows.slice(0, 10).map(r => {
      const when = r.timestamp instanceof Date ? r.timestamp.toLocaleString() : "—";
      return `<div class="row"><b>${escapeHtml(r.tool_name || r.tool || r.event_name || r.event || "Event")}</b><small>${escapeHtml(r.category || r.action || "")} • ${escapeHtml(when)}</small></div>`;
    }).join("");
  }

  function escapeHtml(s) {
    return String(s ?? "").replace(/[&<>"']/g, c => ({ "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;" }[c]));
  }

  async function loadDashboard() {
    clearReport();
    const request = reportRequest;
    const source = "Preview";
    if (state.range === "custom" && (!$("fromDate").value || !$("toDate").value || $("fromDate").value > $("toDate").value)) {
      setCard("reportNote","Select a valid date range and tap Apply.");
      return;
    }
    setCard("reportNote","Loading " + source + "…");
    setStatus("");
    const [from, to] = state.range === "custom"
      ? [new Date($("fromDate").value + "T00:00:00+05:30"), new Date(new Date($("toDate").value + "T00:00:00+05:30").getTime() + 86400000)]
      : rangeBounds(state.range);

    let users, events;
    try {
      [users, events] = await Promise.all([
      runQuery("preview_analytics_users", null, null, "last_seen"),
      runQuery("preview_analytics_events", from, to)
      ]);
    } catch (error) {
      if (request === reportRequest) setCard("reportNote",source + " unavailable. " + error.message);
      return;
    }
    if (request !== reportRequest) return;
    setCard("lastVersion",users[0]?.app_version || "—");
    const limited = users.length >= 500 || events.length >= 500;
    setCard("reportNote",source + " · " + dateLabel(state.range) + (limited ? " · Partial results (500 record limit)" : !events.length ? " · No events in this period" : ""));
    const newUsers = users.filter(u => u.created_at instanceof Date && u.created_at >= from && u.created_at < to).length;
    const activeIds = new Set(
      events.map(e => e.install_id || e.user_id || e.uid).filter(Boolean)
    );
    renderUsers(users,activeIds,newUsers,from,to,limited);
    const toolEvents = events.filter(e => ["tool_opened", "tool_used", "tool_action"].includes(e.event_name || e.type));
    const appOpens = events.filter(e => ["app_open", "app_opens", "app_opened"].includes(e.event_name || e.type));
    const counts = Object.create(null);
    for (const e of toolEvents) {
      const name = e.tool_name || e.tool || "Unknown tool";
      counts[name] = (counts[name] || 0) + 1;
    }
    const topTools = Object.entries(counts).sort((a,b) => b[1]-a[1]);
    const top = topTools[0]?.[0] || "—";

    setCard("totalUsers", users.length || "0");
    setCard("activeUsers", activeIds.size || "0");
    setCard("newUsers", newUsers || "0");
    setCard("toolUses", toolEvents.length || "0");
    setCard("appOpens", appOpens.length || "0");
    setCard("mostUsedTool", top);

    renderList("toolAnalytics", topTools.map(([name, count]) => ({ tool_name: name, action: `${count} uses` })), "No tool analytics data yet.");
    const cat = Object.create(null);
    for (const e of toolEvents) {
      const name = e.category || "Uncategorized";
      cat[name] = (cat[name] || 0) + 1;
    }
    renderList("categoryAnalytics", Object.entries(cat).sort((a,b) => b[1]-a[1]).map(([name, count]) => ({ tool_name: name, action: `${count} uses` })), "No category analytics data yet.");
    renderList("recentActivity", events, "No activity data yet.");
    setStatus(`Updated • ${dateLabel(state.range)} • IST`);
  }

  async function bootstrap() {
    if (!state.idToken) {
      setAuthed(false);
      return;
    }
    try {
      const admin = await getAdminDoc();
      const fields = admin?.fields || {};
      const active = fields.active?.booleanValue === true;
      if (!admin || !active) throw new Error("This account is not authorized as an APS TOOLS admin.");
      $("password").value = "";
      setAuthed(true);
      await loadDashboard().catch(() => setStatus("Signed in. Unable to load analytics.", true));
    } catch (err) {
      clearAuth();
      setAuthed(false);
      setStatus(err.message || "Admin access check failed", true);
    }
  }

  $("loginForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const email = $("email").value.trim();
    const password = $("password").value;
    if (!email || !password) return;
    $("loginBtn").disabled = true;
    setStatus("Signing in…");
    try {
      await signIn(email, password);
      const admin = await getAdminDoc();
      const active = admin?.fields?.active?.booleanValue === true;
      if (!admin || !active) throw new Error("Login succeeded, but this account is not an authorized admin.");
      setAuthed(true);
      await loadDashboard().catch(() => setStatus("Signed in. Unable to load analytics.", true));
    } catch (err) {
      clearAuth();
      setAuthed(false);
      setStatus(err.message || "Login failed", true);
    } finally {
      $("loginBtn").disabled = false;
    }
  });

  $("signOutBtn").addEventListener("click", () => {
    clearAuth();
    setAuthed(false);
    setStatus("Signed out.");
  });

  document.querySelectorAll(".filters button[data-range]").forEach(btn => {
    btn.addEventListener("click", () => {
      document.querySelectorAll(".filters button").forEach(b => b.classList.remove("selected"));
      btn.classList.add("selected");
      state.range = btn.dataset.range;
      $("rangeLabel").textContent = dateLabel(state.range);
      if (state.range === "custom") { clearReport(); $("customRange").hidden = false; setStatus(""); }
      else { $("customRange").hidden = true; loadDashboard().catch(err => setStatus(err.message, true)); }
    });
  });


  $("refreshReport")?.addEventListener("click",loadDashboard);
  $("applyCustom").addEventListener("click", () => {
    const from = $("fromDate").value, to = $("toDate").value;
    if (!from || !to || from > to) { setStatus("Select a valid custom date range.", true); return; }
    state.range = "custom";
    loadDashboard().catch(err => setStatus(err.message, true));
  });

  function androidLabel(api) {
    const versions = {21:"5.0",22:"5.1",23:"6",24:"7.0",25:"7.1",26:"8.0",27:"8.1",28:"9",29:"10",30:"11",31:"12",32:"12L",33:"13",34:"14",35:"15",36:"16",37:"17"};
    if (!api) return "Unknown";
    return (Object.hasOwn(versions,api) ? "Android " + versions[api] + " · " : "") + "API " + api;
  }

  function breakdown(title, values) {
    const counts = new Map();
    for (const value of values) counts.set(value,(counts.get(value)||0)+1);
    const rows = [...counts].sort((a,b)=>b[1]-a[1]).map(([label,n])=>
      '<div class="row"><span>'+escapeHtml(label)+'</span><b>'+n+'</b></div>').join("");
    return '<article><h2>'+title+'</h2>'+rows+'</article>';
  }

  const timeFmt = new Intl.DateTimeFormat("en-IN",{timeZone:"Asia/Kolkata",day:"numeric",month:"short",year:"numeric",hour:"numeric",minute:"2-digit",hour12:true});
  function renderUsers(users,activeIds,newUsers,from,to,limited) {
    const cards = [["Total",users.length],["New",newUsers],["Active",activeIds.size]]
      .map(([name,count])=>'<div><small>'+name+'</small><b>'+count+'</b></div>').join("");
    const details = users.map((u,i)=>{
      const seen = u.last_seen instanceof Date && Number.isFinite(+u.last_seen) ? timeFmt.format(u.last_seen)+" IST" : "Unknown";
      const fresh = u.created_at >= from && u.created_at < to;
      const active = activeIds.has(u.install_id);
      return '<div class="details"><b>Install '+(i+1)+'</b> '+
        (fresh ? '<span class="flag">New</span> ' : '')+
        (active ? '<span class="flag">Active</span>' : '')+
        '<small>App '+escapeHtml(u.app_version||"Unknown")+' · '+escapeHtml(androidLabel(u.android_version))+'</small>'+
        '<small>Last seen · '+seen+'</small></div>';
    }).join("");
    $("userReport").innerHTML = '<div class="cards">'+cards+'</div>'+
      '<p>Counts are based on installations. Reinstalls can count again. New means first reported in this period. Active means the app or a tool was opened during this period.</p>'+
      (limited ? '<p>Partial counts from the latest 500 records per query.</p>' : '')+
      (users.length ? '<div class="grid">'+breakdown("App versions",users.map(u=>u.app_version||"Unknown"))+
        breakdown("Android versions",users.map(u=>androidLabel(u.android_version)))+'</div>'+
        '<article><h2>All installations</h2><small>Most recently seen first · Latest known versions</small>'+details+'</article>'
        : '<article>No preview installations reported yet.</article>');
  }

  function displayTab() {
    const users = window.location.hash === "#users";
    $("title").textContent = users ? "Users" : "Dashboard";
    $("overview").hidden = users;
    $("userReport").hidden = !users;
    document.querySelectorAll("nav a[data-tab]").forEach(a=>{
      const selected = a.dataset.tab === (users ? "users" : "dashboard");
      a.classList.toggle("on",selected);
      if (selected) a.setAttribute("aria-current","page");
      else a.removeAttribute("aria-current");
    });
    window.scrollTo(0,0);
  }
  window.addEventListener("hashchange",displayTab);
  displayTab();

  setAuthed(false);
  $("loginBtn").disabled = true;
  bootstrap().finally(() => { $("loginBtn").disabled = false; });
})();