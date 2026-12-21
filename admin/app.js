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
    const el = $($("dashboardView").hidden ? "loginStatus" : "status");
    el.textContent = message || "";
    el.className = error ? "status error" : "status";
  }

  function setAuthed(authed) {
    document.querySelector("nav").hidden=!authed;
    if (!authed) {
      generation++;
      report = null;
      tab = "Dashboard";
      state.range = "today";
      $("reportSource").value = "live";
      $("rangeLabel").textContent = "Today";
      $("customRange").hidden = true;
      document.querySelectorAll(".filters button").forEach(b => b.classList.toggle("selected", b.dataset.range === "today"));
      $("output").replaceChildren();
      $("password").value = "";
    }
    $("loginView").hidden = authed;
    if (authed) $("loginStatus").textContent = "";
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
    if (res.status === 404) throw new Error("Admin record not found (404). Check the Firebase project and account UID.");
    if (res.status === 403) throw new Error("Firestore denied access (403). Check the admin account and rules.");
    if (res.status === 401) throw new Error("Session expired. Sign in again.");
    if (!res.ok) throw new Error("Unable to check admin access (" + res.status + "). Please retry.");
    const data = await res.json();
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
      limit: 501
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
    if (!res.ok) {
      throw new Error(data?.error?.message || `Failed to query ${collectionId}`);
    }
    return (Array.isArray(data) ? data : [])
      .filter(x => x.document)
      .map(x => ({ name: x.document.name, ...docToObject(x.document) }));
  }

  function rangeBounds(key) {
    const now = new Date();
    const start = new Date(now);
    start.setHours(0, 0, 0, 0);

    if (key === "yesterday") {
      const from = new Date(start);
      from.setDate(from.getDate() - 1);
      return [from, start];
    }
    if (key === "7d") {
      const from = new Date(start);
      from.setDate(from.getDate() - 6);
      return [from, new Date(now.getTime() + 1000)];
    }
    if (key === "30d") {
      const from = new Date(start);
      from.setDate(from.getDate() - 29);
      return [from, new Date(now.getTime() + 1000)];
    }
    if (key === "month") {
      return [new Date(now.getFullYear(), now.getMonth(), 1), new Date(now.getTime() + 1000)];
    }
    return [start, new Date(now.getTime() + 1000)];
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

  function escapeHtml(s) {
    return String(s ?? "").replace(/[&<>"']/g, c => ({ "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;" }[c]));
  }


  let generation=0, tab="Dashboard", report=null;
  function counts(items,key){
    const map=new Map();
    for(const item of items){
      const label=String(item[key] || "Unknown");
      map.set(label,(map.get(label)||0)+1);
    }
    return Array.from(map).sort((a,b)=>b[1]-a[1]);
  }
  function draw(){
    $("heading").textContent=tab==="Users"?"Installations":tab==="Analytics"?"Tool analytics":tab;
    document.querySelectorAll("nav button").forEach(b=>{
      if(b.dataset.tab===tab)b.setAttribute("aria-current","page");else b.removeAttribute("aria-current");
    });
    const out=$("output");
    out.replaceChildren();
    if(tab==="More"){
      out.innerHTML=`<article><h2>Admin shortcuts</h2><a href="https://console.firebase.google.com/project/aps-tools/config/env/firebase">Preview settings ↗</a><a href="https://play.google.com/console/">Google Play downloads ↗</a><p>These services require their own sign-in. This dashboard is read-only.</p></article>`;
      return;
    }
    if(tab==="Ads"){
      out.innerHTML=`<article><h2>AdMob reports</h2><p>The app activity feed does not include verified impressions or earnings.</p><a href="https://admob.google.com/">Open AdMob ↗</a></article>`;
      return;
    }
    if(!report)return;
    const {users,events,from,to}=report;
    const opens=events.filter(e=>e.event_name==="app_open");
    const tools=events.filter(e=>e.event_name==="tool_opened");
    const actions=events.filter(e=>e.event_name==="tool_action");
    const active=new Set(events.map(e=>e.install_id).filter(Boolean));
    const recent=users.filter(u=>u.created_at>=from && u.created_at<to);
    const top=counts(tools,"tool_name");
    function group(name,rows){
      return `<article><h2>${name}</h2>`+(rows.length?rows.map(([key,v])=>`<div class="row"><b>${escapeHtml(key)}</b><small>${escapeHtml(v)}</small></div>`).join(""):"<p>No records for this period.</p>")+"</article>";
    }
    if(tab==="Dashboard"){
      const cards=[[report.clipped?"Loaded installs":"All installs",users.length],["Active installs",active.size],["New installs",recent.length],["App opens",opens.length],["Tool opens",tools.length],["Tool actions",actions.length]];
      out.innerHTML=`<section class="cards">${cards.map(([k,v])=>`<div><small>${k}</small><b>${v}</b></div>`).join("")}</section><section class="grid">`+group("Most opened",top.slice(0,5))+group("Recent activity",events.slice(0,10).map(e=>[e.tool_name||"App",`${e.action||e.event_name} · ${e.timestamp.toLocaleString()}`]))+"</section>";
    }else if(tab==="Users"){
      out.innerHTML=`<article class="hero"><h2>${active.size} active installations</h2><p>${recent.length} new in this period · ${users.length} loaded. Reinstalls can count separately.</p></article><section class="grid">`+group("New installs by version",counts(recent,"app_version"))+group("New installs by Android API level",counts(recent,"android_version"))+"</section>";
    }else{
      out.innerHTML='<section class="grid">'+group("Opens by tool",top)+group("Opens by category",counts(tools,"category"))+group("Actions by tool",counts(actions,"tool_name"))+group("Actions",counts(actions,"action"))+"</section>";
    }
  }
  async function loadDashboard(){
    const request=++generation;
    report=null;draw();
    setStatus("Loading analytics…");
    const [from,to]=state.range==="custom"?[new Date($("fromDate").value+"T00:00:00"),new Date($("toDate").value+"T00:00:00")]:rangeBounds(state.range);
    if(state.range==="custom")to.setDate(to.getDate()+1);
    try{
      const prefix = $("reportSource").value === "preview" ? "preview_" : "";
      const [users,events]=await Promise.all([runQuery(prefix+"analytics_users",null,null,"last_seen"),runQuery(prefix+"analytics_events",from,to)]);
      if(request!==generation)return;
      const clipped=users.length>500||events.length>500;
      report={clipped,users:users.slice(0,500),events:events.slice(0,500),from,to};
      draw();
      if(clipped){
        setStatus("Partial report · latest 500 per collection only. Counts may be incomplete.",true);
      }else setStatus("Updated · "+dateLabel(state.range));
    }catch(err){
      if(request!==generation)return;
      report=null;draw();setStatus("Analytics unavailable. Check permissions or connection and retry.",true);
    }
  }
  document.querySelectorAll("nav button").forEach(b=>b.onclick=()=>{tab=b.dataset.tab;draw();window.scrollTo(0,0)});
  function refreshReport() {
    if (!state.idToken || $("dashboardView").hidden) return;
    if (state.range === "custom") return $("applyCustom").click();
    loadDashboard();
  }
  $("reportSource").addEventListener("change", () => {
    generation++;
    report = null;
    draw();
    refreshReport();
  });
  $("refreshReport").addEventListener("click",refreshReport);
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
      setAuthed(true);
      await loadDashboard();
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
      $("password").value="";
      const admin = await getAdminDoc();
      const active = admin?.fields?.active?.booleanValue === true;
      if (!admin || !active) throw new Error("The admin record is inactive or missing its active flag.");
      setAuthed(true);
      await loadDashboard();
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
      if (state.range === "custom") { generation++;report=null;draw();setStatus("Select dates and apply.");$("customRange").hidden=false; }
      else { $("customRange").hidden = true; loadDashboard().catch(err => setStatus(err.message, true)); }
    });
  });

  $("applyCustom").addEventListener("click", () => {
    const from = $("fromDate").value, to = $("toDate").value;
    if (!from || !to || from > to) { setStatus("Select a valid custom date range.", true); return; }
    state.range = "custom";
    loadDashboard().catch(err => setStatus(err.message, true));
  });

  setAuthed(false);
  $("loginBtn").disabled=true;
  bootstrap().finally(()=>{ $("loginBtn").disabled=false; });
})();