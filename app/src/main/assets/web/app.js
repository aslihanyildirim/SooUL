const nativeBridge = window.SoulWebBridge;
const SUPABASE_URL = "https://ppebwyrwnejrclhbkoqe.supabase.co";
const SUPABASE_ANON_KEY = "sb_publishable_opTFeSvGgx4sTRsoza0jgA_HObVmj2R";
const localSeed = {
  therapists: [
    { id: "1", name: "Dr. Deniz Acar", specialty: "Klinik Psikoloji & Travma Terapisi", rating: 4.9, supportTips: "Zorlayıcı anlarda önce nefesini ve bedenini fark et. Güvendesin." },
    { id: "2", name: "Uzm. Psk. Elif Saran", specialty: "Bilişsel Davranışçı Terapi (BDT)", rating: 4.8, supportTips: "Düşüncelerin sadece birer tahmindir, mutlak gerçeklik değil. Kanıtları ara." },
    { id: "3", name: "Pedagog Melis Uyar", specialty: "Çocuk & Ergen Gelişimi", rating: 4.7, supportTips: "İçindeki çocuğun büyüme sancılarına ve ritmine şefkatle zaman tanı." },
    { id: "4", name: "Psk. Dan. Mert Kaya", specialty: "Aile & İlişki Danışmanlığı", rating: 4.9, supportTips: "Doğru bir iletişim, kalıcı bağlar kurmanın ve anlaşılmanın ilk adımıdır." },
    { id: "5", name: "Dr. Canan Tekin", specialty: "Nöropsikoloji & Kaygı Bozuklukları", rating: 4.8, supportTips: "Panik anında etrafındaki 5 nesneye odaklanarak zihnini topraklamayı dene." },
    { id: "6", name: "Uzm. Dan. Pelin Yılmaz", specialty: "BDT & Şema Terapi", rating: 4.6, supportTips: "Köklü şemalarını fark ettiğinde, kendine şefkatli bir yetişkin gibi yaklaş." },
    { id: "7", name: "Psk. Hakan Özkan", specialty: "EMDR & Yoğun Travma Odaklı Terapi", rating: 4.9, supportTips: "Anılar canlandığında sağ-sol bilateral uyarım ile bugünün güvenliğine dön." }
  ],
  supportTips: [
    { id: 1, title: "4-7-8 Sakinleşme Döngüsü", category: "Kaygı", body: "Burnundan 4 saniye boyunca derin bir nefes al, 7 saniye tut ve 8 saniyede yavaşça nefesini serbest bırak.", durationMinutes: 3 },
    { id: 2, title: "5-4-3-2-1 Zihinsel Netlik Topraklaması", category: "Panik", body: "Gördüğün 5 şeyi, dokunduğun 4 şeyi, duyduğun 3 sesi, kokladığın 2 şeyi ve tattığın 1 şeyi içinden adlandırarak şu ana dön.", durationMinutes: 5 },
    { id: 3, title: "Şefkatli Günlük Yazım Pratiği", category: "Farkındalık", body: "Bugün hissettiğin zorlayıcı duyguyu kağıda dök ve kendine en sevdiğin dostuna yaklaşır gibi nazik cümleler kur.", durationMinutes: 8 },
    { id: 4, title: "Progresif Kas Gevşetme", category: "Stres", body: "Ayak parmaklarından başlayarak tüm kas gruplarını 5 saniye boyunca sırayla kas, ardından derin bir nefes vererek serbest bırak.", durationMinutes: 10 },
    { id: 5, title: "Düşünce Bulutları Pratiği", category: "Farkındalık", body: "Zihninden geçen her olumsuz düşünceyi gökyüzünde süzülen birer bulut olarak hayal et. Sadece geçip gidişlerini izle.", durationMinutes: 6 }
  ],
  stories: [
    { id: 1, title: "Fazla Düşünme", message: "Olayları zihninde tekrar tekrar büyütmek, çoğu zaman durumun kendisinden daha yorucudur. Şimdi sadece nefesine dön.", mood: "Dinginlik", subtitle: "⋆˚꩜｡", symbol: "˙⋆✮", tone: "sage" },
    { id: 2, title: "Duygularına Yer Aç", message: "Üzgün, öfkeli, kaygılı ya da neşeli olman normal. Her duygu sende bir iz bırakmadan önce duyulmak ister.", mood: "Kabul", subtitle: "˚˖𓍢ִ໋❀", symbol: "𓆩♡𓆪", tone: "gold" },
    { id: 3, title: "Yalnız Değilsin", message: "Yardım istemek zayıflık değil. Bazen en güçlü adım, 'bunu tek başıma taşımak istemiyorum' diyebilmektir.", mood: "Destek", subtitle: "𑣲⋆", symbol: "𐙚", tone: "teal" },
    { id: 4, title: "Sınırlarına Saygı Duy", message: "Dinlenmek, yürüyüşe çıkmak, bir şeyleri ertelemek ya da hayır demek de kendine bakmanın yollarıdır.", mood: "Öz bakım", subtitle: "‎ꫂ᭪݁", symbol: "𓍼ོ", tone: "gold" },
    { id: 5, title: "Nazik Kal", message: "Bugün her şeyi çözmek zorunda değilsin. Bir bardak su, kısa bir mola ve yumuşak bir cümle de ilerlemedir.", mood: "Şefkat", subtitle: ".✦ ݁˖", symbol: "────୨ৎ────", tone: "sage" }
  ]
};

const visualStoryAssets = [
  { id: "visual-effort", title: "Dünü Hatırla", mood: "Görsel not", subtitle: "‎ꫂ᭪݁", tone: "teal", visualOnly: true, visualTheme: "blue", visualQuote: "Bugün pes edersen, dün çabaladığın haline ihanet edersin." },
  { id: "visual-words", title: "Güzel Kelimeler", mood: "Görsel not", subtitle: "࣪ ִֶָ☾.", tone: "sage", visualOnly: true, visualTheme: "linen", visualQuote: "Güzel kelimeler söyleyin ki güzel ihtimaller uyansın. İnsanın kaderine müdahalesi buradadır." },
  { id: "visual-hope", title: "Gizlenen Müjde", mood: "Görsel not", subtitle: "ִ ࣪𖤐", tone: "rose", visualOnly: true, visualTheme: "pink", visualQuote: "Hiç kimse kendisi için gizlenen müjde ve mutluluğu bilemez." },
  { id: "visual-life", title: "Güzel Hayat", mood: "Görsel not", subtitle: "˖᯽ ݁˖", tone: "gold", visualOnly: true, visualTheme: "paper", visualQuote: "Güzel bir hayat tesadüfen bulunmaz; inşa edilir, seçilir ve kalp ile yapılır." }
];

const textStoryVisuals = [
  { tone: "sage", subtitle: "⋆˚꩜｡", symbol: "˙⋆✮" },
  { tone: "gold", subtitle: "˚˖𓍢ִ໋❀", symbol: "𓆩♡𓆪" },
  { tone: "teal", subtitle: "𑣲⋆", symbol: "𐙚" },
  { tone: "gold", subtitle: "‎ꫂ᭪݁", symbol: "𓍼ོ" },
  { tone: "sage", subtitle: ".✦ ݁˖", symbol: "𓆩♡𓆪" }
];

const localBridge = {
  read(key, fallback) {
    try { return JSON.parse(localStorage.getItem(key) || JSON.stringify(fallback)); }
    catch (_) { return fallback; }
  },
  write(key, value) { localStorage.setItem(key, JSON.stringify(value)); },
  ok(data) { return JSON.stringify({ ok: true, data }); },
  error(message) { return JSON.stringify({ ok: false, message }); },
  isOnline() { return this.ok(navigator.onLine); },
  register(displayName, email, password) {
    return this.error("Bu web önizleme Supabase'e bağlı değil. Supabase kaydı için Android uygulamayı yeniden derleyip çalıştır.");
  },
  login(email, password) {
    return this.error("Bu web önizleme Supabase'e bağlı değil. Supabase girişi için Android uygulamayı yeniden derleyip çalıştır.");
  },
  logout() { localStorage.removeItem("soul_session"); return this.ok({}); },
  getSession() { return this.ok(this.read("soul_session", null)); },
  getTherapists() { return this.ok(localSeed.therapists); },
  getSupportTips() { return this.ok(localSeed.supportTips); },
  getDailyStories() { return this.ok(localSeed.stories); },
  getAppointments() { return this.ok(this.read("soul_appointments", [])); },
  addAppointment(therapistName, date, time, format, therapistId) {
    const appointments = this.read("soul_appointments", []);
    appointments.push({ localId: Date.now(), therapistId, therapistName, date, time, format });
    this.write("soul_appointments", appointments);
    return this.getAppointments();
  },
  deleteAppointment(id) {
    this.write("soul_appointments", this.read("soul_appointments", []).filter((item) => String(item.localId) !== String(id)));
    return this.getAppointments();
  },
  getMoodEntries() { return this.ok(this.read("soul_mood_entries", [])); },
  saveMoodEntry(date, score) {
    const entries = this.read("soul_mood_entries", []).filter((item) => item.date !== date);
    entries.push({ id: Date.now(), date, score: Number(score), note: "" });
    this.write("soul_mood_entries", entries);
    return this.getMoodEntries();
  },
  getProfile() { return this.ok(this.read("soul_profile", {})); },
  saveProfile(fullName, phone, birthDate, emergencyContact, notes) {
    const profile = { fullName, phone, birthDate, emergencyContact, notes };
    this.write("soul_profile", profile);
    return this.ok(profile);
  },
  saveProfilePhoto(photoData) {
    const profile = this.read("soul_profile", {});
    profile.avatarUrl = photoData;
    this.write("soul_profile", profile);
    return this.ok(profile);
  }
};

const supabaseWebBridge = {
  tokenKey: "sooul_supabase_access_token",
  refreshTokenKey: "sooul_supabase_refresh_token",
  userKey: "sooul_supabase_user",
  authHeaders(token = this.token()) {
    return {
      apikey: SUPABASE_ANON_KEY,
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json"
    };
  },
  token() { return localStorage.getItem(this.tokenKey) || ""; },
  refreshToken() { return localStorage.getItem(this.refreshTokenKey) || ""; },
  user() {
    try { return JSON.parse(localStorage.getItem(this.userKey) || "null"); }
    catch (_) { return null; }
  },
  clearSession() {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.refreshTokenKey);
    localStorage.removeItem(this.userKey);
  },
  saveSession(payload) {
    const token = payload.access_token;
    const refreshToken = payload.refresh_token;
    const user = payload.user || this.user();
    if (!token || !user?.id) throw new Error("Supabase oturum bilgisi alınamadı.");
    localStorage.setItem(this.tokenKey, token);
    if (refreshToken) localStorage.setItem(this.refreshTokenKey, refreshToken);
    localStorage.setItem(this.userKey, JSON.stringify({
      id: user.id,
      email: user.email || "",
      displayName: user.user_metadata?.display_name || user.email?.split("@")[0] || "SOOUL Kullanıcısı"
    }));
  },
  isExpiredAuthMessage(message) {
    return /jwt expired|invalid jwt|token is expired|not authenticated/i.test(message || "");
  },
  async refreshSession() {
    const refreshToken = this.refreshToken();
    if (!refreshToken) return false;
    try {
      const response = await fetch(`${SUPABASE_URL}/auth/v1/token?grant_type=refresh_token`, {
        method: "POST",
        mode: "cors",
        headers: { apikey: SUPABASE_ANON_KEY, "Content-Type": "application/json" },
        body: JSON.stringify({ refresh_token: refreshToken })
      });
      const text = await response.text();
      const payload = text ? JSON.parse(text) : null;
      if (!response.ok || !payload?.access_token) return false;
      this.saveSession(payload);
      return true;
    } catch (_) {
      return false;
    }
  },
  async request(path, options = {}, allowRefresh = true) {
    if (window.location.protocol === "file:") {
      throw new Error("Web'i dosya olarak açma; Supabase için localhost veya yayınlanmış web adresinden açmalısın.");
    }
    let response;
    try {
      response = await fetch(`${SUPABASE_URL}${path}`, {
        ...options,
        mode: "cors",
        headers: { ...(options.headers || {}) }
      });
    } catch (_) {
      throw new Error("Supabase bağlantısı kurulamadı. Web'i localhost/https üzerinden aç ve internet bağlantını kontrol et.");
    }
    const text = await response.text();
    const data = text ? JSON.parse(text) : null;
    if (!response.ok) {
      const message = data?.msg || data?.message || data?.error_description || data?.error || "Supabase işlemi tamamlanamadı.";
      if (allowRefresh && this.isExpiredAuthMessage(message) && await this.refreshSession()) {
        const headers = { ...(options.headers || {}) };
        if (headers.Authorization) headers.Authorization = `Bearer ${this.token()}`;
        return this.request(path, { ...options, headers }, false);
      }
      if (this.isExpiredAuthMessage(message)) {
        this.clearSession();
        throw new Error("Oturum süresi doldu. Lütfen tekrar giriş yap.");
      }
      throw new Error(this.authErrorMessage(message));
    }
    return data;
  },
  authErrorMessage(message) {
    if (/email not confirmed/i.test(message)) {
      return "E-posta doğrulaması açık. Supabase Authentication > Providers > Email bölümünden Confirm email ayarını kapat veya kullanıcıyı doğrula.";
    }
    if (/invalid login credentials/i.test(message)) return "E-posta veya şifre hatalı.";
    if (/user already registered/i.test(message)) return "Bu e-posta Auth tarafında zaten kayıtlı. Giriş yapmayı dene; giriş olmuyorsa e-posta doğrulamasını kapat.";
    return message;
  },
  async register(displayName, email, password) {
    const payload = await this.request("/auth/v1/signup", {
      method: "POST",
      headers: { apikey: SUPABASE_ANON_KEY, "Content-Type": "application/json" },
      body: JSON.stringify({
        email: email.trim().toLowerCase(),
        password,
        data: { display_name: displayName.trim() }
      })
    });
    if (!payload.access_token) return { ok: false, message: "Kayıt alındı. Supabase e-posta doğrulaması açıksa önce e-postanı doğrula." };
    this.saveSession(payload);
    await this.ensureProfile(displayName.trim());
    await this.recordLoginEvent("web");
    return this.getSession();
  },
  async login(email, password) {
    const payload = await this.request("/auth/v1/token?grant_type=password", {
      method: "POST",
      headers: { apikey: SUPABASE_ANON_KEY, "Content-Type": "application/json" },
      body: JSON.stringify({ email: email.trim().toLowerCase(), password })
    });
    this.saveSession(payload);
    await this.ensureProfile(this.user()?.displayName || "");
    await this.recordLoginEvent("web");
    return this.getSession();
  },
  async logout() {
    this.clearSession();
    return { ok: true, data: {} };
  },
  async getSession() {
    const user = this.user();
    if (!user || !this.token() || !this.refreshToken()) {
      this.clearSession();
      return { ok: true, data: null };
    }
    return { ok: true, data: { id: user.id, email: user.email, displayName: user.displayName, fullName: user.displayName } };
  },
  async ensureProfile(fullName = "") {
    const user = this.user();
    if (!user) return null;
    const body = {
      id: user.id,
      full_name: fullName || user.displayName || "",
      updated_at: new Date().toISOString()
    };
    return this.request("/rest/v1/profiles?on_conflict=id", {
      method: "POST",
      headers: { ...this.authHeaders(), Prefer: "resolution=merge-duplicates,return=representation" },
      body: JSON.stringify(body)
    }).catch(() => null);
  },
  async recordLoginEvent(platform) {
    const user = this.user();
    if (!user) return null;
    return this.request("/rest/v1/user_login_events", {
      method: "POST",
      headers: this.authHeaders(),
      body: JSON.stringify({ user_id: user.id, platform })
    }).catch(() => null);
  },
  async getTherapists() {
    const data = await this.request("/rest/v1/therapists?select=*&is_active=eq.true&order=name.asc", { headers: this.authHeaders() });
    return { ok: true, data: data.map((item) => ({
      id: item.id,
      name: item.name,
      specialty: item.specialty,
      rating: Number(item.rating || 0),
      supportTips: item.support_tips || ""
    })) };
  },
  async getSupportTips() {
    const data = await this.request("/rest/v1/support_tips?select=*&order=sort_order.asc", { headers: this.authHeaders() });
    return { ok: true, data: data.map((item) => ({
      id: item.id,
      title: item.title,
      category: item.category,
      body: item.body,
      durationMinutes: item.duration_minutes
    })) };
  },
  async getDailyStories() {
    const data = await this.request("/rest/v1/daily_stories?select=*&order=sort_order.asc", { headers: this.authHeaders() });
    return { ok: true, data: data.map((item) => ({
      id: item.id,
      title: item.title,
      message: item.message,
      mood: item.mood,
      backgroundColor: item.background_color
    })) };
  },
  async getProfile() {
    const user = this.user();
    if (!user) return { ok: false, message: "Oturum açmanız gerekiyor." };
    const localProfile = readLocalProfile();
    let data = [];
    try {
      data = await this.request(`/rest/v1/profiles?id=eq.${user.id}&select=*`, { headers: this.authHeaders() });
    } catch (_) {
      data = [];
    }
    if (!data.length) await this.ensureProfile(user.displayName);
    const profile = data[0] || {};
    return { ok: true, data: {
      userId: user.id,
      fullName: localProfile.fullName || profile.full_name || user.displayName,
      phone: localProfile.phone || profile.phone || "",
      birthDate: localProfile.birthDate || profile.birth_date || "",
      emergencyContact: localProfile.emergencyContact || profile.emergency_contact || "",
      notes: localProfile.notes || profile.notes || "",
      avatarUrl: localProfile.avatarUrl || profile.avatar_url || ""
    } };
  },
  async saveProfile(fullName, phone, birthDate, emergencyContact, notes) {
    const user = this.user();
    if (!user) return { ok: false, message: "Oturum açmanız gerekiyor." };
    writeLocalProfile({ ...readLocalProfile(), fullName: fullName.trim(), phone: phone.trim(), birthDate, emergencyContact: emergencyContact.trim(), notes: notes.trim() });
    const body = {
      id: user.id,
      full_name: fullName.trim(),
      phone: phone.trim(),
      birth_date: birthDate || null,
      emergency_contact: emergencyContact.trim(),
      notes: notes.trim(),
      updated_at: new Date().toISOString()
    };
    try {
      await this.request("/rest/v1/profiles?on_conflict=id", {
        method: "POST",
        headers: { ...this.authHeaders(), Prefer: "resolution=merge-duplicates,return=representation" },
        body: JSON.stringify(body)
      });
    } catch (_) {
      return this.getProfile();
    }
    return this.getProfile();
  },
  async saveProfilePhoto(photoData) {
    const profile = await this.getProfile();
    if (!profile.ok) return profile;
    writeLocalProfile({ ...readLocalProfile(), avatarUrl: photoData });
    return this.saveProfile(profile.data.fullName, profile.data.phone, profile.data.birthDate, profile.data.emergencyContact, profile.data.notes).then(async () => {
      const user = this.user();
      try {
        await this.request("/rest/v1/profiles?on_conflict=id", {
          method: "POST",
          headers: { ...this.authHeaders(), Prefer: "resolution=merge-duplicates,return=representation" },
          body: JSON.stringify({ id: user.id, avatar_url: photoData, updated_at: new Date().toISOString() })
        });
      } catch (_) {
        return this.getProfile();
      }
      return this.getProfile();
    });
  },
  async getAppointments() {
    const user = this.user();
    const localAppointments = readLocalAppointments();
    try {
      const data = await this.request(`/rest/v1/appointments?user_id=eq.${user.id}&select=*&order=appointment_date.asc,appointment_time.asc`, { headers: this.authHeaders() });
      return { ok: true, data: mergeAppointments(localAppointments, data.map((item) => ({
        localId: item.id,
        therapistId: item.therapist_id,
        therapistName: item.therapist_name,
        date: item.appointment_date,
        time: String(item.appointment_time || "").slice(0, 5),
        format: item.format,
        isSynced: true
      }))) };
    } catch (_) {
      return { ok: true, data: localAppointments };
    }
  },
  async addAppointment(therapistName, date, time, format, therapistId) {
    const user = this.user();
    const localAppointment = {
      localId: `local-${Date.now()}`,
      therapistId,
      therapistName,
      date,
      time,
      format,
      isSynced: false
    };
    writeLocalAppointments(mergeAppointments(readLocalAppointments(), [localAppointment]));
    try {
      await this.request("/rest/v1/appointments", {
        method: "POST",
        headers: { ...this.authHeaders(), Prefer: "return=representation" },
        body: JSON.stringify({
          user_id: user.id,
          therapist_id: therapistId,
          therapist_name: therapistName,
          appointment_date: date,
          appointment_time: time,
          format,
          status: "scheduled"
        })
      });
    } catch (_) {
      return this.getAppointments();
    }
    return this.getAppointments();
  },
  async deleteAppointment(id) {
    const user = this.user();
    writeLocalAppointments(readLocalAppointments().filter((item) => String(item.localId) !== String(id)));
    if (String(id).startsWith("local-")) return this.getAppointments();
    await this.request(`/rest/v1/appointments?id=eq.${id}&user_id=eq.${user.id}`, {
      method: "DELETE",
      headers: this.authHeaders()
    });
    return this.getAppointments();
  },
  async getMoodEntries() {
    const user = this.user();
    const data = await this.request(`/rest/v1/mood_entries?user_id=eq.${user.id}&select=*&order=entry_date.asc`, { headers: this.authHeaders() });
    return { ok: true, data: data.map((item) => ({
      id: item.id,
      date: item.entry_date,
      score: item.score,
      note: item.note || ""
    })) };
  },
  async saveMoodEntry(date, score) {
    const user = this.user();
    await this.request("/rest/v1/mood_entries?on_conflict=user_id,entry_date", {
      method: "POST",
      headers: { ...this.authHeaders(), Prefer: "resolution=merge-duplicates,return=representation" },
      body: JSON.stringify({ user_id: user.id, entry_date: date, score: Number(score), note: "" })
    });
    return this.getMoodEntries();
  },
  async isOnline() { return { ok: true, data: navigator.onLine }; }
};

const bridge = nativeBridge || supabaseWebBridge;
const storageKeys = { session: "soul_session", currentView: "soul_current_view", moodEntries: "soul_mood_entries", appointments: "soul_appointments", profile: "soul_profile", journals: "soul_journals", goals: "soul_goals" };
const profilePhotoKey = "soul_profile_photo";
const state = { user: null, stories: [], therapists: [], supportTips: [], appointments: [], moodEntries: [], journals: [], goals: [], achievements: [], activeStoryIndex: 0 };
const appointmentSlotTemplates = [
  ["09:30", "10:15", "11:00", "13:30", "14:15", "16:00"],
  ["10:00", "10:45", "12:00", "14:00", "15:30", "17:00"],
  ["09:00", "11:30", "13:00", "14:45", "16:30"],
  ["10:30", "12:15", "13:45", "15:00", "16:45"],
  ["09:15", "10:45", "12:30", "15:15", "17:15"]
];

const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => Array.from(document.querySelectorAll(selector));

function tuneResponsiveUI() {
  const width = window.innerWidth || document.documentElement.clientWidth || 390;
  const height = window.innerHeight || document.documentElement.clientHeight || 720;
  document.documentElement.style.setProperty("--vh", `${height * 0.01}px`);
  document.documentElement.style.setProperty("--app-width", `${Math.min(width, 940)}px`);
  document.body.classList.toggle("is-compact", width < 430);
  document.body.classList.toggle("is-mobile-app", width < 768);

  const calendar = $("#calendarDays");
  if (calendar) {
    const available = Math.max(280, Math.min(calendar.clientWidth || width - 48, 720));
    const gap = width < 430 ? 5 : 8;
    const cell = Math.floor((available - gap * 6) / 7);
    document.documentElement.style.setProperty("--calendar-gap", `${gap}px`);
    document.documentElement.style.setProperty("--calendar-cell", `${Math.max(36, Math.min(cell, 82))}px`);
  }
}

function updateDashboardMetrics() {
  const doctorCount = $("#doctorCountMetric");
  if (doctorCount) doctorCount.textContent = String(state.therapists.length || localSeed.therapists.length);

  const appointmentCount = $("#appointmentCountMetric");
  if (appointmentCount) appointmentCount.textContent = String(state.appointments.length);

  const specialtyCounts = state.therapists.reduce((counts, therapist) => {
    const key = therapist.specialty || "Genel destek";
    counts[key] = (counts[key] || 0) + 1;
    return counts;
  }, {});
  const specialtyNames = Object.keys(specialtyCounts);
  const specialtyCountMetric = $("#specialtyCountMetric");
  const topSpecialtyMetric = $("#topSpecialtyMetric");
  if (specialtyCountMetric) specialtyCountMetric.textContent = String(specialtyNames.length);
  if (topSpecialtyMetric) {
    const top = specialtyNames.sort((a, b) => specialtyCounts[b] - specialtyCounts[a])[0];
    topSpecialtyMetric.textContent = top ? `En yoğun alan: ${top}` : "Uzman verisi bekleniyor";
  }

  const practiceCountMetric = $("#practiceCountMetric");
  const practiceMinutesMetric = $("#practiceMinutesMetric");
  const totalMinutes = state.supportTips.reduce((sum, tip) => sum + (Number(tip.durationMinutes) || 0), 0);
  if (practiceCountMetric) practiceCountMetric.textContent = String(state.supportTips.length);
  if (practiceMinutesMetric) practiceMinutesMetric.textContent = totalMinutes ? `${totalMinutes} dk rehberli pratik` : "Pratikler yükleniyor";

  const nextMetric = $("#nextAppointmentMetric");
  const nextDoctor = $("#nextAppointmentDoctor");
  if (nextMetric && nextDoctor) {
    const upcoming = [...state.appointments]
      .filter((item) => item.date >= todayIso())
      .sort((a, b) => `${a.date} ${a.time}`.localeCompare(`${b.date} ${b.time}`))[0];
    if (upcoming) {
      nextMetric.textContent = `${upcoming.time}`;
      nextDoctor.textContent = upcoming.therapistName;
    } else {
      nextMetric.textContent = "Yok";
      nextDoctor.textContent = "Plan ekleyebilirsin";
    }
  }

  renderMoodInsights();
  renderAdvancedPanel();
}

function moodLabel(score) {
  if (score >= 8) return "İyi";
  if (score >= 6) return "Dengede";
  if (score >= 4) return "Dalgalı";
  if (score > 0) return "Zor";
  return "Seç";
}

function dateOffsetIso(daysBack) {
  const date = new Date();
  date.setDate(date.getDate() - daysBack);
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")}`;
}

function renderMoodInsights() {
  const todayMood = state.moodEntries.find((entry) => entry.date === todayIso());
  const score = Number(todayMood?.score) || 0;
  const scoreText = $("#balanceScore");
  const progress = $("#balanceProgress");
  if (scoreText) scoreText.textContent = score ? moodLabel(score) : "Seç";
  if (progress) progress.style.width = `${score ? Math.max(12, score * 10) : 0}%`;

  $$("#moodPicker [data-mood]").forEach((button) => {
    button.classList.toggle("active", Number(button.dataset.mood) === score);
  });

  const bars = $$("#weeklyMoodBars i");
  bars.forEach((bar, index) => {
    const date = dateOffsetIso(bars.length - 1 - index);
    const entry = state.moodEntries.find((item) => item.date === date);
    const value = Number(entry?.score) || 1;
    bar.style.height = `${Math.max(14, value * 10)}%`;
    bar.classList.toggle("is-empty", !entry);
  });
}

async function loadMoodEntries() {
  const result = await callBridgeAsync("getMoodEntries");
  const remoteEntries = result.ok && Array.isArray(result.data) ? result.data : [];
  state.moodEntries = mergeByDate(readLocalMoodEntries(), remoteEntries);
  writeLocalMoodEntries(state.moodEntries);
  updateDashboardMetrics();
  renderAdvancedPanel();
}

function saveTodayMood(score) {
  const date = todayIso();
  state.moodEntries = mergeByDate(state.moodEntries, [{ id: `local-${date}`, date, score, note: "" }]);
  writeLocalMoodEntries(state.moodEntries);
  updateDashboardMetrics();

  callBridgeAsync("saveMoodEntry", date, String(score)).then((result) => {
    if (result.ok && Array.isArray(result.data)) {
      state.moodEntries = mergeByDate(state.moodEntries, result.data);
      writeLocalMoodEntries(state.moodEntries);
      updateDashboardMetrics();
      renderAdvancedPanel();
      toast("Bugunku ruh hali kaydedildi.");
      return;
    }
    toast(result.message || "Mood cihazda tutuldu; baglanti duzelince tekrar esitlenecek.");
  });
}

function moodStorageKey() {
  return `${storageKeys.moodEntries}_${state.user?.id || "guest"}`;
}

function readLocalMoodEntries() {
  try {
    const entries = JSON.parse(localStorage.getItem(moodStorageKey()) || "[]");
    return Array.isArray(entries) ? entries : [];
  } catch (_) {
    return [];
  }
}

function writeLocalMoodEntries(entries) {
  localStorage.setItem(moodStorageKey(), JSON.stringify(entries));
}

function mergeByDate(...groups) {
  const byDate = new Map();
  groups.flat().forEach((entry) => {
    if (entry?.date) byDate.set(entry.date, { ...entry, score: Number(entry.score) || 0 });
  });
  return Array.from(byDate.values()).sort((a, b) => String(a.date).localeCompare(String(b.date)));
}

function profileStorageKey() {
  return `${storageKeys.profile}_${state.user?.id || supabaseWebBridge.user()?.id || "guest"}`;
}

function readLocalProfile() {
  try {
    const profile = JSON.parse(localStorage.getItem(profileStorageKey()) || "{}");
    return profile && typeof profile === "object" ? profile : {};
  } catch (_) {
    return {};
  }
}

function writeLocalProfile(profile) {
  localStorage.setItem(profileStorageKey(), JSON.stringify(profile || {}));
}

function appointmentStorageKey() {
  return `${storageKeys.appointments}_${state.user?.id || "guest"}`;
}

function readLocalAppointments() {
  try {
    const appointments = JSON.parse(localStorage.getItem(appointmentStorageKey()) || "[]");
    return Array.isArray(appointments) ? appointments : [];
  } catch (_) {
    return [];
  }
}

function writeLocalAppointments(appointments) {
  localStorage.setItem(appointmentStorageKey(), JSON.stringify(appointments));
}

function appointmentSignature(item) {
  return `${item.therapistId}|${item.date}|${item.time}`;
}

function mergeAppointments(...groups) {
  const bySlot = new Map();
  groups.flat().forEach((appointment) => {
    if (appointment?.therapistId && appointment?.date && appointment?.time) {
      bySlot.set(appointmentSignature(appointment), appointment);
    }
  });
  return Array.from(bySlot.values()).sort((a, b) => `${a.date} ${a.time}`.localeCompare(`${b.date} ${b.time}`));
}

function scopedStorageKey(base) {
  return `${base}_${state.user?.id || "guest"}`;
}

function readJsonList(key) {
  try {
    const value = JSON.parse(localStorage.getItem(key) || "[]");
    return Array.isArray(value) ? value : [];
  } catch (_) {
    return [];
  }
}

function writeJsonList(key, value) {
  localStorage.setItem(key, JSON.stringify(value || []));
}

async function loadAdvancedLocalState() {
  const localJournals = readJsonList(scopedStorageKey(storageKeys.journals));
  const journalResult = await callBridgeAsync("getJournalEntries");
  const remoteJournals = journalResult.ok && Array.isArray(journalResult.data) ? journalResult.data : [];
state.journals = mergeJournals(localJournals, remoteJournals);
  saveJournals();
  state.goals = readJsonList(scopedStorageKey(storageKeys.goals));
  state.achievements = computeAchievements();
  renderAdvancedPanel();
}

function mergeById(...groups) {
  const byId = new Map();
  groups.flat().forEach((item) => {
    if (item && item.id) byId.set(String(item.id), item);
  });
  return Array.from(byId.values()).sort((a, b) => String(b.createdAt || "").localeCompare(String(a.createdAt || "")));
}

function mergeJournals(...groups) {
  const byContent = new Map();

  groups.flat().forEach((item) => {
    if (!item) return;

    const key = `${item.title}|${item.content}|${item.createdAt}`;

    const old = byContent.get(key);
    if (!old) {
      byContent.set(key, item);
      return;
    }

    if (String(old.id).startsWith("local-") && !String(item.id).startsWith("local-")) {
      byContent.set(key, item);
    }
  });

  return Array.from(byContent.values())
    .sort((a, b) => String(b.createdAt || "").localeCompare(String(a.createdAt || "")));
}

function saveJournals() {
  writeJsonList(scopedStorageKey(storageKeys.journals), state.journals);
}

function saveGoals() {
  writeJsonList(scopedStorageKey(storageKeys.goals), state.goals);
}

function filteredMoodEntries() {
  const range = $("#moodRangeFilter")?.value || "7";
  if (range === "all") return [...state.moodEntries];
  const days = Number(range);
  const threshold = dateOffsetIso(days - 1);
  return state.moodEntries.filter((entry) => entry.date >= threshold);
}

function moodStats(entries = filteredMoodEntries()) {
  const scores = entries.map((entry) => Number(entry.score)).filter(Boolean);
  if (!scores.length) return { count: 0, avg: 0, high: 0, low: 0, lastDate: "" };
  return {
    count: scores.length,
    avg: scores.reduce((sum, value) => sum + value, 0) / scores.length,
    high: Math.max(...scores),
    low: Math.min(...scores),
    lastDate: entries.map((entry) => entry.date).sort().at(-1) || ""
  };
}

function buildMoodInsight() {
  const current = state.moodEntries.filter((entry) => entry.date >= dateOffsetIso(6));
  const previous = state.moodEntries.filter((entry) => entry.date >= dateOffsetIso(13) && entry.date < dateOffsetIso(6));
  const currentAvg = moodStats(current).avg;
  const previousAvg = moodStats(previous).avg;
  if (!current.length) {
    return { title: "Veri bekleniyor", message: "Bugün bir mood kaydı eklediğinde akıllı yorum burada oluşacak." };
  }
  if (current.length >= 5) {
    return { title: "Düzenli takip", message: "Son 7 günde düzenli kayıt oluşturmuşsun. Bu, duygu değişimini okumayı kolaylaştırır." };
  }
  if (previous.length && currentAvg > previousAvg + 0.5) {
    return { title: "Yükselen trend", message: "Bu hafta ruh halin geçen haftaya göre daha olumlu görünüyor." };
  }
  if (previous.length && currentAvg < previousAvg - 0.5) {
    return { title: "Nazik mola", message: "Son günlerde mood skorunda düşüş var. Kısa bir yürüyüş veya nefes egzersizi iyi gelebilir." };
  }
  return { title: "Dengeli seyir", message: "Mood kayıtların dengeli ilerliyor. Küçük notlar eklemek örüntüleri daha görünür yapar." };
}

function computeAchievements() {
  const achievements = [
    { id: "first_mood", title: "İlk Mood Kaydı", description: "İlk ruh hali kaydını oluşturdun.", unlocked: state.moodEntries.length > 0 },
    { id: "ten_moods", title: "10 Mood Kaydı", description: "10 farklı mood kaydına ulaştın.", unlocked: state.moodEntries.length >= 10 },
    { id: "first_appointment", title: "İlk Randevu", description: "İlk seansını planladın.", unlocked: state.appointments.length > 0 },
    { id: "first_journal", title: "İlk Günlük Yazısı", description: "İlk günlük notunu yazdın.", unlocked: state.journals.length > 0 },
    { id: "seven_day", title: "7 Gün Seri", description: "Son 7 güne yayılan takip serisi.", unlocked: state.moodEntries.filter((entry) => entry.date >= dateOffsetIso(6)).length >= 7 }
  ];
  return achievements.filter((item) => item.unlocked).map((item) => ({ ...item, unlockedAt: todayIso() }));
}

function renderMoodLineChart(entries) {
  const svg = $("#moodLineChart");
  if (!svg) return;
  if (!entries.length) {
    svg.innerHTML = `<text x="160" y="72" text-anchor="middle">Mood verisi yok</text>`;
    return;
  }
  const sorted = [...entries].sort((a, b) => a.date.localeCompare(b.date)).slice(-14);
  const points = sorted.map((entry, index) => {
    const x = sorted.length === 1 ? 160 : 18 + (index * (284 / (sorted.length - 1)));
    const y = 126 - (Number(entry.score) / 10) * 104;
    return `${x},${y}`;
  }).join(" ");
  const circles = sorted.map((entry, index) => {
    const [x, y] = points.split(" ")[index].split(",");
    return `<circle cx="${x}" cy="${y}" r="4"><title>${entry.date}: ${entry.score}</title></circle>`;
  }).join("");
  svg.innerHTML = `<polyline points="${points}"></polyline>${circles}`;
}

function renderMoodDistribution(entries) {
  const node = $("#moodDistributionChart");
  if (!node) return;
  const groups = [
    { label: "Zor", min: 1, max: 3 },
    { label: "Dalgalı", min: 4, max: 5 },
    { label: "Dengede", min: 6, max: 7 },
    { label: "İyi", min: 8, max: 10 }
  ];
  const total = Math.max(1, entries.length);
  node.innerHTML = groups.map((group) => {
    const count = entries.filter((entry) => Number(entry.score) >= group.min && Number(entry.score) <= group.max).length;
    return `<div><span>${group.label}</span><i style="width:${Math.max(4, (count / total) * 100)}%"></i><strong>${count}</strong></div>`;
  }).join("");
}

function computeGoalProgress(goal) {
  if (goal.goalType === "journal_weekly") return state.journals.filter((item) => item.createdAt >= dateOffsetIso(6)).length;
  if (goal.goalType === "appointment") return state.appointments.length;
  return state.moodEntries.filter((item) => item.date >= dateOffsetIso(6)).length;
}

function renderAdvancedPanel() {
  const entries = filteredMoodEntries();
  const stats = moodStats(entries);
  const insight = buildMoodInsight();
  state.achievements = computeAchievements();

  if ($("#avgMoodMetric")) $("#avgMoodMetric").textContent = stats.count ? stats.avg.toFixed(1) : "-";
  if ($("#moodRecordMetric")) $("#moodRecordMetric").textContent = `${stats.count} kayıt`;
  if ($("#moodHighLowMetric")) $("#moodHighLowMetric").textContent = stats.count ? `${stats.high} / ${stats.low}` : "-";
  if ($("#lastMoodMetric")) $("#lastMoodMetric").textContent = stats.lastDate ? `Son kayıt: ${stats.lastDate}` : "Son kayıt yok";
  if ($("#moodInsightTitle")) $("#moodInsightTitle").textContent = insight.title;
  if ($("#moodInsightMessage")) $("#moodInsightMessage").textContent = insight.message;
  if ($("#latestAchievementMetric")) $("#latestAchievementMetric").textContent = state.achievements.at(-1)?.title || "-";
  if ($("#achievementCountMetric")) $("#achievementCountMetric").textContent = `${state.achievements.length} rozet`;
  renderMoodLineChart(entries);
  renderMoodDistribution(entries);
  renderJournals();
  renderGoals();
  renderAchievements();
}

function renderJournals() {
  const list = $("#journalList");
  if (!list) return;
  const query = ($("#panelSearch")?.value || "").toLocaleLowerCase("tr");
  const sort = $("#panelSort")?.value || "newest";
  let journals = [...state.journals].filter((item) => `${item.title} ${item.content}`.toLocaleLowerCase("tr").includes(query));
  journals = mergeJournals(journals);
  journals.sort((a, b) => sort === "oldest" ? a.createdAt.localeCompare(b.createdAt) : b.createdAt.localeCompare(a.createdAt));
  list.innerHTML = journals.length ? journals.map((item) => `
    <article class="journal-card">
      <div><strong>${item.title}</strong><small>${item.createdAt}</small><p>${item.content}</p></div>
      <button class="mini-action" type="button" data-delete-journal="${item.id}">Sil</button>
    </article>
  `).join("") : `<div class="empty-state">Henüz günlük yazısı yok.</div>`;
}

function renderGoals() {
  const list = $("#goalList");
  if (!list) return;
  list.innerHTML = state.goals.length ? state.goals.map((goal) => {
    const current = computeGoalProgress(goal);
    const pct = Math.min(100, Math.round((current / Math.max(1, Number(goal.targetValue))) * 100));
    return `<article class="goal-card"><div><strong>${goal.title}</strong><small>${current}/${goal.targetValue} tamamlandı</small><div class="soft-progress"><span style="width:${pct}%"></span></div></div><button class="mini-action" type="button" data-delete-goal="${goal.id}">Sil</button></article>`;
  }).join("") : `<div class="empty-state">Aktif hedef yok.</div>`;
}

function renderAchievements() {
  const list = $("#achievementList");
  if (!list) return;
  list.innerHTML = state.achievements.length ? state.achievements.map((item) => `<article class="achievement-card"><strong>${item.title}</strong><p>${item.description}</p></article>`).join("") : `<div class="empty-state">Rozetler veri girdikçe açılacak.</div>`;
}

function downloadTextFile(filename, content, type = "text/plain;charset=utf-8") {
  const blob = new Blob([content], { type });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = filename;
  link.click();
  URL.revokeObjectURL(url);
}

function toCsv(rows, columns) {
  const esc = (value) => `"${String(value ?? "").replaceAll('"', '""')}"`;
  return [columns.join(","), ...rows.map((row) => columns.map((column) => esc(row[column])).join(","))].join("\n");
}

function exportMonthlyReport() {
  const stats = moodStats(state.moodEntries);
  const insight = buildMoodInsight();
  const profile = readLocalProfile();
  const lines = [
    "SOOUL Aylık Rapor",
    `Kullanıcı: ${profile.fullName || state.user?.displayName || "SOOUL Kullanıcısı"}`,
    `Rapor tarihi: ${todayIso()}`,
    `Ortalama mood: ${stats.count ? stats.avg.toFixed(1) : "-"}`,
    `En yüksek mood: ${stats.high || "-"}`,
    `En düşük mood: ${stats.low || "-"}`,
    `Toplam mood kaydı: ${state.moodEntries.length}`,
    `Toplam günlük yazısı: ${state.journals.length}`,
    `Toplam randevu: ${state.appointments.length}`,
    `Rozetler: ${state.achievements.map((item) => item.title).join(", ") || "-"}`,
    `Akıllı yorum: ${insight.title} - ${insight.message}`
  ];
  downloadTextFile(`sooul-aylik-rapor-${todayIso()}.pdf`, lines.join("\n"), "application/pdf");
}
function callBridge(method, ...args) {
  if (!bridge || typeof bridge[method] !== "function") return { ok: false, message: "Veri bağlantısı bulunamadı." };
  try { return JSON.parse(bridge[method](...args)); }
  catch (_) { return { ok: false, message: "İşlem tamamlanamadı." }; }
}

async function callBridgeAsync(method, ...args) {
  if (!bridge || typeof bridge[method] !== "function") return { ok: false, message: "Veri bağlantısı bulunamadı." };
  try {
    const result = bridge[method](...args);
    const resolved = result && typeof result.then === "function" ? await result : result;
    return typeof resolved === "string" ? JSON.parse(resolved) : resolved;
  } catch (error) {
    const message = error?.message || "İşlem tamamlanamadı.";
    if (/Oturum süresi doldu|JWT expired|invalid jwt|token is expired/i.test(message) && !$("#authView")?.classList.contains("hidden")) {
      return { ok: false, message };
    }
    if (/Oturum süresi doldu|JWT expired|invalid jwt|token is expired/i.test(message) && typeof showAuth === "function") {
      showAuth();
    }
    return { ok: false, message };
  }
}

function hasInternetAccess() {
  if (bridge && typeof bridge.isOnline === "function") {
    const result = callBridge("isOnline");
    return result.ok ? Boolean(result.data) : false;
  }
  return navigator.onLine;
}

function toast(message) {
  const node = $("#toast");
  if (!node) return;
  node.textContent = message;
  node.classList.remove("hidden");
  window.clearTimeout(toast.timer);
  toast.timer = window.setTimeout(() => node.classList.add("hidden"), 2600);
}

function applyProfilePhoto(photoData) {
  const avatar = $("#profileAvatarLetter");
  const preview = $("#profilePhotoPreview");
  if (photoData) {
    [avatar, preview].filter(Boolean).forEach((node) => {
      node.style.backgroundImage = `url('${photoData}')`;
      node.classList.add("has-photo");
      node.textContent = "";
    });
  } else {
    [avatar, preview].filter(Boolean).forEach((node) => {
      node.style.backgroundImage = "";
      node.classList.remove("has-photo");
    });
  }
}

function todayIso() {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}-${String(now.getDate()).padStart(2, "0")}`;
}

function isPastDate(dateText) {
  return Boolean(dateText) && dateText < todayIso();
}

function getAvailableSlots(therapistId, dateText) {
  if (!therapistId || !dateText || isPastDate(dateText)) return [];
  const therapistOffset = stableSlotOffset(therapistId);
  const dayOffset = new Date(`${dateText}T00:00:00`).getDay();
  const template = appointmentSlotTemplates[(therapistOffset + dayOffset) % appointmentSlotTemplates.length];
  const taken = new Set(state.appointments
    .filter((item) => String(item.therapistId) === String(therapistId) && item.date === dateText)
    .map((item) => item.time));
  return template.filter((slot) => !taken.has(slot));
}

function stableSlotOffset(value) {
  const text = String(value || "");
  if (/^\d+$/.test(text)) return Number(text);
  return Array.from(text).reduce((sum, char) => sum + char.charCodeAt(0), 0);
}

function renderAvailableSlotPills(slots, dateText) {
  const pills = $("#availableSlotPills");
  if (!pills) return;
  if (!dateText) {
    pills.innerHTML = `<span>Tarih sec</span>`;
    return;
  }
  if (!slots.length) {
    pills.innerHTML = `<span>Uygun saat yok</span>`;
    return;
  }
  pills.innerHTML = slots.map((slot) => `<button type="button" data-slot="${slot}">${slot}</button>`).join("");
}

function updateAppointmentSlots() {
  const timeSelect = $("#appointmentTime");
  if (!timeSelect) return;
  const therapistId = $("#therapistSelect").value;
  const dateText = $("#appointmentDate").value;

  if (!dateText) {
    timeSelect.innerHTML = `<option value="">Once tarih secin</option>`;
    renderAvailableSlotPills([], "");
    return;
  }

  if (isPastDate(dateText)) {
    timeSelect.innerHTML = `<option value="">Gecmis tarihe randevu alinamaz</option>`;
    renderAvailableSlotPills([], dateText);
    toast("Gecmis bir tarihe randevu alinamaz.");
    return;
  }

  const slots = getAvailableSlots(therapistId, dateText);
  renderAvailableSlotPills(slots, dateText);
  timeSelect.innerHTML = slots.length
    ? `<option value="">Saat secin</option>${slots.map((slot) => `<option value="${slot}">${slot}</option>`).join("")}`
    : `<option value="">Bu gun icin uygun saat yok</option>`;
}
function persistSession(user) {
  if (user) localStorage.setItem(storageKeys.session, JSON.stringify(user));
  else localStorage.removeItem(storageKeys.session);
}

async function readStoredSession() {
  const nativeSession = await callBridgeAsync("getSession");
  if (nativeSession.ok && nativeSession.data) return nativeSession.data;
  if (nativeBridge) return null;

  return null;
}

function showAuth() {
  state.user = null;
  persistSession(null);
  $("#appView").classList.add("hidden");
  $("#authView").classList.remove("hidden");
  localStorage.setItem(storageKeys.currentView, "homeView");
}

async function showApp(user) {
  state.user = user;
  persistSession(user);
  tuneResponsiveUI();
  $("#authView").classList.add("hidden");
  $("#appView").classList.remove("hidden");
  await loadTherapists();
  await loadStories();
  await loadSupport();
  await loadAppointments();
  await loadMoodEntries();
  await loadAdvancedLocalState();
  await loadProfile();
  switchView(localStorage.getItem(storageKeys.currentView) || "homeView", { remember: false });
  renderTodayTitle();
  $("#appointmentDate").min = todayIso();
  updateAppointmentSlots();
  updateDashboardMetrics();
  window.requestAnimationFrame(tuneResponsiveUI);
}

async function startApp() {
  tuneResponsiveUI();
  $("#splashScreen").classList.add("hidden");
  $("#mainShell").classList.remove("hidden");
  const session = await readStoredSession();
  if (session) await showApp(session);
  else showAuth();
}

async function bootApp() {
  tuneResponsiveUI();
  const session = await readStoredSession();
  if (!session) {
    $("#splashScreen").classList.remove("hidden");
    return;
  }
  $("#splashScreen").classList.add("hidden");
  $("#mainShell").classList.remove("hidden");
  await showApp(session);
}

function decorateStories(stories) {
  const textStories = stories
    .filter((story) => !story.imageOnly && !story.visualOnly)
    .map((story, index) => ({
      ...story,
      image: undefined,
      imageOnly: false,
      visualOnly: false,
      tone: story.tone || textStoryVisuals[index % textStoryVisuals.length].tone,
      subtitle: story.subtitle || textStoryVisuals[index % textStoryVisuals.length].subtitle,
      symbol: story.symbol || textStoryVisuals[index % textStoryVisuals.length].symbol
    }));
  return textStories.flatMap((story, index) => {
    const visual = visualStoryAssets[index % visualStoryAssets.length];
    return visual ? [story, visual] : [story];
  });
}

async function loadStories() {
  const result = await callBridgeAsync("getDailyStories");
  const rawStories = result.ok && Array.isArray(result.data) && result.data.length ? result.data : localSeed.stories;
  state.stories = decorateStories(rawStories);
  $("#storyList").innerHTML = state.stories.map((story, index) => `
    <button class="story-bubble" type="button" onclick="openStoryModal(${index})" aria-label="${story.title}">
      <span class="story-ring story-tone-${story.tone || "sage"} ${story.imageOnly || story.visualOnly ? `story-ring-visual story-generated-${story.visualTheme || "sage"}` : ""}" style="${story.imageOnly && story.image ? `--story-thumb: url('${story.image}')` : ""}">
        <span class="story-avatar-inside"></span>
      </span>
      <span>${story.subtitle || story.mood}</span>
    </button>
  `).join("");
  const previewStory = state.stories.find((story) => !story.imageOnly && story.message);
  if (previewStory) $("#dailyPreview").textContent = `"${previewStory.message}"`;
  tuneResponsiveUI();
}

function setStoryProgress(value) {
  const activeBar = $(".story-segment.active .story-segment-fill");
  if (activeBar) activeBar.style.width = `${value}%`;
}

function renderStorySegments(activeIndex) {
  $("#storySegmentProgress").innerHTML = state.stories.map((_, index) => `
    <span class="story-segment ${index === activeIndex ? "active" : ""}">
      <span class="story-segment-fill" style="width:${index < activeIndex ? 100 : 0}%"></span>
    </span>
  `).join("");
}

function renderStory(index) {
  const story = state.stories[index];
  if (!story) return finishStories();
  state.activeStoryIndex = index;
  renderStorySegments(index);
  $("#storyModalTitle").textContent = story.title;
  $("#storyModalMessage").textContent = story.message;
  $("#storyModalMood").textContent = story.mood;
  $("#storyModal").className = `story-modal story-modal-${story.tone || "sage"} ${story.imageOnly || story.visualOnly ? "story-modal-visual" : "story-modal-text"}`;
  const imageNode = $("#storyModalImage");
  imageNode.className = `story-modal-image hidden`;
  imageNode.innerHTML = "";
  if (story.visualOnly) {
    imageNode.style.backgroundImage = "";
    imageNode.className = `story-modal-image story-generated-card story-generated-${story.visualTheme || "sage"}`;
    imageNode.innerHTML = `<span>${story.visualQuote}</span>`;
    imageNode.classList.remove("hidden");
  } else if (story.image) {
    imageNode.style.backgroundImage = `url('${story.image}')`;
    imageNode.classList.remove("hidden");
  } else {
    imageNode.style.backgroundImage = "";
    imageNode.classList.add("hidden");
  }
  $("#storyModalTitle").classList.toggle("hidden", Boolean(story.imageOnly || story.visualOnly));
  $("#storyModalMessage").classList.toggle("hidden", Boolean(story.imageOnly || story.visualOnly));
  $(".story-aesthetic-art").textContent = story.symbol && story.symbol.length <= 8 ? story.symbol : "𓆩♡𓆪";
  $("#storyModal").classList.remove("hidden");
  setStoryProgress(0);

  let width = 0;
  clearInterval(window.storyTimer);
  window.storyTimer = setInterval(() => {
    width += 1;
    setStoryProgress(width);
    if (width >= 100) nextStory();
  }, 45);
}

function renderTodayTitle() {
  const node = $("#todayTitle");
  if (!node) return;
  const today = new Date();
  node.textContent = new Intl.DateTimeFormat("tr-TR", {
    weekday: "long",
    day: "numeric",
    month: "long"
  }).format(today);
}

function nextStory() {
  clearInterval(window.storyTimer);
  if (state.activeStoryIndex < state.stories.length - 1) renderStory(state.activeStoryIndex + 1);
  else finishStories();
}

function finishStories() {
  clearInterval(window.storyTimer);
  setStoryProgress(0);
  $("#storyModal").classList.add("hidden");
  switchView("homeView");
}

window.openStoryModal = function(index) {
  if (!state.stories.length) return;
  renderStory(Math.max(0, Math.min(index, state.stories.length - 1)));
};



function renderCalendar() {
  const daysContainer = $("#calendarDays");
  if (!daysContainer) return;

  const today = new Date();
  const year = today.getFullYear();
  const month = today.getMonth();
  const monthTitle = new Intl.DateTimeFormat("tr-TR", { month: "long", year: "numeric" }).format(today);
  $("#calendarMonthYear").textContent = monthTitle.charAt(0).toUpperCase() + monthTitle.slice(1);
  daysContainer.innerHTML = "";

  const firstDay = new Date(year, month, 1);
  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const startOffset = (firstDay.getDay() + 6) % 7;
  const appointmentsByDate = state.appointments.reduce((days, appointment) => {
    if (!appointment.date) return days;
    days[appointment.date] = days[appointment.date] || [];
    days[appointment.date].push(appointment);
    return days;
  }, {});
  const bookedDays = new Set(Object.keys(appointmentsByDate)
    .map((dateText) => {
      const date = new Date(`${dateText}T00:00:00`);
      return date.getFullYear() === year && date.getMonth() === month ? date.getDate() : null;
    })
    .filter(Boolean));
  const detailPanel = $("#calendarAppointmentInfo");
  if (detailPanel) {
    detailPanel.classList.add("hidden");
    detailPanel.innerHTML = "";
  }
  const isoDate = (day) => `${year}-${String(month + 1).padStart(2, "0")}-${String(day).padStart(2, "0")}`;

  for (let i = 0; i < startOffset; i += 1) {
    const emptyCell = document.createElement("span");
    emptyCell.className = "calendar-day-cell is-empty";
    daysContainer.appendChild(emptyCell);
  }

  for (let day = 1; day <= daysInMonth; day += 1) {
    const isCurrent = day === today.getDate();
    const hasApp = bookedDays.has(day);
    const dayCell = document.createElement("button");
    dayCell.type = "button";
    dayCell.className = `calendar-day-cell ${isCurrent ? "current" : ""} ${hasApp ? "has-appointment" : ""}`;
    dayCell.innerHTML = `<span>${day}</span>`;
    dayCell.setAttribute("aria-label", `${day} ${monthTitle}${hasApp ? ", randevu var" : ""}`);
    dayCell.dataset.date = isoDate(day);
    daysContainer.appendChild(dayCell);
  }
  tuneResponsiveUI();
}

function renderAppointmentDayDetails(dateText) {
  const panel = $("#calendarAppointmentInfo");
  if (!panel) return;
  const appointments = state.appointments.filter((appointment) => appointment.date === dateText);
  if (!appointments.length) {
    panel.classList.add("hidden");
    panel.innerHTML = "";
    return;
  }
  const dateLabel = new Intl.DateTimeFormat("tr-TR", {
    weekday: "long",
    day: "numeric",
    month: "long"
  }).format(new Date(`${dateText}T00:00:00`));
  panel.innerHTML = `
    <span class="calendar-detail-symbol">𐙚</span>
    <div>
      <strong>${dateLabel}</strong>
      ${appointments.map((item) => `
        <p>${item.time} · ${item.therapistName}</p>
        <small>${item.format}</small>
      `).join("")}
    </div>
  `;
  panel.classList.remove("hidden");
}

async function loadTherapists() {
  const result = await callBridgeAsync("getTherapists");
const therapistData = result.ok && Array.isArray(result.data) && result.data.length
  ? result.data
  : localSeed.therapists;

state.therapists = therapistData.filter((item, index, self) =>
  index === self.findIndex((t) =>
    String(t.name).trim().toLowerCase() === String(item.name).trim().toLowerCase()
  )
);
  const select = $("#therapistSpecialtyFilter");
  const specialties = Array.from(new Set(state.therapists.map((item) => item.specialty)));
  select.innerHTML = `<option value="all">Tüm Alanlar</option>` + specialties.map((s) => `<option value="${s}">${s}</option>`).join("");
  renderTherapists();
  $("#therapistSelect").innerHTML = state.therapists.map((item) => `<option value="${item.id}">${item.name}</option>`).join("");
  updateAppointmentSlots();
  updateDashboardMetrics();
}

function renderTherapists() {
  const filter = $("#therapistSpecialtyFilter").value;
  const sort = $("#therapistSort").value;
  let list = [...state.therapists];
  if (filter !== "all") list = list.filter((item) => item.specialty === filter);
  if (sort === "nameAsc") list.sort((a, b) => a.name.localeCompare(b.name, "tr"));
  else list.sort((a, b) => b.rating - a.rating);

  if (!list.length) {
    $("#therapistList").innerHTML = `<div class="empty-state">Hekim listesi şu an hazırlanıyor.</div>`;
    return;
  }

  $("#therapistList").innerHTML = list.map((item) => `
    <article class="therapist-card">
      <div class="doctor-avatar">${item.name.charAt(0)}</div>
      <div class="therapist-info">
        <h4>${item.name}</h4>
        <p>${item.specialty}</p>
        <span class="rating-line">★ ${Number(item.rating).toFixed(1)}</span>
        <small>${item.supportTips}</small>
      </div>
      <button class="mini-action" type="button" data-book="${item.id}">Seç</button>
    </article>
  `).join("");
}

async function loadSupport() {
  const result = await callBridgeAsync("getSupportTips");
  if (!result.ok) return;
  state.supportTips = result.data || [];
  renderSupportFilters();
  renderSupportTips();
  updateDashboardMetrics();
}

function renderSupportFilters() {
  const select = $("#supportCategoryFilter");
  const current = select.value || "all";
  const categories = Array.from(new Set(state.supportTips.map((tip) => tip.category)));
  select.innerHTML = `<option value="all">Tüm Kategoriler</option>${categories.map((cat) => `<option value="${cat}">${cat}</option>`).join("")}`;
  select.value = categories.includes(current) ? current : "all";
}

function renderSupportTips() {
  const list = $("#supportList");
  const category = $("#supportCategoryFilter").value;
  const sort = $("#supportSort").value;
  let tips = [...state.supportTips];
  if (category !== "all") tips = tips.filter((tip) => tip.category === category);
  if (sort === "short") tips.sort((a, b) => a.durationMinutes - b.durationMinutes);
  else if (sort === "long") tips.sort((a, b) => b.durationMinutes - a.durationMinutes);

  list.innerHTML = tips.map((tip) => `
    <article class="tip-card">
      <span class="tip-meta">${tip.category} · ${tip.durationMinutes} dk</span>
      <h4>${tip.title}</h4>
      <p>${tip.body}</p>
    </article>
  `).join("");
}

async function loadAppointments() {
  const result = await callBridgeAsync("getAppointments");
  state.appointments = result.ok ? (result.data || []) : [];
  renderCalendar();
  updateAppointmentSlots();
  updateDashboardMetrics();
  const list = $("#appointmentList");
  if (!result.ok) {
    list.innerHTML = `<div class="empty-state">${result.message}</div>`;
    return;
  }
  if (!state.appointments.length) {
    list.innerHTML = `<div class="empty-state">Planlanmış bir seansınız bulunmuyor.</div>`;
    return;
  }
  list.innerHTML = state.appointments.map((item) => `
    <div class="appointment-card">
      <div><strong>${item.therapistName}</strong><p>${item.date} · ${item.time} (${item.format})</p></div>
      <button class="mini-action" type="button" data-delete="${item.localId}">İptal Et</button>
    </div>
  `).join("");
}

async function loadProfile() {
  const result = await callBridgeAsync("getProfile");
  const data = result.ok ? (result.data || {}) : {};
  const fallbackName = state.user?.fullName || state.user?.displayName || "SOOUL Kullanıcısı";

  $("#profileName").value = data.fullName || fallbackName;
  $("#profilePhone").value = data.phone || "";
  $("#profileBirthDate").value = data.birthDate || "";
  $("#profileEmergency").value = data.emergencyContact || "";
  $("#profileNotes").value = data.notes || "";

  $("#displayProfileName").textContent = data.fullName || fallbackName;
  $("#displayProfilePhone").textContent = data.phone || "-";
  $("#displayProfileBirth").textContent = data.birthDate || "-";
  $("#displayProfileEmergency").textContent = data.emergencyContact || "-";
  $("#displayProfileNotes").textContent = data.notes || "Henüz bir farkındalık notu eklenmedi.";
  const profilePhoto = data.avatarUrl || localStorage.getItem(profilePhotoKey);
  applyProfilePhoto(profilePhoto);
  if (!profilePhoto) {
    const initial = (data.fullName || fallbackName || "S").charAt(0).toUpperCase();
    $("#profileAvatarLetter").textContent = initial;
    const preview = $("#profilePhotoPreview span") || $("#profilePhotoPreview");
    if (preview) preview.textContent = initial;
  }
}

function switchView(viewId, options = {}) {
  const nextView = $(`#${viewId}`) ? viewId : "homeView";
  $$("[data-view]").forEach((item) => item.classList.toggle("active", item.dataset.view === nextView));
  $$(".view").forEach((view) => view.classList.add("hidden"));
  $(`#${nextView}`).classList.remove("hidden");
  if (options.remember !== false) localStorage.setItem(storageKeys.currentView, nextView);
  window.requestAnimationFrame(tuneResponsiveUI);
}

$("#startAppBtn").addEventListener("click", (event) => {
  event.stopPropagation();
  startApp();
});
$("#splashScreen").addEventListener("click", startApp);
$(".story-modal-close").addEventListener("click", (event) => {
  event.stopPropagation();
  clearInterval(window.storyTimer);
  $("#storyModal").classList.add("hidden");
});
$("#storyModal").addEventListener("click", nextStory);

$$("[data-view]").forEach((btn) => btn.addEventListener("click", () => switchView(btn.dataset.view)));

$$("[data-auth-tab]").forEach((btn) => btn.addEventListener("click", () => {
  const isLogin = btn.dataset.authTab === "login";
  $$("[data-auth-tab]").forEach((tab) => tab.classList.toggle("active", tab === btn));
  $("#loginForm").classList.toggle("hidden", !isLogin);
  $("#registerForm").classList.toggle("hidden", isLogin);
}));

$("#therapistList").addEventListener("click", (event) => {
  const therapistId = event.target.dataset.book;
  if (!therapistId) return;
  switchView("appointmentsView");
  $("#therapistSelect").value = therapistId;
  updateAppointmentSlots();
});

$("#calendarDays").addEventListener("click", (event) => {
  const day = event.target.closest(".calendar-day-cell");
  if (!day || !day.dataset.date) return;
  renderAppointmentDayDetails(day.dataset.date);
});

$("#appointmentForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const therapist = state.therapists.find((item) => String(item.id) === $("#therapistSelect").value);
  if (!therapist) return;
  const selectedDate = $("#appointmentDate").value;
  const selectedTime = $("#appointmentTime").value;
  if (isPastDate(selectedDate)) return toast("Geçmiş bir tarihe randevu alınamaz.");
  if (!selectedTime || !getAvailableSlots(therapist.id, selectedDate).includes(selectedTime)) {
    updateAppointmentSlots();
    return toast("Lütfen doktorun uygun saatlerinden birini seçin.");
  }
  const result = await callBridgeAsync("addAppointment", therapist.name, selectedDate, selectedTime, $("#appointmentFormat").value, String(therapist.id));
  if (!result.ok) return toast(result.message || "Randevu oluşturulamadı.");
  $("#appointmentForm").reset();
  $("#appointmentDate").min = todayIso();
  await loadAppointments();
  toast("Randevunuz takvime eklendi.");
});

$("#appointmentList").addEventListener("click", async (event) => {
  const id = event.target.dataset.delete;
  if (!id) return;
  await callBridgeAsync("deleteAppointment", String(id));
  await loadAppointments();
  toast("Randevu iptal edildi.");
});

$("#availableSlotPills")?.addEventListener("click", (event) => {
  const slot = event.target.closest("[data-slot]")?.dataset.slot;
  if (!slot) return;
  $("#appointmentTime").value = slot;
});

$("#moodPicker")?.addEventListener("click", (event) => {
  const button = event.target.closest("[data-mood]");
  if (!button) return;
  saveTodayMood(Number(button.dataset.mood));
});

$("#loginForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const result = await callBridgeAsync("login", $("#loginEmail").value, $("#loginPassword").value);
  if (!result.ok) return toast(result.message || "Giriş yapılamadı.");
  await showApp(result.data);
});

$("#registerForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const result = await callBridgeAsync("register", $("#registerName").value, $("#registerEmail").value, $("#registerPassword").value);
  if (!result.ok) return toast(result.message || "Kayıt oluşturulamadı.");
  await showApp(result.data);
});

$("#toggleEditProfileBtn").addEventListener("click", () => {
  $("#profileDisplayCard").classList.add("hidden");
  $("#profileForm").classList.remove("hidden");
});

$("#cancelEditProfileBtn").addEventListener("click", () => {
  $("#profileForm").classList.add("hidden");
  $("#profileDisplayCard").classList.remove("hidden");
  loadProfile();
});

$("#profileForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const result = await callBridgeAsync("saveProfile", $("#profileName").value, $("#profilePhone").value, $("#profileBirthDate").value, $("#profileEmergency").value, $("#profileNotes").value);
  if (!result.ok) return toast(result.message || "Profil güncellenemedi.");
  await loadProfile();
  $("#profileForm").classList.add("hidden");
  $("#profileDisplayCard").classList.remove("hidden");
  toast("Profil başarıyla güncellendi.");
});

$("#profilePhoto").addEventListener("change", (event) => {
  const file = event.target.files?.[0];
  if (!file) return;
  const reader = new FileReader();
  reader.addEventListener("load", async () => {
    const photoData = String(reader.result);
    localStorage.setItem(profilePhotoKey, photoData);
    const result = await callBridgeAsync("saveProfilePhoto", photoData);
    applyProfilePhoto(photoData);
    toast(result.ok ? "Profil fotoğrafı kaydedildi." : (result.message || "Profil fotoğrafı cihazda kaydedildi."));
  });
  reader.readAsDataURL(file);
});

$("#logoutBtn").addEventListener("click", () => {
  callBridgeAsync("logout");
  showAuth();
});

$("#therapistSpecialtyFilter").addEventListener("change", renderTherapists);
$("#therapistSort").addEventListener("change", renderTherapists);
$("#supportCategoryFilter").addEventListener("change", renderSupportTips);
$("#supportSort").addEventListener("change", renderSupportTips);
$("#therapistSelect").addEventListener("change", updateAppointmentSlots);
$("#appointmentDate").addEventListener("change", updateAppointmentSlots);
$("#panelSearch")?.addEventListener("input", renderAdvancedPanel);
$("#panelSort")?.addEventListener("change", renderAdvancedPanel);
$("#moodRangeFilter")?.addEventListener("change", renderAdvancedPanel);
$("#journalForm")?.addEventListener("submit", async (event) => {
  event.preventDefault();
  const title = $("#journalTitle").value.trim();
  const content = $("#journalContent").value.trim();
  if (!title || !content) return toast("Günlük başlığı ve içeriği boş olamaz.");
  const localEntry = { id: `local-${Date.now()}`, title, content, createdAt: todayIso(), updatedAt: todayIso(), syncStatus: "PENDING" };
  state.journals = mergeById(state.journals, [localEntry]);
  saveJournals();
  $("#journalForm").reset();
  renderAdvancedPanel();
  const result = await callBridgeAsync("saveJournalEntry", title, content);
  if (result.ok && Array.isArray(result.data)) {
    state.journals = mergeById(state.journals, result.data);
    saveJournals();
    renderAdvancedPanel();
    toast("Günlük Supabase ile eşitlendi.");
  } else {
    toast(result.message || "Günlük cihazda tutuldu; bağlantı düzelince eşitlenecek.");
  }
});
$("#journalList")?.addEventListener("click", async (event) => {
  const id = event.target.closest("[data-delete-journal]")?.dataset.deleteJournal;
  if (!id) return;
  state.journals = state.journals.filter((item) => item.id !== id);
  saveJournals();
  renderAdvancedPanel();
  await callBridgeAsync("deleteJournalEntry", String(id));
  toast("Günlük silindi.");
});
$("#goalForm")?.addEventListener("submit", (event) => {
  event.preventDefault();
  const title = $("#goalTitle").value.trim();
  const targetValue = Number($("#goalTarget").value) || 1;
  if (!title) return toast("Hedef başlığı boş olamaz.");
  state.goals.push({ id: `goal-${Date.now()}`, title, goalType: $("#goalType").value, targetValue, startDate: todayIso(), isCompleted: false, syncStatus: "PENDING" });
  saveGoals();
  $("#goalForm").reset();
  renderAdvancedPanel();
  toast("Hedef kaydedildi.");
});
$("#goalList")?.addEventListener("click", (event) => {
  const id = event.target.closest("[data-delete-goal]")?.dataset.deleteGoal;
  if (!id) return;
  state.goals = state.goals.filter((item) => item.id !== id);
  saveGoals();
  renderAdvancedPanel();
  toast("Hedef silindi.");
});
$("#exportMoodCsvBtn")?.addEventListener("click", () => {
  downloadTextFile(`sooul-mood-${todayIso()}.csv`, toCsv(state.moodEntries.map((item) => ({ id: item.id, moodScore: item.score, note: item.note || "", createdAt: item.date })), ["id", "moodScore", "note", "createdAt"]), "text/csv;charset=utf-8");
});
$("#exportJournalCsvBtn")?.addEventListener("click", () => {
  downloadTextFile(`sooul-journal-${todayIso()}.csv`, toCsv(state.journals, ["id", "title", "content", "createdAt"]), "text/csv;charset=utf-8");
});
$("#exportAppointmentsCsvBtn")?.addEventListener("click", () => {
  downloadTextFile(`sooul-appointments-${todayIso()}.csv`, toCsv(state.appointments.map((item) => ({ id: item.localId, therapistId: item.therapistId, appointmentDate: item.date, status: item.isSynced ? "SYNCED" : "PENDING", note: item.format })), ["id", "therapistId", "appointmentDate", "status", "note"]), "text/csv;charset=utf-8");
});
$("#exportMonthlyReportBtn")?.addEventListener("click", exportMonthlyReport);
window.addEventListener("resize", tuneResponsiveUI);
window.addEventListener("orientationchange", () => window.setTimeout(tuneResponsiveUI, 180));
bootApp();

function setupSupportTabs() {
  const tabs = Array.from(document.querySelectorAll("[data-support-tab]"));
  if (!tabs.length || setupSupportTabs.ready) return;
  setupSupportTabs.ready = true;

  const heads = Array.from(document.querySelectorAll("#supportView .section-head"));
  const resourceHead = heads.find((head) => head.textContent.includes("Kitaplığı"));
  const analysisHead = heads.find((head) => head.textContent.includes("Analiz"));
  const supportToolbars = Array.from(document.querySelectorAll("#supportView .toolbar"));

  const groups = {
    resources: [
      document.querySelector("#supportView .image-widget-placeholder"),
      document.querySelector("#supportView .decor-grid"),
      resourceHead,
      supportToolbars[0],
      document.querySelector("#supportList")
    ],
    analysis: [
      analysisHead,
      document.querySelector(".analytics-toolbar"),
      document.querySelector(".analytics-metrics"),
      document.querySelector(".insight-panel"),
      document.querySelector(".charts-grid")
    ],
    journal: [document.querySelector("#journalForm"), document.querySelector("#journalList")],
    goals: [document.querySelector("#goalForm"), document.querySelector("#goalList"), document.querySelector("#achievementList")],
    reports: [document.querySelector(".export-actions")]
  };
  const allNodes = Object.values(groups).flat().filter(Boolean);
  function show(tabName) {
    allNodes.forEach((node) => node.classList.add("support-section-hidden"));
    (groups[tabName] || groups.resources).filter(Boolean).forEach((node) => node.classList.remove("support-section-hidden"));
    tabs.forEach((tab) => tab.classList.toggle("active", tab.dataset.supportTab === tabName));
    localStorage.setItem("soul_support_tab", tabName);
    window.requestAnimationFrame(tuneResponsiveUI);
  }
  tabs.forEach((tab) => tab.addEventListener("click", () => show(tab.dataset.supportTab)));
  show(localStorage.getItem("soul_support_tab") || "resources");
}

window.addEventListener("DOMContentLoaded", setupSupportTabs);
setTimeout(setupSupportTabs, 500);
