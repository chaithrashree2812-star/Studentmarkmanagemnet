"use strict";

const API = "/api/v1/marks";
const PASS_MARK = 40;
const DISTINCTION_MARK = 75;

// Suggested subjects; subjects already saved in the database are added automatically.
const DEFAULT_SUBJECTS = [
  "Computer Networks", "Data Structures", "Database Management", "Operating Systems",
  "Java Programming", "Software Engineering", "Mathematics", "Physics", "Chemistry", "English"
];

const $ = (id) => document.getElementById(id);

const els = {
  rows: $("markRows"),
  viewTitle: $("viewTitle"),
  viewCount: $("viewCount"),
  alertArea: $("alertArea"),
  form: $("markForm"),
  formError: $("formError"),
  modalTitle: $("markModalTitle"),
  studentId: $("studentId"),
  studentName: $("studentName"),
  subject: $("subject"),
  subjectOther: $("subjectOther"),
  subjectOtherWrap: $("subjectOtherWrap"),
  marks: $("marks"),
  examDate: $("examDate"),
  minMarks: $("minMarks"),
  subjectFilter: $("subjectFilter"),
  topLimit: $("topLimit"),
  searchBox: $("searchBox"),
  deleteMessage: $("deleteMessage"),
  subjectChart: $("subjectChart")
};

const markModal = new bootstrap.Modal($("markModal"));
const deleteModal = new bootstrap.Modal($("deleteModal"));

let currentView = { title: "All records", loader: () => request(API) };
let viewRows = [];                              // rows returned by the current view
let sortState = { key: null, dir: "asc" };
let pendingDeleteId = null;

/* ---------- HTTP helper ---------- */
async function request(url, options = {}) {
  const res = await fetch(url, {
    headers: { "Content-Type": "application/json" },
    ...options
  });

  if (!res.ok) {
    let message = `Request failed (HTTP ${res.status})`;
    try {
      const body = await res.json();
      if (body.errors) message = Object.values(body.errors).join(" ");
      else if (body.message) message = body.message;
    } catch (_) { /* body was empty or not JSON */ }
    throw new Error(message);
  }
  if (res.status === 204) return null;   // DELETE returns no body
  return res.json();
}

/* ---------- UI helpers ---------- */
function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, c => (
    { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]
  ));
}

function showAlert(message, type = "success") {
  els.alertArea.innerHTML =
    `<div class="alert alert-${type} alert-dismissible fade show" role="alert">
       ${escapeHtml(message)}
       <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
     </div>`;
  if (type === "success") {
    setTimeout(() => {
      const a = els.alertArea.querySelector(".alert");
      if (a) bootstrap.Alert.getOrCreateInstance(a).close();
    }, 4000);
  }
}

function resultBadge(marks) {
  if (marks >= DISTINCTION_MARK) return '<span class="badge badge-result badge-distinction">Distinction</span>';
  if (marks >= PASS_MARK) return '<span class="badge badge-result badge-pass">Pass</span>';
  return '<span class="badge badge-result badge-fail">Fail</span>';
}

/* ---------- Table: search + sort + render ---------- */
function visibleRows() {
  const q = els.searchBox.value.trim().toLowerCase();
  let list = viewRows.filter(m =>
    !q || m.studentName.toLowerCase().includes(q) || m.subject.toLowerCase().includes(q));

  if (sortState.key) {
    const k = sortState.key;
    const dir = sortState.dir === "asc" ? 1 : -1;
    list = [...list].sort((a, b) => {
      const x = a[k], y = b[k];
      if (typeof x === "number" && typeof y === "number") return (x - y) * dir;
      return String(x).localeCompare(String(y), undefined, { sensitivity: "base" }) * dir;
    });
  }
  return list;
}

function renderTable() {
  const list = visibleRows();
  const searching = els.searchBox.value.trim() !== "";

  els.viewTitle.textContent = currentView.title;
  els.viewCount.textContent = searching
    ? `${list.length} of ${viewRows.length} records`
    : `${viewRows.length} record${viewRows.length === 1 ? "" : "s"}`;

  document.querySelectorAll("th.sortable").forEach(th => {
    th.setAttribute("aria-sort",
      th.dataset.sort === sortState.key
        ? (sortState.dir === "asc" ? "ascending" : "descending")
        : "none");
  });

  if (list.length === 0) {
    els.rows.innerHTML =
      `<tr><td colspan="7" class="text-center empty-state">
         ${searching ? "No records match your search." : "No records here yet. Use “Add marks” to create the first one."}
       </td></tr>`;
    return;
  }

  els.rows.innerHTML = list.map(m => `
    <tr>
      <td>${m.studentId}</td>
      <td>${escapeHtml(m.studentName)}</td>
      <td>${escapeHtml(m.subject)}</td>
      <td class="text-end marks">${m.marks}</td>
      <td>${resultBadge(m.marks)}</td>
      <td>${escapeHtml(m.examDate)}</td>
      <td class="text-end text-nowrap">
        <button class="btn btn-sm btn-outline-dark" data-action="edit" data-id="${m.studentId}"
                aria-label="Edit ${escapeHtml(m.studentName)}"><i class="bi bi-pencil"></i></button>
        <button class="btn btn-sm btn-outline-danger" data-action="delete" data-id="${m.studentId}"
                data-name="${escapeHtml(m.studentName)}" data-subject="${escapeHtml(m.subject)}"
                aria-label="Delete ${escapeHtml(m.studentName)}"><i class="bi bi-trash"></i></button>
      </td>
    </tr>`).join("");
}

els.searchBox.addEventListener("input", renderTable);

function toggleSort(th) {
  const key = th.dataset.sort;
  if (sortState.key === key) {
    sortState.dir = sortState.dir === "asc" ? "desc" : "asc";
  } else {
    sortState = { key, dir: "asc" };
  }
  renderTable();
}
document.querySelectorAll("th.sortable").forEach(th => {
  th.addEventListener("click", () => toggleSort(th));
  th.addEventListener("keydown", (e) => {
    if (e.key === "Enter" || e.key === " ") { e.preventDefault(); toggleSort(th); }
  });
});

/* ---------- Subject suggestions (dropdown list) ---------- */
const OTHER = "__other__";

function updateSubjectList(existing = []) {
  const seen = new Set();
  const all = [...existing, ...DEFAULT_SUBJECTS].filter(s => {
    const key = s.trim().toLowerCase();
    if (!key || seen.has(key)) return false;
    seen.add(key);
    return true;
  }).sort((a, b) => a.localeCompare(b));

  // suggestions for the report filter box
  $("subjectList").innerHTML = all.map(s => `<option value="${escapeHtml(s)}"></option>`).join("");

  // dropdown in the add/edit form, always ending with "Others"
  const previous = els.subject.value;
  els.subject.innerHTML =
    '<option value="" disabled>Select a subject</option>' +
    all.map(s => `<option value="${escapeHtml(s)}">${escapeHtml(s)}</option>`).join("") +
    `<option value="${OTHER}">Others</option>`;
  els.subject.value = [...els.subject.options].some(o => o.value === previous) ? previous : "";
}

/* Show the text box only when "Others" is chosen */
function syncOtherField() {
  const other = els.subject.value === OTHER;
  els.subjectOtherWrap.classList.toggle("d-none", !other);
  els.subjectOther.required = other;
  els.subjectOther.setCustomValidity("");
  if (!other) els.subjectOther.value = "";
}
els.subject.addEventListener("change", () => {
  syncOtherField();
  if (els.subject.value === OTHER) els.subjectOther.focus();
});

/* Used when editing: pick the saved subject, or fall back to Others */
function setSubjectField(value) {
  const match = [...els.subject.options].find(o => o.value.toLowerCase() === value.toLowerCase());
  els.subject.value = match ? match.value : OTHER;
  syncOtherField();
  if (!match) els.subjectOther.value = value;
}
els.subjectOther.addEventListener("input", () => els.subjectOther.setCustomValidity(""));

/* ---------- Summary cards + subject chart ---------- */
async function refreshInsights() {
  try {
    const [s, avg] = await Promise.all([
      request(`${API}/reports/summary`),
      request(`${API}/reports/average`)
    ]);

    $("statTotal").textContent = s.totalStudents;
    $("statAvg").textContent = s.totalStudents ? s.averageMarks.toFixed(1) : "–";
    $("statHigh").textContent = s.highestMarks ?? "–";
    $("statLow").textContent = s.lowestMarks ?? "–";
    $("statPass").textContent = s.totalStudents ? `${s.passPercentage.toFixed(1)}%` : "–";

    updateSubjectList(avg.map(a => a.subject));

    if (avg.length === 0) {
      els.subjectChart.innerHTML = '<p class="text-muted mb-0">No data yet.</p>';
      return;
    }
    els.subjectChart.innerHTML = avg.map(a => {
      const cls = a.averageMarks >= DISTINCTION_MARK ? "high" : a.averageMarks < PASS_MARK ? "low" : "";
      return `<div class="bar-row">
          <span class="bar-label" title="${escapeHtml(a.subject)}">${escapeHtml(a.subject)}</span>
          <div class="bar-track" role="img" aria-label="${escapeHtml(a.subject)} average ${a.averageMarks}">
            <div class="bar-fill ${cls}" style="width:${Math.min(100, a.averageMarks)}%"></div>
          </div>
          <span class="bar-value">${a.averageMarks.toFixed(1)} <small class="text-muted">(${a.studentCount})</small></span>
        </div>`;
    }).join("");
  } catch (err) {
    showAlert(err.message, "danger");
  }
}

/* ---------- Loading views ---------- */
async function loadCurrentView() {
  try {
    viewRows = await currentView.loader();
    renderTable();
    refreshInsights();
  } catch (err) {
    showAlert(err.message, "danger");
  }
}

function setView(title, loader) {
  currentView = { title, loader };
  return loadCurrentView();
}

/* ---------- Reports ---------- */
$("btnAll").addEventListener("click", () => {
  els.minMarks.value = els.subjectFilter.value = els.topLimit.value = els.searchBox.value = "";
  setView("All records", () => request(API));
});

$("btnThreshold").addEventListener("click", () => {
  const v = els.minMarks.value.trim();
  const n = Number(v);
  if (v === "" || !Number.isInteger(n) || n < 0 || n > 100) {
    return showAlert("Enter minimum marks as a whole number from 0 to 100.", "warning");
  }
  const qs = new URLSearchParams({ minMarks: n });
  setView(`Marks of ${n} and above`, () => request(`${API}/reports/threshold?${qs}`));
});

$("btnSubject").addEventListener("click", () => {
  const s = els.subjectFilter.value.trim();
  if (!s) return showAlert("Enter a subject to filter by.", "warning");
  const qs = new URLSearchParams({ subject: s });
  setView(`Subject: ${s}`, () => request(`${API}/reports/subject?${qs}`));
});

$("btnTop").addEventListener("click", () => {
  const v = els.topLimit.value.trim();
  const n = Number(v);
  if (v === "" || !Number.isInteger(n) || n < 1 || n > 100) {
    return showAlert("Enter how many top scorers to show (1 to 100).", "warning");
  }
  const qs = new URLSearchParams({ limit: n });
  setView(`Top ${n} scorer${n === 1 ? "" : "s"}`, () => request(`${API}/reports/top?${qs}`));
});

/* ---------- Add / edit ---------- */
function resetForm() {
  els.form.reset();
  els.form.classList.remove("was-validated");
  els.formError.classList.add("d-none");
  els.studentId.value = "";
  els.subject.value = "";
  syncOtherField();
}

$("btnAdd").addEventListener("click", () => {
  resetForm();
  els.modalTitle.textContent = "Add marks";
  els.examDate.value = new Date().toISOString().slice(0, 10);
  markModal.show();
});

els.rows.addEventListener("click", async (e) => {
  const btn = e.target.closest("button[data-action]");
  if (!btn) return;
  const id = btn.dataset.id;

  if (btn.dataset.action === "edit") {
    try {
      const m = await request(`${API}/${id}`);
      resetForm();
      els.modalTitle.textContent = "Edit marks";
      els.studentId.value = m.studentId;
      els.studentName.value = m.studentName;
      setSubjectField(m.subject);
      els.marks.value = m.marks;
      els.examDate.value = m.examDate;
      markModal.show();
    } catch (err) {
      showAlert(err.message, "danger");
    }
  } else if (btn.dataset.action === "delete") {
    pendingDeleteId = id;
    els.deleteMessage.textContent =
      `Delete ${btn.dataset.name}'s ${btn.dataset.subject} record? This cannot be undone.`;
    deleteModal.show();
  }
});

els.form.addEventListener("submit", async (e) => {
  e.preventDefault();
  els.formError.classList.add("d-none");

  const marksValue = els.marks.value.trim();
  const marksNum = Number(marksValue);
  const marksOk = marksValue !== "" && Number.isInteger(marksNum) && marksNum >= 0 && marksNum <= 100;
  els.marks.setCustomValidity(marksOk ? "" : "invalid");

  const chosenSubject = els.subject.value === OTHER ? els.subjectOther.value.trim() : els.subject.value.trim();
  if (els.subject.value === OTHER) els.subjectOther.setCustomValidity(chosenSubject ? "" : "invalid");

  if (!els.form.checkValidity() || !els.studentName.value.trim() || !chosenSubject) {
    els.form.classList.add("was-validated");
    return;
  }

  const payload = {
    studentName: els.studentName.value.trim(),
    subject: chosenSubject,
    marks: marksNum,
    examDate: els.examDate.value
  };
  const id = els.studentId.value;

  try {
    await request(id ? `${API}/${id}` : API, {
      method: id ? "PUT" : "POST",
      body: JSON.stringify(payload)
    });
    markModal.hide();
    showAlert(id ? "Marks updated." : "Marks saved.");
    await loadCurrentView();
  } catch (err) {
    els.formError.textContent = err.message;
    els.formError.classList.remove("d-none");
  }
});

/* ---------- Delete ---------- */
$("btnConfirmDelete").addEventListener("click", async () => {
  if (pendingDeleteId === null) return;
  try {
    await request(`${API}/${pendingDeleteId}`, { method: "DELETE" });
    deleteModal.hide();
    showAlert("Record deleted.");
    await loadCurrentView();
  } catch (err) {
    deleteModal.hide();
    showAlert(err.message, "danger");
  } finally {
    pendingDeleteId = null;
  }
});

/* ---------- Start ---------- */
loadCurrentView();
