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
    for (const id of ["subscriptionsReport","plansReport","analyticsReport","userReport","toolAnalytics","categoryAnalytics","recentActivity","reportNote"]) if ($(id)) $(id).textContent = "";
  }
  let adminAuthorized = false;
  const onAds = () => window.location.hash === "#ads" && !!$("adsPanel");
  function switchGroup(path,formats,prefix,button,message,isOpen=onAds) {
    let adsRequest=0, savedAds=null;
    const adInput = key => $(prefix+key);
    function dirtyAds() {
      return savedAds && formats.some(k=>adInput(k).checked !== savedAds[k]);
    }
    function resetAds() {
      ++adsRequest;
      savedAds = null;
      if (!$(button)) return;
      $(button).disabled = true;
      $(message).textContent = "";
      for (const k of formats) {
        adInput(k).disabled = true;
        adInput(k).checked = false;
      }
    }
    async function syncAds(write=false) {
      if (!$(button) || !adminAuthorized || !isOpen() || !state.idToken || (write && !dirtyAds())) return;
      const seq = ++adsRequest;
      const msg = $(message);
      const req = {cache:"no-store",headers:{Authorization:"Bearer "+state.idToken}};
      let url = "https://firestore.googleapis.com/v1/projects/"+FIREBASE.projectId+"/databases/"+FIREBASE.databaseId+"/documents/preview_controls/"+path;
      if (write) {
        url += savedAds.version ? "?currentDocument.updateTime="+encodeURIComponent(savedAds.version) : "?currentDocument.exists=false";
        req.method = "PATCH";
        req.headers["Content-Type"] = "application/json";
        const fields = {};
        for (const k of formats) fields[k] = {booleanValue:adInput(k).checked};
        req.body = JSON.stringify({fields});
      }
      savedAds = null;
      $(button).disabled = true;
      formats.forEach(k=>adInput(k).disabled=true);
      msg.textContent = write ? "Saving…" : "Loading settings…";
      try {
        const res = await fetch(url,req);
        const missing = !write && res.status === 404;
        const doc = missing ? null : await res.json();
        if (seq !== adsRequest) return;
        if (!missing && !res.ok) {
          msg.textContent = [401,403].includes(res.status) ? "Access denied. Sign in again with an active admin account." :
            [409,412].includes(res.status) || doc?.error?.status==="FAILED_PRECONDITION" ? "Settings changed elsewhere. Refresh before editing." : "Request failed. Refresh to check current settings.";
          return;
        }
        if (!missing && (!doc?.updateTime || Object.keys(doc.fields||{}).length!==formats.length ||
            formats.some(k=>typeof doc.fields[k]?.booleanValue!=="boolean"))) throw Error();
        savedAds = {version:doc?.updateTime};
        for (const k of formats) {
          adInput(k).checked = savedAds[k] = missing || doc.fields[k].booleanValue;
          adInput(k).disabled = false;
        }
        msg.textContent = missing ? "Using app defaults. No changes saved yet." : write ? "Saved to Firestore. Check sync on your phone." : "Saved settings loaded.";
      } catch {
        if (seq === adsRequest) msg.textContent = "Could not verify settings. Refresh to try again.";
      }
    }
    if ($(button)) {
      $(button).addEventListener("click",()=>syncAds(true));
      for (const k of formats) adInput(k).addEventListener("change",()=>{
        $(button).disabled = !dirtyAds();
        $(message).textContent = dirtyAds() ? "Unsaved changes" : "No changes";
      });
    }
    return {load:()=>syncAds(),reset:resetAds};
  }
  const groupsToSync = [
    switchGroup("ads",["banner","interstitial","rewarded"],"ad-","saveAds","adsMessage"),
    switchGroup("banners",["home","tabs","settings"],"promo-","savePromos","promoMessage")
  ];
  function resetAds() { groupsToSync.forEach(group=>group.reset()); }
  function syncAds() { return Promise.all(groupsToSync.map(group=>group.load())); }
  function setAuthed(authed) {
    adminAuthorized = authed;
    if (!authed) clearDownloads(); else if (onDownloads()) loadDownloads();
    if (!authed) clearUpdates(); else if (onUpdates()) loadUpdates();
    if (!authed) resetFeedback();
    else if (onFeedback()) loadFeedback();
    if (!authed) clearCatalog();
    else if (onTools()) syncCatalog();
    if (!authed) resetAds();
    else if (onAds()) syncAds();
    if (!authed) {
      clearReport();

    }
    $("loginView").hidden = authed;
    document.querySelector("nav").style.display = authed ? "" : "none";
    $("dashboardView").hidden = !authed;
    $("account").hidden = !authed;
    $("account").open = false;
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

  async function runQuery(collectionId, from, to, orderField = "timestamp", limit = 500) {
    if (!state.idToken) throw new Error("Session expired");
    const structuredQuery = {
      from: [{ collectionId }],
      orderBy: [{ field: { fieldPath: orderField }, direction: "DESCENDING" }],
      limit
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
      .map(x => ({ ...docToObject(x.document), name: x.document.name, version: x.document.updateTime }));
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
    if (id!=="recentActivity") {
      const max = Math.max(1,...rows.map(r=>parseInt(r.action,10)||0));
      box.innerHTML=rows.slice(0,5).map(r=>{
        const n = parseInt(r.action,10)||0;
        const label = id==="categoryAnalytics" ? categories.get(r.tool_name)||r.tool_name : r.tool_name;
        return '<div class="rank"><span>'+escapeHtml(label)+'</span><i style="width:'+100*n/max+'%"></i><b>'+n+'</b></div>';
      }).join("");
      return;
    }
    box.innerHTML = rows.slice(0, 6).map(r => {
      const when = r.timestamp instanceof Date ? timeFmt.format(r.timestamp) : "—";
      const type = r.event_name||r.type||r.event||"Event";
      const icon = /tool/.test(type) ? "tools" : /install/.test(type) ? "download" : "phone";
      const label = String(type).replaceAll("_"," ").replace(/^./,c=>c.toUpperCase());
      return '<div class="event"><svg aria-hidden="true"><use href="#i-'+icon+'"/></svg><span>'+escapeHtml(label)+(r.tool_name?" · "+escapeHtml(r.tool_name):"")+'</span><small>'+escapeHtml(when)+'</small></div>';
    }).join("");
  }

  function escapeHtml(s) {
    return String(s ?? "").replace(/[&<>"']/g, c => ({ "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;" }[c]));
  }

  async function loadDashboard() {
    clearReport();
    const request = reportRequest;
    const preview = $("reportSource").value === "preview";
    const source = preview ? "Preview" : "Production";
    const prefix = preview ? "preview_" : "";
    if (state.range === "custom" && (!$("fromDate").value || !$("toDate").value || $("fromDate").value > $("toDate").value)) {
      setCard("reportNote","Select a valid date range and tap Apply.");
      return;
    }
    setCard("reportNote","Loading " + source + "…");
    setStatus("");
    const [from, to] = state.range === "custom"
      ? [new Date($("fromDate").value + "T00:00:00+05:30"), new Date(new Date($("toDate").value + "T00:00:00+05:30").getTime() + 86400000)]
      : rangeBounds(state.range);

    let users, events, plans;
    try {
      [users, events, plans] = await Promise.all([
      runQuery(prefix+"analytics_users", null, null, "last_seen"),
      runQuery(prefix+"analytics_events", from, to),
      preview ? runQuery("preview_plan_status",null,null,"reported_at").catch(()=>null) : null
      ]);
    } catch (error) {
      if (request === reportRequest) setCard("reportNote",source + " unavailable. " + error.message);
      return;
    }
    if (request !== reportRequest) return;
    setCard("lastVersion",users[0]?.app_version || "—");
    const limited = users.length >= 500 || events.length >= 500;
    setCard("reportNote",limited ? "Partial results · 500 record limit" : !events.length ? "No events in this period" : "");
    const newUsers = users.filter(u => u.created_at instanceof Date && u.created_at >= from && u.created_at < to).length;
    const activeIds = new Set(
      events.map(e => e.install_id || e.user_id || e.uid).filter(Boolean)
    );
    renderUsers(users,activeIds,newUsers,from,to,limited);
    if (preview) {
      renderPlans(users,activeIds,plans || [],plans===null);
      renderSubscriptions(users,activeIds,plans);
    }
    const toolEvents = events.filter(e => ["tool_opened", "tool_used", "tool_action"].includes(e.event_name || e.type));
    renderAnalytics(toolEvents.filter(e=>(e.event_name || e.type)==="tool_opened"),from,to,events.length>=500);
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

  const sourceSelect = $("reportSource");
  const querySource = new URL(location.href).searchParams.get("source");
  let preferred = (querySource || sessionStorage.getItem("aps_report_source")) === "live" ? "live" : "preview";
  sourceSelect.value = preferred;
  sourceSelect.addEventListener("change",()=>{
    preferred = sourceSelect.value;
    sessionStorage.setItem("aps_report_source",preferred);
    const url = new URL(location.href);
    url.searchParams.set("source",preferred);
    history.replaceState(null,"",url.href);
    loadDashboard();
  });
  $("period").addEventListener("change",()=>{
    state.range = $("period").value;
    $("customRange").hidden = state.range!=="custom";
    if (state.range==="custom") { clearReport(); setStatus(""); }
    else loadDashboard();
  });
    $("refreshReport")?.addEventListener("click",()=>onDownloads()?loadDownloads():onUpdates()?loadUpdates():onFeedback()?loadFeedback():onTools()?syncCatalog():onAds()?syncAds():loadDashboard());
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
        : '<article>No installations reported yet.</article>');
  }

  // PreviewReports.kt catalogue. Keep zero-use tools visible for comparison.
  const catalogue = new Map([
    ["Photo Compressor","IMAGE_TOOLS"],
    ["Image Resizer","IMAGE_TOOLS"],
    ["Image Cropper","IMAGE_TOOLS"],
    ["Image Converter","IMAGE_TOOLS"],
    ["Image Rotate","IMAGE_TOOLS"],
    ["Image Flip","IMAGE_TOOLS"],
    ["Image Watermark","IMAGE_TOOLS"],
    ["Image Metadata Viewer","IMAGE_TOOLS"],
    ["Image Metadata Remover","IMAGE_TOOLS"],
    ["Image Merger","IMAGE_TOOLS"],
    ["PDF Unlock","PDF_TOOLS"],
    ["PDF Password Protect","PDF_TOOLS"],
    ["PDF Watermark","PDF_TOOLS"],
    ["PDF Reorder","PDF_TOOLS"],
    ["PDF Rotate","PDF_TOOLS"],
    ["PDF Page Extractor","PDF_TOOLS"],
    ["PDF Compressor","PDF_TOOLS"],
    ["PDF to Image","PDF_TOOLS"],
    ["PDF Splitter","PDF_TOOLS"],
    ["PDF Merger","PDF_TOOLS"],
    ["Image to PDF Converter","PDF_TOOLS"],
    ["Scan History","QR_SCANNER"],
    ["Contact QR Generator","QR_SCANNER"],
    ["QR Scanner from Image","QR_SCANNER"],
    ["Wi-Fi QR Generator","QR_SCANNER"],
    ["Barcode Scanner","QR_SCANNER"],
    ["Barcode Generator","QR_SCANNER"],
    ["QR Code Generator & Scanner","QR_SCANNER"],
    ["GST Calculator","FINANCE_BUSINESS"],
    ["Loan / EMI Calculator","FINANCE_BUSINESS"],
    ["Discount Calculator","FINANCE_BUSINESS"],
    ["Bill Splitter & Tip Calculator","FINANCE_BUSINESS"],
    ["Age Calculator","DAILY_UTILITIES"],
    ["Unit Converter","DAILY_UTILITIES"],
    ["Digital Tally Counter","DAILY_UTILITIES"],
    ["Percentage Calculator","MATH_EDUCATION"],
    ["Profit & Loss Calculator","FINANCE_BUSINESS"],
    ["CGPA to Percentage Calculator","MATH_EDUCATION"],
    ["Fuel Cost & Mileage Planner","FINANCE_BUSINESS"],
    ["Day Finder","DAILY_UTILITIES"],
    ["World Clock / Timezone Difference","DAILY_UTILITIES"],
    ["Notes & Word Counter","FINANCE_BUSINESS"],
    ["Event Countdown Timer","DAILY_UTILITIES"],
    ["Prime Number & Factor Finder","MATH_EDUCATION"],
    ["Inflation & Purchasing Power","FINANCE_BUSINESS"],
    ["Simple Tip & Round-Up Calculator","FINANCE_BUSINESS"],
    ["Aspect Ratio Calculator","MATH_EDUCATION"],
    ["Multiplication Table Generator","MATH_EDUCATION"],
    ["Factorial & Even/Odd Checker","MATH_EDUCATION"],
    ["Leap Year Checker","DAILY_UTILITIES"],
    ["Sleep Cycle Calculator","DAILY_UTILITIES"]
  ]);
  const categories = new Map(Object.entries({
    DAILY_UTILITIES:"Daily Utility", MATH_EDUCATION:"Math & Education",
    IMAGE_TOOLS:"Image Tools", PDF_TOOLS:"PDF Tools",
    FINANCE_BUSINESS:"Finance & Business", QR_SCANNER:"QR & Scanner"
  }));

  function trendingTools(events, from, to, partial) {
    const start = +from, end = Math.min(+to, Date.now());
    const middle = start + (end-start)/2;
    const box = body => '<article id="trendingTools"><h2>Trending tools</h2>'+body+'</article>';
    if (partial) return box('<p>Too many events for a reliable comparison. Select a shorter range.</p>');
    const counts = new Map();
    for (const e of events) {
      const t = +e.timestamp;
      if (!(e.timestamp instanceof Date && t>=start && t<end) || !catalogue.has(e.tool_name)) continue;
      const row = counts.get(e.tool_name) || {name:e.tool_name,early:0,late:0,devices:new Set()};
      if (t < middle) row.early++;
      else {
        row.late++;
        if (e.install_id) row.devices.add(e.install_id);
      }
      counts.set(row.name,row);
    }
    if (!counts.size) return box('<p>No recorded tool opens for this period.</p>');
    const change = r=>r.late-r.early;
    const rows = [...counts.values()].filter(r=>change(r)>0)
      .sort((a,b)=>change(b)-change(a) || b.late-a.late || a.name.localeCompare(b.name)).slice(0,5);
    const stamp = t=>new Date(t).toLocaleString("en-IN",{day:"numeric",month:"short",hour:"numeric",minute:"2-digit",timeZone:"Asia/Kolkata"});
    return box('<p>Top increases in tool opens. The selected period is split into two equal halves at '+stamp(middle)+' IST. Repeat opens count.</p>'+
      (rows.length ? rows.map(r=>'<div class="metric"><div><strong>'+escapeHtml(r.name)+'</strong><b>+'+change(r)+'</b></div><small>'+
        r.early+' → '+r.late+' opens · '+r.devices.size+' active '+(r.devices.size===1?'install':'installs')+' in the second half</small></div>').join("") :
        '<p>No tool had more opens in the second half.</p>'));
  }

  function renderAnalytics(events, from, to, partial) {
    const root = $("analyticsReport");
    if (!root) return;
    const tools = new Map(), groups = new Map(), days = new Map(), installs = new Set();
    const row = label => ({label, opens:0, ids:new Set()});
    const groupName = key => categories.get(key) || "Other";
    for (const [name,key] of catalogue) {
      tools.set(name,{...row(name),category:groupName(key)});
      groups.set(groupName(key),row(groupName(key)));
    }
    const day = date => Math.floor((+date + 19800000)/86400000);
    const first = day(from), last = day(+to-1);
    if (last-first < 366) {
      for (let i=first; i<=last; i++) days.set(i,row(i));
    }
    for (const event of events) {
      const name = String(event.tool_name || "Unknown tool");
      const category = groupName(catalogue.get(name) || event.category);
      const id = event.install_id;
      if (id) installs.add(id);
      if (!tools.has(name)) tools.set(name,{...row(name),category});
      if (!groups.has(category)) groups.set(category,row(category));
      const buckets = [tools.get(name),groups.get(category)];
      if (event.timestamp instanceof Date && Number.isFinite(+event.timestamp)) {
        const key = day(event.timestamp);
        if (!days.has(key)) days.set(key,row(key));
        buckets.push(days.get(key));
      }
      for (const bucket of buckets) {
        bucket.opens++;
        if (id) bucket.ids.add(id);
      }
    }
    const rank = (a,b)=>b.opens-a.opens || a.label.localeCompare(b.label);
    const sorted = [...tools.values()].sort(rank);
    const used = sorted.filter(x=>x.opens).length;
    const summary = [["Tool opens",events.length],["Active installs",installs.size],["Tools opened",used+" / "+tools.size]];
    const bars = rows => {
      const max = Math.max(1,...rows.map(r=>r.opens));
      return rows.map(r=>'<div class="metric"><div><strong>'+escapeHtml(r.label)+'</strong><b>'+r.opens+'</b></div>'+
        '<small>'+(r.category ? escapeHtml(r.category)+' · ' : '')+r.ids.size+(r.ids.size===1?' install':' installs')+'</small>'+
        '<div class="track"><i style="width:'+100*r.opens/max+'%"></i></div></div>').join("");
    };
    const dates = [...days.values()].sort((a,b)=>b.label-a.label).map(r=>({...r,
      label:new Date(r.label*86400000).toLocaleDateString("en-IN",{day:"numeric",month:"short",year:"numeric",timeZone:"UTC"})}));
    root.innerHTML = '<div class="summary">'+summary.map(([k,v])=>'<div><small>'+k+'</small><b>'+v+'</b></div>').join("")+'</div>'+
      '<p>Each tool opening counts once. Repeat opens on the same installation count as one active install.</p>'+
      (partial?'<p>Only the latest 500 events are included. Select a shorter period for more detail.</p>':"")+
      (events.length?"":'<p>No tools opened in this period.</p>')+
      trendingTools(events,from,to,partial)+
      '<article><h2>Opens by category</h2>'+bars([...groups.values()].sort(rank))+'</article>'+
      '<article><details><summary>Daily opens · IST'+(last-first>=366?' · Active days only':'')+'</summary>'+bars(dates)+'</details></article>'+
      '<article><h2>Tool rankings</h2><input id="toolFilter" type="search" placeholder="Search tools or categories" aria-label="Search tools or categories">'+
      '<label><input type="checkbox" id="onlyUsed"> Opened tools only</label><div id="ranking"></div></article>';
    function filterRows() {
      const term = $("toolFilter").value.trim().toLowerCase();
      const rows = sorted.filter(r=>(!$("onlyUsed").checked || r.opens) && (r.label+" "+r.category).toLowerCase().includes(term));
      $("ranking").innerHTML = bars(rows) || "<p>No matching tools.</p>";
    }
    $("toolFilter").addEventListener("input",filterRows);
    $("onlyUsed").addEventListener("change",filterRows);
    filterRows();
  }

  function renderPlans(users, activeIds, plans, failed) {
    const root = $("plansReport");
    if (!root) return;
    const index = new Map(plans.map(p=>[p.name.split("/").pop(),p]));
    const tiers = ["Free","PRO","Unknown"];
    const rows = users.map((u,i)=>{
      const entry = index.get(u.install_id);
      const date = entry?.reported_at;
      const valid = date instanceof Date && Number.isFinite(+date);
      const tier = valid && tiers.includes(entry.tier) ? entry.tier : "Unknown";
      return {number:i+1, tier, active:activeIds.has(u.install_id),
        reported:valid ? timeFmt.format(date)+" IST" : "No report",
        version:u.app_version || "Unknown"};
    });
    const cards = tiers.map(tier=>{
      const items = rows.filter(r=>r.tier===tier);
      return '<div><small>'+tier+'</small><b>'+items.length+'</b><small>'+items.filter(r=>r.active).length+' active</small></div>';
    }).join("");
    root.innerHTML = '<div class="summary">'+cards+'</div>'+
      '<p>Latest status reported by each installation. Dates filter activity only. These reports do not verify purchases or grant PRO.</p>'+
      (failed?'<p role="alert">Plan data unavailable. Refresh to retry.</p>':
        '<p>Unknown means no confirmed status was shared. It is excluded from Free and PRO.</p>')+
      (plans.length>=500?'<p>Only the latest 500 plan reports are included.</p>':'')+
      '<article><h2>Installation status</h2><label>Show <select id="planFilter"><option>All</option><option>Free</option><option>PRO</option><option>Unknown</option></select></label><div id="planRows"></div></article>';
    function filter() {
      const value = $("planFilter").value;
      $("planRows").innerHTML = rows.filter(r=>!value||value==="All"||r.tier===value).map(r=>
        '<div class="row"><b>Install '+r.number+' · '+r.tier+(r.active?' · Active':'')+'</b><small>App '+escapeHtml(r.version)+'<br>Plan status · '+escapeHtml(r.reported)+'</small></div>').join("") || '<p>No matching installations.</p>';
    }
    $("planFilter").addEventListener("change",filter);
    filter();
  }

  function setupSimulation() {
    const term = $("simTerm"), action = $("simAction");
    const draw = () => {
      const monthly = term.value !== "yearly";
      const now = new Date();
      const target = new Date(+now + 19800000);
      const originalDay = target.getUTCDate();
      target.setUTCDate(1);
      target.setUTCMonth(target.getUTCMonth() + (monthly ? 1 : 12));
      const end = new Date(+target);
      end.setUTCMonth(end.getUTCMonth()+1,0);
      target.setUTCDate(Math.min(originalDay,end.getUTCDate()));
      const when = timeFmt.format(new Date(+target-19800000))+" IST";
      const cases = new Map([
        ["start","Active · PRO enabled. Example next renewal on "+when+"."],
        ["cancel","Renewal off · PRO stays active until "+when+"."],
        ["pending","Payment pending · No new PRO access until confirmation."],
        ["grace","Grace period · PRO remains active while payment is retried."],
        ["hold","Account on hold · PRO access paused until recovery."],
        ["expired","Expired · PRO access has ended."]
      ]);
      $("simResult").textContent = (monthly?"Monthly":"Yearly")+" · "+(cases.get(action.value)||cases.get("start"));
    };
    term.addEventListener("change",draw);
    action.addEventListener("change",draw);
    draw();
  }
  function renderSubscriptions(users,activeIds,reports) {
    const root = $("subscriptionsReport");
    if (!root) return;
    const byId = new Map((reports || []).map(p=>[p.name.split("/").pop(),p]));
    const labels = new Map([["ACTIVE","Active"],["GRACE","Grace period"],["HOLD","On hold"],["PENDING","Pending"],["EXPIRED","Expired"],["FREE","Free"],["UNKNOWN","Unknown"]]);
    const items = users.map((u,i)=>{
      const p = byId.get(u.install_id);
      const valid = p?.reported_at instanceof Date && Number.isFinite(+p.reported_at);
      const status = valid ? labels.get(p.state) || "Not shared" : "Not shared";
      const expiry = Number.isSafeInteger(p?.expires_ms) && p.expires_ms>0 && p.expires_ms<253402300800000 ? p.expires_ms : null;
      const paid = ["Active","Grace period"].includes(status);
      return {number:i+1,status,active:activeIds.has(u.install_id),paid,
        term:p?.term==="monthly"?"Monthly":p?.term==="yearly"?"Yearly":"—",
        renewal:p?.renewal==="off"?"Off":p?.renewal==="on"?"On":"—",
        expiry, reported:valid ? timeFmt.format(p.reported_at)+" IST" : "—"};
    });
    const now = Date.now();
    const due = r=>r.paid && r.expiry>now && r.expiry<=now+7*86400000;
    const stale = r=>r.paid && r.expiry && r.expiry<=now;
    const cards = [["Active or grace",items.filter(r=>r.paid).length],["Due in 7 days",items.filter(due).length],["Pending or hold",items.filter(r=>["Pending","On hold"].includes(r.status)).length]];
    const filters = ["All","Due in 7 days","Renewal off",...labels.values(),"Not shared"];
    const options = values=>values.map(v=>'<option>'+v+'</option>').join("");
    root.innerHTML = (reports ? '<div class="summary">'+cards.map(([label,n])=>'<div><small>'+label+'</small><b>'+n+'</b></div>').join("")+'</div>' : '<p role="alert">Subscription reports unavailable. Try Refresh.</p>')+
      '<p>Latest device reports only. Dates filter activity, not subscription status. Due dates may change after renewal. No billing actions are available here.</p>'+
      (reports?.length>=500?'<p>Showing up to 500 reports.</p>':'')+
      '<article><h2>Subscriptions</h2><div class="selectors"><label>Status<select id="subStatus">'+options(filters)+'</select></label><label>Term<select id="subTerm">'+options(["All","Monthly","Yearly"])+'</select></label></div>'+
      '<label><input type="checkbox" id="subActive"> Active in selected period only</label><p id="subCount"></p><div id="subRows"></div></article>'+
      '<article><h2>Test a subscription</h2><p>Example only. This does not change any account, payment or report.</p>'+
      '<div class="selectors"><label>Term<select id="simTerm"><option value="monthly">Monthly</option><option value="yearly">Yearly</option></select></label>'+
      '<label>Scenario<select id="simAction"><option value="start">Start</option><option value="cancel">Renewal off</option><option value="pending">Pending</option><option value="grace">Grace period</option><option value="hold">On hold</option><option value="expired">Expired</option></select></label></div><p id="simResult" role="status"></p></article>';
    function filterSubscriptions() {
      const state = $("subStatus").value || "All", term = $("subTerm").value || "All";
      const filtered = items.filter(r=>(!$("subActive").checked || r.active) && (term==="All" || r.term===term) &&
        (state==="All" || state===r.status || (state==="Renewal off" && r.renewal==="Off") || (state==="Due in 7 days" && due(r))));
      $("subCount").textContent = reports ? filtered.length+" of "+items.length+" installations" : "";
      $("subRows").innerHTML = reports ? filtered.map(r=>
        '<details><summary>Install '+r.number+' · '+r.status+(r.term!=="—"?" · "+r.term:"")+'</summary>'+
        (stale(r)?'<p>Reported end date has passed. Sync again to check status.</p>':'')+
        (r.status==="Not shared"?'<p>Enable subscription details in Preview settings to report status.</p>':'')+
        '<dl><dt>Auto-renew</dt><dd>'+r.renewal+'</dd><dt>Period ends</dt><dd>'+(r.expiry?timeFmt.format(r.expiry)+" IST":"—")+'</dd><dt>Last report</dt><dd>'+r.reported+'</dd></dl></details>').join("") : "";
    }
    for (const id of ["subStatus","subTerm","subActive"]) $(id).addEventListener("change",filterSubscriptions);
    filterSubscriptions();
    setupSimulation();
  }

  const toolRows = [["PHOTO_COMPRESSOR","Photo Compressor","IMAGE_TOOLS"],
    ["IMAGE_RESIZER","Image Resizer","IMAGE_TOOLS"],
    ["IMAGE_CROPPER","Image Cropper","IMAGE_TOOLS"],
    ["IMAGE_CONVERTER","Image Converter","IMAGE_TOOLS"],
    ["IMAGE_ROTATE","Image Rotate","IMAGE_TOOLS"],
    ["IMAGE_FLIP","Image Flip","IMAGE_TOOLS"],
    ["IMAGE_WATERMARK","Image Watermark","IMAGE_TOOLS"],
    ["IMAGE_METADATA_VIEWER","Image Metadata Viewer","IMAGE_TOOLS"],
    ["IMAGE_METADATA_REMOVER","Image Metadata Remover","IMAGE_TOOLS"],
    ["IMAGE_MERGER","Image Merger","IMAGE_TOOLS"],
    ["PDF_UNLOCK","PDF Unlock","PDF_TOOLS"],
    ["PDF_PROTECT","PDF Password Protect","PDF_TOOLS"],
    ["PDF_WATERMARK","PDF Watermark","PDF_TOOLS"],
    ["PDF_REORDER","PDF Reorder","PDF_TOOLS"],
    ["PDF_ROTATE","PDF Rotate","PDF_TOOLS"],
    ["PDF_EXTRACTOR","PDF Page Extractor","PDF_TOOLS"],
    ["PDF_COMPRESSOR","PDF Compressor","PDF_TOOLS"],
    ["PDF_TO_IMAGE","PDF to Image","PDF_TOOLS"],
    ["PDF_SPLITTER","PDF Splitter","PDF_TOOLS"],
    ["PDF_MERGER","PDF Merger","PDF_TOOLS"],
    ["IMAGE_TO_PDF","Image to PDF Converter","PDF_TOOLS"],
    ["SCAN_HISTORY","Scan History","QR_SCANNER"],
    ["CONTACT_QR_GENERATOR","Contact QR Generator","QR_SCANNER"],
    ["QR_IMAGE_SCANNER","QR Scanner from Image","QR_SCANNER"],
    ["WIFI_QR_GENERATOR","Wi-Fi QR Generator","QR_SCANNER"],
    ["BARCODE_SCANNER","Barcode Scanner","QR_SCANNER"],
    ["BARCODE_GENERATOR","Barcode Generator","QR_SCANNER"],
    ["QR_CODE_TOOL","QR Code Generator & Scanner","QR_SCANNER"],
    ["GST_CALCULATOR","GST Calculator","FINANCE_BUSINESS"],
    ["LOAN_EMI_CALCULATOR","Loan / EMI Calculator","FINANCE_BUSINESS"],
    ["DISCOUNT_CALCULATOR","Discount Calculator","FINANCE_BUSINESS"],
    ["SPLIT_BILL","Bill Splitter & Tip Calculator","FINANCE_BUSINESS"],
    ["AGE_CALCULATOR","Age Calculator","DAILY_UTILITIES"],
    ["UNIT_CONVERTER","Unit Converter","DAILY_UTILITIES"],
    ["TALLY_COUNTER","Digital Tally Counter","DAILY_UTILITIES"],
    ["PERCENTAGE_CALCULATOR","Percentage Calculator","MATH_EDUCATION"],
    ["PROFIT_LOSS_CALCULATOR","Profit & Loss Calculator","FINANCE_BUSINESS"],
    ["CGPA_PERCENTAGE_CALCULATOR","CGPA to Percentage Calculator","MATH_EDUCATION"],
    ["FUEL_COST_PLANNER","Fuel Cost & Mileage Planner","FINANCE_BUSINESS"],
    ["DAY_FINDER","Day Finder","DAILY_UTILITIES"],
    ["WORLD_CLOCK","World Clock / Timezone Difference","DAILY_UTILITIES"],
    ["NOTES_COUNTER","Notes & Word Counter","FINANCE_BUSINESS"],
    ["EVENT_COUNTDOWN","Event Countdown Timer","DAILY_UTILITIES"],
    ["PRIME_FACTOR_FINDER","Prime Number & Factor Finder","MATH_EDUCATION"],
    ["INFLATION_CALCULATOR","Inflation & Purchasing Power","FINANCE_BUSINESS"],
    ["TIP_CALCULATOR","Simple Tip & Round-Up Calculator","FINANCE_BUSINESS"],
    ["ASPECT_RATIO_CALCULATOR","Aspect Ratio Calculator","MATH_EDUCATION"],
    ["MULTIPLICATION_TABLE","Multiplication Table Generator","MATH_EDUCATION"],
    ["FACTORIAL_EVEN_ODD","Factorial & Even/Odd Checker","MATH_EDUCATION"],
    ["LEAP_YEAR_CHECKER","Leap Year Checker","DAILY_UTILITIES"],
    ["SLEEP_CYCLE_CALCULATOR","Sleep Cycle Calculator","DAILY_UTILITIES"]];
  const onTools = () => window.location.hash === "#tools" && !!$("toolsPanel");
  function filterTools() {
    const query = $("findTool").value.trim().toLowerCase();
    let count = 0;
    for (const [cat,title] of categories) {
      const section = $("section-"+cat);
      let hits = 0;
      for (const [id,name,group] of toolRows) {
        if (group !== cat) continue;
        const show = !query || [title,name].some(value=>(" "+value.toLowerCase()).includes(" "+query));
        $("row-"+id).hidden = !show;
        if (show) hits++;
      }
      section.hidden = !hits;
      if (query) section.open = !!hits;
      count += hits;
    }
    $("toolsCount").textContent = query ? count+" matches" : "51 tools · 6 categories";
  }
  const controls = new Map();
  let savedCatalog = null, catalogRequest = 0, catalogBusy = false;
  function catalogToggle(key, name) {
    const label = document.createElement("label");
    const input = document.createElement("input");
    input.type = "checkbox";
    input.disabled = true;
    input.addEventListener("change",()=>paintCatalog());
    controls.set(key,input);
    label.append(input,name);
    return label;
  }
  function hiddenKeys() {
    return [...controls].filter(([,input])=>!input.checked).map(([key])=>key).sort();
  }
  function paintCatalog(note="") {
    const ready = !!savedCatalog && !catalogBusy;
    let total = 0;
    for (const [cat,title] of categories) {
      const parent = controls.get(cat);
      parent.disabled = !ready;
      const rows = toolRows.filter(r=>r[2]===cat);
      let n = 0;
      for (const [id] of rows) {
        const input = controls.get(id);
        input.disabled = !ready || !parent.checked;
        $("row-"+id).classList.toggle("muted",!parent.checked);
        if (parent.checked && input.checked) n++;
      }
      total += n;
      $("heading-"+cat).textContent = title+" · "+(savedCatalog ? (parent.checked ? n+"/"+rows.length : "Off") : "—");
    }
    const dirty = ready && JSON.stringify(hiddenKeys())!==savedCatalog.original;
    $("saveTools").disabled = !dirty || total<4;
    $("visibility").textContent = savedCatalog ? total+" of 51 enabled" : "Visibility unconfirmed";
    $("toolsMessage").textContent = note || (total<4 ? "Keep at least 4 tools enabled." : dirty ? "Unsaved changes" : "No changes");
  }
  function clearCatalog() {
    ++catalogRequest;
    savedCatalog = null;
    catalogBusy = false;
    if (!$("saveTools")) return;
    controls.forEach(input=>input.checked=false);
    paintCatalog(" ");
  }
  async function syncCatalog(write=false) {
    if (!$("saveTools") || !adminAuthorized || !state.idToken || !onTools() || catalogBusy) return;
    if (write && (!savedCatalog || $("saveTools").disabled)) return;
    const seq = ++catalogRequest;
    const request = {cache:"no-store",headers:{Authorization:"Bearer "+state.idToken}};
    let url = "https://firestore.googleapis.com/v1/projects/"+FIREBASE.projectId+"/databases/"+FIREBASE.databaseId+"/documents/preview_controls/catalog";
    if (write) {
      url += savedCatalog.version ? "?currentDocument.updateTime="+encodeURIComponent(savedCatalog.version) : "?currentDocument.exists=false";
      request.method = "PATCH";
      request.headers["Content-Type"]="application/json";
      request.body=JSON.stringify({fields:{hidden:{arrayValue:{values:hiddenKeys().map(stringValue=>({stringValue}))}}}});
    }
    catalogBusy = true;
    paintCatalog(write?"Saving…":"Loading settings…");
    try {
      const res = await fetch(url,request);
      const missing = !write && res.status===404;
      const doc = missing ? null : await res.json();
      if (seq!==catalogRequest) return;
      catalogBusy = false;
      if (!missing && !res.ok) {
        savedCatalog=null;
        paintCatalog([401,403].includes(res.status) ? "Access denied. Sign in again as an active admin." :
          [409,412].includes(res.status) || doc?.error?.status==="FAILED_PRECONDITION" ? "Changed elsewhere. Refresh before editing." : "Could not verify settings. Tap Refresh.");
        return;
      }
      if (!missing && (!doc?.updateTime || !doc.fields?.hidden?.arrayValue)) throw Error();
      const keys = (doc?.fields.hidden.arrayValue.values || []).map(v=>v.stringValue).sort();
      if (keys.some(k=>!controls.has(k))) throw Error();
      savedCatalog = {version:doc?.updateTime,original:JSON.stringify(keys)};
      controls.forEach((input,key)=>input.checked=!keys.includes(key));
      paintCatalog(missing?"Default settings. No overrides saved.":write?"Saved. Check Preview settings on the phone.":"Saved settings loaded.");
    } catch {
      if (seq!==catalogRequest) return;
      savedCatalog=null;
      catalogBusy=false;
      paintCatalog("Could not verify settings. Tap Refresh.");
    }
  }
  function buildTools() {
    for (const [cat,title] of categories) {
      const section = document.createElement("details");
      section.id = "section-"+cat;
      const heading = document.createElement("summary");
      heading.id = "heading-"+cat;
      heading.textContent = title+" · "+toolRows.filter(r=>r[2]===cat).length;
      section.append(heading,catalogToggle(cat,"Show category · "+title));
      for (const [id,name,group] of toolRows) {
        if (group !== cat) continue;
        const row = document.createElement("div");
        row.id = "row-"+id;
        row.append(catalogToggle(id,name));
        section.append(row);
      }
      $("toolsList").append(section);
    }
    $("findTool").addEventListener("input",filterTools);
    filterTools();
  }
  if ($("toolsPanel")) {
    buildTools();
    $("saveTools")?.addEventListener("click",()=>syncCatalog(true));
  }

  const onFeedback = ()=>location.hash==="#feedback" && !!$("feedbackPanel");
  const fbLabels = {new:"New",reviewed:"Reviewed",resolved:"Resolved"};
  let fbRows=[], fbSeq=0;
  function resetFeedback() {
    ++fbSeq;
    fbRows=[];
    if (!$("feedbackPanel")) return;
    $("fbKind").disabled=$("fbState").disabled=false;
    for (const id of ["fbList","fbNotice","fbCount"]) $(id).textContent="";
  }
  function showFeedback() {
    const kind=$("fbKind").value, status=$("fbState").value;
    const rows=fbRows.filter(r=>(!kind || kind===r.type) && (!status || status===r.status));
    $("fbCount").textContent=rows.length+" of "+fbRows.length+" reports · "+fbRows.filter(r=>r.status==="new").length+" new"+(fbRows.length===500?" · Latest 500 only":"");
    const root=$("fbList");
    root.textContent="";
    if (!rows.length) {
      root.textContent=fbRows.length?"No matching reports.":"No Preview feedback yet. In the app, open Settings → Send Feedback.";
      return;
    }
    for (const row of rows) {
      const card=document.createElement("article");
      const when=row.createdAt instanceof Date ? timeFmt.format(row.createdAt)+" IST" : "Unknown date";
      card.innerHTML='<h2><span>'+escapeHtml(row.rating)+'/5 ★</span>'+(row.type==="bug"?"Bug report":"Feedback")+' · '+fbLabels[row.status]+'</h2>'+
        '<small>'+escapeHtml(when)+' · App '+escapeHtml(row.appVersion)+'</small>'+
        '<p dir="auto" class="fbBody">'+escapeHtml(row.comment||"Rating only")+'</p>'+
        '<div class="fbActions"><select aria-label="Change status">'+Object.entries(fbLabels).map(([key,label])=>'<option value="'+key+'">'+label+'</option>').join("")+
        '</select><button type="button" class="primary" disabled>Save status</button></div>';
      const select=card.querySelector("select"), button=card.querySelector("button");
      select.value=row.status;
      select.addEventListener("change",()=>button.disabled=select.value===row.status);
      button.addEventListener("click",()=>saveFeedback(row,select.value));
      root.append(card);
    }
  }
  async function loadFeedback() {
    if (!adminAuthorized || !state.idToken || !onFeedback()) return;
    resetFeedback();
    const seq=fbSeq;
    $("fbNotice").textContent="Loading feedback…";
    try {
      const rows=await runQuery("preview_feedback",null,null,"createdAt");
      if (seq!==fbSeq) return;
      fbRows=rows;
      $("fbNotice").textContent="";
      showFeedback();
    } catch {
      if (seq===fbSeq) $("fbNotice").textContent="Unable to load feedback. Refresh or sign in again.";
    }
  }
  async function saveFeedback(row,status) {
    if (!adminAuthorized || !state.idToken || !onFeedback() || !fbRows.includes(row) ||
        !Object.prototype.hasOwnProperty.call(fbLabels,status) || status===row.status) return;
    const id=row.name.split("/").pop();
    if (!row.version || !/^[a-zA-Z0-9]{20}$/.test(id)) {
      $("fbNotice").textContent="Could not verify this report. Refresh to try again.";
      return;
    }
    const seq=++fbSeq;
    const note=$("fbNotice");
    note.textContent="Saving status…";
    $("fbList").querySelectorAll("button,select").forEach(el=>el.disabled=true);
    $("fbKind").disabled=$("fbState").disabled=true;
    const url="https://firestore.googleapis.com/v1/projects/"+FIREBASE.projectId+"/databases/"+FIREBASE.databaseId+
      "/documents/preview_feedback/"+id+"?updateMask.fieldPaths=status&currentDocument.updateTime="+encodeURIComponent(row.version);
    try {
      const res=await fetch(url,{method:"PATCH",headers:{Authorization:"Bearer "+state.idToken,"Content-Type":"application/json"},
        body:JSON.stringify({fields:{status:{stringValue:status}}})});
      const doc=await res.json();
      if (seq!==fbSeq) return;
      if (!res.ok || !doc.updateTime || doc.fields?.status?.stringValue!==status) throw Error();
      row.status=status;
      row.version=doc.updateTime;
      note.textContent="Status saved · "+fbLabels[status];
    } catch {
      if (seq===fbSeq) note.textContent="Status not confirmed. Refresh before trying again.";
    } finally {
      if (seq===fbSeq) {
        $("fbKind").disabled=$("fbState").disabled=false;
        showFeedback();
      }
    }
  }
  if ($("feedbackPanel")) {
    for (const id of ["fbKind","fbState"]) $(id).addEventListener("change",showFeedback);
  }

  const onUpdates = ()=>location.hash==="#updates" && !!$("updatesPanel");
  const updateSwitch=switchGroup("updates",["automatic"],"update-","saveUpdates","updateMessage",onUpdates);
  let updateSeq = 0;
  function clearUpdates() {
    ++updateSeq;
    updateSwitch.reset();
    if (!$("updatesPanel")) return;
    for (const id of ["latestBuild","latestInfo","deviceBuild","deviceInfo","buildCompare"]) $(id).textContent="";
  }
  function parsePublishedBuild(release, cached) {
    if (release.tag_name!=="aps-tools-preview" || release.draft || !Array.isArray(release.assets)) throw Error("Invalid release");
    const checkedAt=cached?new Date(release.checked_at):new Date();
    if (!Number.isFinite(+checkedAt) || +checkedAt>Date.now()+300000) throw Error("Invalid snapshot timestamp");
    if (cached && Date.now()-checkedAt>24*60*60*1000) throw Error("Snapshot expired");
    const builds=release.assets.flatMap(asset=>{
      const match=/^APS-Preview-([0-9]+)\.apk$/.exec(asset.name);
      const code=match && Number(match[1]);
      if (!Number.isSafeInteger(code) || code<=0 || asset.state!=="uploaded" || !(asset.size>0)) return [];
      return [{code,downloads:asset.download_count,size:asset.size,time:new Date(asset.created_at),cached,checkedAt}];
    });
    if (!builds.length) throw Error("No published APK");
    return builds.sort((a,b)=>b.code-a.code)[0];
  }
  async function publishedBuild() {
    try {
      const res=await fetch("https://api.github.com/repos/akhileshsavali18-beep/Smarttoolkit/releases/tags/aps-tools-preview",
        {cache:"no-store",credentials:"omit",referrerPolicy:"no-referrer",headers:{Accept:"application/vnd.github+json"},signal:AbortSignal.timeout(8000)});
      if (!res.ok) throw Error("GitHub unavailable");
      return parsePublishedBuild(await res.json(),false);
    } catch (_) {
      const res=await fetch("preview-release.json",{cache:"no-store",credentials:"same-origin",signal:AbortSignal.timeout(8000)});
      if (!res.ok) throw Error("Snapshot unavailable");
      return parsePublishedBuild(await res.json(),true);
    }
  }
  function buildSource(build) {
    return (build.cached?"Cached GitHub snapshot · ":"Live GitHub · ")+timeFmt.format(build.checkedAt)+" IST";
  }
  async function loadUpdates() {
    if (!adminAuthorized || !state.idToken || !onUpdates()) return;
    clearUpdates();
    updateSwitch.load();
    const seq=updateSeq;
    $("latestBuild").textContent=$("deviceBuild").textContent="Checking…";
    const [release,devices]=await Promise.allSettled([publishedBuild(),runQuery("preview_analytics_users",null,null,"last_seen",1)]);
    if (seq!==updateSeq) return;
    const build=release.value, phone=devices.value?.[0];
    const code=Number.isSafeInteger(phone?.version_code) && phone.version_code>0 ? phone.version_code : null;
    const stamp=t=>t instanceof Date && Number.isFinite(+t)?timeFmt.format(t)+" IST":"Time unavailable";
    $("latestBuild").textContent=build?"Build "+build.code:"Unavailable";
    $("latestInfo").textContent=build?(build.size/1048576).toFixed(1)+" MB · "+stamp(build.time)+" · "+buildSource(build):"Could not verify the GitHub release. Tap Refresh.";
    $("deviceBuild").textContent=code?"Build "+code:devices.status==="rejected"?"Unavailable":phone?"Unknown build":"No report yet";
    $("deviceInfo").textContent=phone?(phone.app_version||"Unknown version")+" · "+stamp(phone.last_seen):"Open the app with Preview reports enabled.";
    $("buildCompare").textContent=!code || !build?"Comparison unavailable":code===build.code?"Last report matches the "+(build.cached?"cached":"latest")+" build":code<build.code?"Newer build available since the last report":"Last report is newer than the published build";
    if (phone?.last_seen instanceof Date && Date.now()-phone.last_seen>24*60*60*1000) $("buildCompare").textContent+=" · No device report in the last 24 hours";
  }
  const onDownloads = ()=>location.hash==="#downloads" && !!$("downloadsPanel");
  let downloadSeq=0;
  function clearDownloads(){
    ++downloadSeq;
    for(const id of ["apkCount","apkSource","shareCount","shareInfo"]) setCard(id,"");
  }
  async function loadDownloads(){
    if(!adminAuthorized || !state.idToken || !onDownloads()) return;
    clearDownloads();
    const seq=downloadSeq;
    setCard("apkCount","Checking…");
    publishedBuild().then(build=>{
      if(seq!==downloadSeq) return;
      const count=build.downloads;
      setCard("apkCount",Number.isSafeInteger(count) && count>=0 ? count.toLocaleString("en-IN") : "Unavailable");
      setCard("apkSource","Build "+build.code+" · "+buildSource(build)+" · APK count only");
    }).catch(()=>{
      if(seq!==downloadSeq) return;
      setCard("apkCount","Unavailable");
      setCard("apkSource","Could not verify GitHub downloads. Tap Refresh.");
    });
  }
  function displayTab() {
    const pages = new Map([["dashboard","overview"],["users","userReport"],["analytics","analyticsReport"],["ads","adsPanel"],["tools","toolsPanel"],["more","morePanel"],["plans","plansReport"],["subscriptions","subscriptionsReport"]]);
    if ($("downloadsPanel")) pages.set("downloads","downloadsPanel");
    if ($("updatesPanel")) pages.set("updates","updatesPanel");
    if ($("feedbackPanel")) pages.set("feedback","feedbackPanel");
    const hash = location.hash.slice(1);
    const tab = pages.has(hash) ? hash : "dashboard";
    for (const [key,id] of pages) $(id).hidden = tab!==key;
    const sub = tab==="plans" || tab==="subscriptions" || onFeedback() || onUpdates() || onDownloads();
    const controlsOnly = onTools() || onAds() || onFeedback() || onUpdates() || onDownloads() || tab==="more";
    const titles = {dashboard:"Dashboard",users:"Users",analytics:"Analytics",ads:"Ads",tools:"Tools",more:"More",plans:"Free & PRO",subscriptions:"Subscriptions",feedback:"Feedback",updates:"App Updates",downloads:"Downloads"};
    $("title").textContent = titles[tab];
    $("returnMore").hidden = !sub;
    $("previewTag").hidden = !sub && !onTools() && !onAds();
    $("refreshReport").hidden = tab==="more";
    for (const id of ["dateBar","reportNote","status"]) $(id).hidden = controlsOnly;
    $("customRange").hidden = controlsOnly || state.range!=="custom";
    const source = sub ? "preview" : preferred;
    sourceSelect.disabled = sub;
    if (sourceSelect.value!==source) {
      sourceSelect.value=source;
      if (adminAuthorized) loadDashboard();
    }
    if (onDownloads()) loadDownloads(); else clearDownloads();
    if (onUpdates()) loadUpdates(); else clearUpdates();
    if (onFeedback()) loadFeedback(); else resetFeedback();
    if (onTools()) syncCatalog(); else clearCatalog();
    if (onAds()) syncAds(); else resetAds();
    $("account").open=false;
    document.querySelectorAll("nav a[data-tab]").forEach(a=>{
      const selected = a.dataset.tab === (sub ? "more" : tab);
      a.classList.toggle("on",selected);
      if (selected) a.setAttribute("aria-current","page");
      else a.removeAttribute("aria-current");
    });
    window.scrollTo(0,0);
  }
  document.addEventListener("click",e=>{if (!$("account").contains(e.target)) $("account").open=false;});
  document.addEventListener("keydown",e=>{if(e.key==="Escape") $("account").open=false;});
    window.addEventListener("hashchange",displayTab);
  displayTab();

  setAuthed(false);
  $("loginBtn").disabled = true;
  bootstrap().finally(() => { $("loginBtn").disabled = false; });
})();