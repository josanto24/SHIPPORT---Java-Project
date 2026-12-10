"use strict";

/** SHIPPORT frontend controller. Operational records are loaded from the Java API. */
const state = { user: null, ships: [], ports: [], berths: [], schedules: [], searchTimer: null };
const byId = id => document.getElementById(id);
const isAdmin = () => state.user && state.user.role === "ADMIN";
const esc = value => String(value == null ? "" : value).replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
const cleanBerthText = value => String(value == null ? "" : value).replace(/\?/g, "").replace(/\s{2,}/g, " ").trim();
const berthText = value => esc(cleanBerthText(value));
const berthDisplay = (number, name) => {
    const first = cleanBerthText(number);
    const second = cleanBerthText(name);
    const isBerthLabel = value => /^berth(?:\s*[-:#]?\s*)?[\w-]+$/i.test(value);
    const isCode = value => !/\s/.test(value) && /[a-z]/i.test(value) && /\d/.test(value);
    if (!first) return esc(second);
    if (!second) return esc(first);
    if (first.toLowerCase() === second.toLowerCase()) return esc(first);

    // Some legacy ports stored the numeric berth position in berthNo and its code in berthName.
    if (/^\d+$/.test(first) && isCode(second) && !isBerthLabel(second)) {
        return `${esc(second)} - Berth ${esc(first)}`;
    }
    if (isBerthLabel(second)) return `${esc(first)} - ${esc(second)}`;
    if (isBerthLabel(first)) return `${esc(second)} - ${esc(first)}`;
    if (/^\d+$/.test(second) && isCode(first)) return `${esc(first)} - Berth ${esc(second)}`;
    return `${esc(first)} - ${esc(second)}`;
};
const numericId = value => /^\d+$/.test(String(value));
const apiRoot = new URL("api/", document.baseURI);

class ApiError extends Error { constructor(message, status, details) { super(message); this.status = status; this.details = details; } }

/** Context-relative same-origin requests retain the HttpSession cookie. */
async function api(path, options = {}) {
    const url = new URL(String(path).replace(/^\/+/, ""), apiRoot);
    const headers = new Headers(options.headers || {});
    const request = { ...options, headers, credentials: "same-origin" };
    if (request.body && typeof request.body !== "string") {
        headers.set("Content-Type", "application/json");
        request.body = JSON.stringify(request.body);
    }
    const response = await fetch(url, request);
    const text = await response.text();
    let payload = null;
    if (text) { try { payload = JSON.parse(text); } catch (_) { payload = { message: text }; } }
    if (!response.ok) {
        if (response.status === 401 && options.redirectOn401 !== false && !document.body.classList.contains("auth-page")) {
            window.location.assign(new URL("login.html", document.baseURI));
        }
        const error = new ApiError(payload && (payload.message || payload.error) || `Request failed (${response.status}).`, response.status, payload);
        throw error;
    }
    return payload;
}

function feedback(message, kind = "info", container) {
    let element = container || byId("pageFeedback");
    if (!element) {
        element = document.createElement("p");
        element.id = "pageFeedback";
        element.className = "muted";
        const main = document.querySelector("main");
        if (main) main.insertBefore(element, main.children[1] || null);
    }
    element.textContent = message || "";
    element.className = `form-message ${kind}`;
    element.hidden = !message;
}

function showError(error, container) { feedback(error && error.message || "The request could not be completed.", "error", container); }
function badge(value) { return `<span class="badge badge-${esc(value || "unknown").toLowerCase().replace(/\s+/g, "-")}">${esc(value || "Unknown")}</span>`; }
function formatDate(value) {
    if (!value) return "—";
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? value : date.toLocaleString();
}
function input(label, id, value = "", type = "text", required = true, attrs = "") {
    return `<label for="${id}">${label}</label><input id="${id}" type="${type}" value="${esc(value)}" ${required ? "required" : ""} ${attrs}>`;
}
function select(label, id, options, value = "", required = true) {
    return `<label for="${id}">${label}</label><select id="${id}" ${required ? "required" : ""}>${options.map(item => `<option value="${esc(item.value)}" ${String(item.value) === String(value) ? "selected" : ""}>${esc(item.label)}</option>`).join("")}</select>`;
}
function footer(label) {
    return `<p class="form-message" id="modalError" role="alert" hidden></p><div class="modal-footer"><button type="button" class="button button-outline" onclick="closeModal()">Cancel</button><button type="submit" class="button button-primary">${esc(label)}</button></div>`;
}
function modalError(error) { showError(error, byId("modalError")); }
function showModal(title, content) {
    let backdrop = byId("appModalBackdrop");
    if (!backdrop) { backdrop = document.createElement("div"); backdrop.id = "appModalBackdrop"; backdrop.className = "modal-backdrop"; document.body.appendChild(backdrop); }
    backdrop.innerHTML = `<div class="modal-card"><div class="modal-header"><h2>${esc(title)}</h2><button class="modal-close-btn" onclick="closeModal()" aria-label="Close">&times;</button></div><div class="modal-body">${content}</div></div>`;
    backdrop.classList.add("open");
}
window.closeModal = () => { const backdrop = byId("appModalBackdrop"); if (backdrop) backdrop.classList.remove("open"); };

function buildSidebar(page, role) {
    const target = byId("sidebar"); if (!target) return;
    const admin = role === "ADMIN";
    const item = (name, href, key, sub = false) => `<a class="nav-link ${sub ? "nav-sub-link " : ""}${page === key ? "active" : ""}" href="${href}">${name}</a>`;
    target.innerHTML = `<a class="brand brand-light" href="dashboard.html"><span class="brand-mark">⚓</span><span>SHIP<span>PORT</span><small>${admin ? "Operations Command" : "Maritime Portal"}</small></span></a>
      <p class="nav-label">${admin ? "MAIN MENU" : "MY WORKSPACE"}</p>${item(admin ? "Dashboard" : "My Dashboard", "dashboard.html", "dashboard")}
      <p class="nav-label">OPERATIONS</p>${item("Ships", "ships.html", "ships", true)}${item("Ports", "ports.html", "ports", true)}
      <p class="nav-label">${admin ? "MANAGEMENT" : "SCHEDULES"}</p>${item(admin ? "Schedules" : "My Schedule", "schedules.html", "schedules")}
      ${admin ? item("Reports", "reports.html", "reports") : ""}${item("Settings", "settings.html", "settings")}
      <a class="nav-link logout-link" href="servlet/auth/logout" id="logoutLink">Logout</a>`;
}

async function loadShips(q = "") { if (byId("shipsTable")) byId("shipsTable").innerHTML = `<tr><td colspan="7" style="text-align:center;padding:24px">Loading shipsâ€¦</td></tr>`; state.ships = await api(`ships${q ? `?q=${encodeURIComponent(q)}` : ""}`) || []; renderShips(); }
async function loadPorts(q = "") { if (byId("portsGrid")) byId("portsGrid").innerHTML = `<p class="muted">Loading portsâ€¦</p>`; state.ports = await api(`ports${q ? `?q=${encodeURIComponent(q)}` : ""}`) || []; renderPorts(); }
async function loadSchedules() { if (byId("schedulesTable")) byId("schedulesTable").innerHTML = `<tr><td colspan="8" style="text-align:center;padding:24px">Loading schedulesâ€¦</td></tr>`; state.schedules = await api("schedules") || []; renderSchedules(); }

function actionButtons(id, viewName, editName, deleteName) {
    return `<div class="btn-action-group"><button class="btn-sm btn-view" onclick="${viewName}(${id})">View</button>${isAdmin() ? `<button class="btn-sm btn-edit" onclick="${editName}(${id})">Edit</button><button class="btn-sm btn-delete" onclick="${deleteName}(${id})">Delete</button>` : ""}</div>`;
}

function renderShips() {
    const table = byId("shipsTable"); if (!table) return;
    byId("addShipBtnContainer").innerHTML = isAdmin() ? `<button class="button button-primary" onclick="openAddShipModal()">+ Add New Ship</button>` : `<span class="badge badge-scheduled">Operational View Only</span>`;
    const rows = state.ships.map(ship => `<tr><td><span class="ship-cell"><span class="ship-symbol">⚓</span><strong>${esc(ship.shipName)}</strong></span></td><td><code>${esc(ship.shipId)}</code></td><td>${esc(ship.shipType)}</td><td>${esc(ship.country)}</td><td>${Number(ship.capacity || 0).toLocaleString()} DWT</td><td>${badge(ship.status)}</td><td>${actionButtons(ship.id, "viewShipDetails", "openEditShipModal", "deleteShip")}</td></tr>`);
    table.innerHTML = rows.join("") || `<tr><td colspan="7" style="text-align:center;padding:24px">${state.ships.length === 0 ? "No ships are registered yet." : "No matching ships found."}</td></tr>`;
}

function shipForm(ship) {
    return `<form onsubmit="saveShip(event,${ship ? ship.id : "null"})">${input("Ship ID", "shipBusinessId", ship?.shipId || "", "text", true, "placeholder=\"e.g. SHP-6010\"")}${input("Ship Name", "shipName", ship?.shipName || "")}
      <div class="form-grid-2"><div>${input("Ship Type", "shipType", ship?.shipType || "")}</div><div>${input("Country / Flag", "shipCountry", ship?.country || "")}</div></div>
      <div class="form-grid-2"><div>${input("Capacity (DWT)", "shipCapacity", ship?.capacity ?? 0, "number", true, "min=\"0\"")}</div><div>${input("Status", "shipStatus", ship?.status || "Scheduled")}</div></div>
      ${ship ? "" : `<hr><p class="eyebrow">SHIP USER LOGIN</p>${input("Username", "shipUsername")}${input("Initial password (8+ characters)", "shipPassword", "", "password")}`}${footer(ship ? "Update Ship" : "Create Ship & Account")}</form>`;
}
window.openAddShipModal = () => showModal("Add New Ship", shipForm(null));
window.openEditShipModal = id => { const ship = state.ships.find(row => row.id === id); if (ship) showModal(`Edit Ship: ${ship.shipName}`, shipForm(ship)); };
window.saveShip = async (event, id) => {
    event.preventDefault(); const body = { shipId: byId("shipBusinessId").value.trim(), shipName: byId("shipName").value.trim(), shipType: byId("shipType").value.trim(), country: byId("shipCountry").value.trim(), capacity: Number(byId("shipCapacity").value), status: byId("shipStatus").value.trim() };
    if (!id) { body.username = byId("shipUsername").value.trim(); body.password = byId("shipPassword").value; }
    try { await api(id ? `ships/${id}` : "ships", { method: id ? "PUT" : "POST", body }); closeModal(); await loadShips(byId("shipSearch")?.value.trim() || ""); feedback(id ? "Ship updated." : "Ship created.", "success"); } catch (error) { modalError(error); }
};
window.deleteShip = async id => { const item = state.ships.find(ship => ship.id === id); if (!confirm(`Delete ship ${item?.shipId || id}?`)) return; try { await api(`ships/${id}`, { method: "DELETE" }); await loadShips(byId("shipSearch")?.value.trim() || ""); feedback("Ship deleted.", "success"); } catch (error) { showError(error); } };
window.viewShipDetails = id => { const ship = state.ships.find(row => row.id === id); if (!ship) return; showModal(`Ship Details: ${ship.shipName}`, `<p><strong>Ship:</strong> ${esc(ship.shipName)}</p><p><strong>Business ID:</strong> <code>${esc(ship.shipId)}</code></p><p><strong>Registration:</strong> ${esc(ship.registrationNumber || "—")}</p><p><strong>Type:</strong> ${esc(ship.shipType || "—")}</p><p><strong>Country:</strong> ${esc(ship.country || "—")}</p><p><strong>Capacity:</strong> ${Number(ship.capacity || 0).toLocaleString()} DWT</p><p><strong>Status:</strong> ${badge(ship.status)}</p>`); };

function renderPorts() {
    const grid = byId("portsGrid"); if (!grid) return;
    byId("addPortBtnContainer").innerHTML = isAdmin() ? `<button class="button button-primary" onclick="openAddPortModal()">+ Add Port Terminal</button>` : `<span class="badge badge-scheduled">Operational View Only</span>`;
    grid.innerHTML = state.ports.map(port => `<article class="port-card" onclick="location.href='port.html?id=${port.id}'" role="link" tabindex="0"><span class="badge badge-scheduled">Port terminal</span><h2>${esc(port.portName)}</h2><p>⌖ ${esc(port.location || "Location not provided")}</p><div class="port-meta"><span>Port ID<br><strong>${esc(port.portId)}</strong></span><span>Berth capacity<br><strong>${Number(port.numberOfBerths || 0)}</strong></span></div><p class="muted" id="portBerthSummary${port.id}">Loading berth availability…</p><div class="card-actions" onclick="event.stopPropagation()">${actionButtons(port.id, "viewPortDetails", "openEditPortModal", "deletePort")}</div></article>`).join("") || `<p class="muted">No ports are registered yet.</p>`;
    state.ports.forEach(port => { const label = byId(`portBerthSummary${port.id}`); if (label) label.textContent = `${Number(port.availableBerthsNextHour || 0)} of ${Number(port.numberOfBerths || 0)} berths available over the next hour`; });
}
async function renderPortDetail() {
    const id = Number(new URLSearchParams(location.search).get("id"));
    if (!id) throw new Error("Select a valid port from the port directory.");
    const [port, berths, schedules] = await Promise.all([api(`ports/${id}`), api(`berths?portId=${id}`), api(`schedules?portId=${id}`)]);
    state.berths = berths;
    byId("portDetailTitle").textContent = port.portName;
    const now = new Date(); const later = new Date(now.getTime() + 60 * 60 * 1000);
    const localInput = date => new Date(date.getTime() - date.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
    byId("portDetailContent").innerHTML = `<section class="panel"><p class="eyebrow">${esc(port.portId)}</p><h2>${esc(port.location || "Location not provided")}</h2><p>${esc(port.description || "")}</p><p>${berths.length} registered berths</p></section><section class="panel"><div class="panel-heading"><div><p class="eyebrow">MOORING</p><h2>Berths</h2><p class="muted">Availability is checked against confirmed bookings for the selected time window.</p></div>${isAdmin() ? `<button class="button button-primary" onclick="openAddBerthModal(${id})">+ Add Berth</button>` : ""}</div><form id="portAvailabilityForm" class="form-grid-2"><div>${input("Arrival", "portAvailabilityArrival", localInput(now), "datetime-local")}</div><div>${input("Departure", "portAvailabilityDeparture", localInput(later), "datetime-local")}</div><div><button class="button button-outline" type="submit">Check availability</button></div></form><p id="portAvailabilityMessage" class="muted" role="status"></p><div id="portBerthCards" class="berth-grid"></div></section>`;
    const form = byId("portAvailabilityForm");
    const refresh = async event => {
        event?.preventDefault();
        const arrival = byId("portAvailabilityArrival").value, departure = byId("portAvailabilityDeparture").value;
        if (!(new Date(arrival) < new Date(departure))) { feedback("Arrival must be before departure.", "error", byId("portAvailabilityMessage")); return; }
        const message = byId("portAvailabilityMessage"), grid = byId("portBerthCards");
        message.textContent = "Checking berth availability?";
        try {
            const params = new URLSearchParams({ portId: String(id), arrival, departure });
            const availability = await api(`berths/availability?${params}`);
            const activeStatuses = new Set(["CONFIRMED", "SCHEDULED", "ARRIVED", "DELAYED"]);
            grid.innerHTML = availability.berths.map(slot => {
                const conflicts = slot.conflicts || [];
                const own = schedules.filter(item => item.berthId === slot.berthId && activeStatuses.has(String(item.status || "").toUpperCase()) && new Date(item.arrivalTime) < new Date(departure) && new Date(item.departureTime) > new Date(arrival));
                const detail = conflicts.length ? conflicts.map(item => `<p><strong>${esc(item.shipName || item.shipBusinessId)}</strong><br>${formatDate(item.arrivalTime)} to ${formatDate(item.departureTime)}</p>`).join("") : own.length ? own.map(item => `<p><strong>Your booking</strong><br>${formatDate(item.arrivalTime)} to ${formatDate(item.departureTime)}</p>`).join("") : slot.available ? "No confirmed allocation overlaps this time." : "Unavailable during this time window.";
                const actions = isAdmin() ? `<div class="card-actions"><button class="btn-sm btn-edit" onclick="openEditBerthModal(${slot.berthId},${id})">Edit</button><button class="btn-sm btn-delete" onclick="deleteBerth(${slot.berthId},${id})">Delete</button></div>` : "";
                return `<article class="berth-card"><h3>${berthDisplay(slot.berthNo, slot.berthName)}</h3><p>${badge(slot.available ? "Available" : "Booked")}</p><p>${slot.available ? "Available for selected window" : "Booked for selected window"}</p><p>${detail}</p>${actions}</article>`;
            }).join("") || `<p class="muted">No berths are registered at this port.</p>`;
            message.textContent = `${availability.berths.filter(item => item.available).length} of ${availability.berths.length} berths available for the selected window.`;
        } catch (error) { showError(error, message); }
    };
    form.addEventListener("submit", refresh);
    await refresh();
}

function portForm(port) { return `<form onsubmit="savePort(event,${port ? port.id : "null"})">${input("Port ID", "portBusinessId", port?.portId || "")}${input("Port Name", "portName", port?.portName || "")}${input("Location", "portLocation", port?.location || "", "text", false)}<div class="form-grid-2"><div>${input("Port Code", "portCode", port?.portCode || "", "text", false)}</div><div>${input(port ? "Number of Berths (managed as berth records)" : "Number of Berths to create", "portBerths", port?.numberOfBerths ?? 0, "number", false, `min="0" ${port ? "disabled" : ""}`)}</div></div>${input("Description", "portDescription", port?.description || "", "text", false)}${footer(port ? "Update Port" : "Create Port & Berths")}</form>`; }
window.openAddPortModal = () => showModal("Add Port Terminal", portForm(null));
window.openEditPortModal = id => { const port = state.ports.find(row => row.id === id); if (port) showModal(`Edit Port: ${port.portName}`, portForm(port)); };
window.savePort = async (event, id) => { event.preventDefault(); const body = { portId: byId("portBusinessId").value.trim(), portName: byId("portName").value.trim(), location: byId("portLocation").value.trim(), portCode: byId("portCode").value.trim(), description: byId("portDescription").value.trim(), numberOfBerths: Number(byId("portBerths").value || 0) }; try { await api(id ? `ports/${id}` : "ports", { method: id ? "PUT" : "POST", body }); closeModal(); await loadPorts(byId("portSearch")?.value.trim() || ""); feedback(id ? "Port updated." : "Port created.", "success"); } catch (error) { modalError(error); } };
window.deletePort = async id => { const item = state.ports.find(port => port.id === id); if (!confirm(`Delete port ${item?.portId || id}?`)) return; try { await api(`ports/${id}`, { method: "DELETE" }); await loadPorts(byId("portSearch")?.value.trim() || ""); feedback("Port deleted.", "success"); } catch (error) { showError(error); } };
window.viewPortDetails = id => { const port = state.ports.find(row => row.id === id); if (!port) return; showModal(`Port Details: ${port.portName}`, `<p><strong>Port:</strong> ${esc(port.portName)}</p><p><strong>Port ID:</strong> <code>${esc(port.portId)}</code></p><p><strong>Code:</strong> ${esc(port.portCode || "—")}</p><p><strong>Location:</strong> ${esc(port.location || "—")}</p><p><strong>Berths:</strong> ${Number(port.numberOfBerths || 0)}</p><p><strong>Description:</strong> ${esc(port.description || "—")}</p>`); };

function portOptions(selected = "") { return state.ports.map(port => ({ value: port.id, label: `${port.portName} (${port.portId})` })); }
function berthForm(berth, fixedPortId = null) {
    const id = berth ? berth.id : "null";
    if (!state.ports.length) return `<p class="muted">Create a port before adding a berth.</p>`;
    const portId = fixedPortId || berth?.portId || "";
    return `<form onsubmit="saveBerth(event,${id},${fixedPortId || "null"})">${input("Berth ID", "berthBusinessId", berth?.berthId || "")}${input("Berth number", "berthNo", berth?.berthNo || berth?.berthId || "")}${input("Berth name", "berthName", berth?.berthName || "")}<label for="berthPortId">Port</label><select id="berthPortId" required ${fixedPortId ? "disabled" : ""}>${portOptions().map(port => `<option value="${port.value}" ${String(port.value) === String(portId) ? "selected" : ""}>${esc(port.label)}</option>`).join("")}</select>${fixedPortId ? `<input type="hidden" id="berthPortIdFixed" value="${fixedPortId}">` : ""}${input("Capacity", "berthCapacity", berth?.capacity ?? 1, "number", false, "min=\"0\"")}<input id="berthRecordStatus" type="hidden" value="${esc(berth?.status || "")}"><p class="muted">Availability is determined by confirmed schedules and their time windows.</p>${footer(berth ? "Update Berth" : "Save Berth")}</form>`;
}
window.openAddBerthModal = async portId => { try { if (!state.ports.length) await loadPorts(); showModal("Add Berth to Port", berthForm(null, portId)); } catch (error) { showError(error); } };
window.openEditBerthModal = async (id, portId = null) => { const berth = state.berths.find(row => row.id === id); if (!berth) return; try { if (!state.ports.length) await loadPorts(); showModal(`Edit Berth: ${berthText(berth.berthName)}`, berthForm(berth, portId)); } catch (error) { showError(error); } };
window.saveBerth = async (event, id, fixedPortId = null) => { event.preventDefault(); const body = { berthId: byId("berthBusinessId").value.trim(), berthNo: byId("berthNo").value.trim(), berthName: byId("berthName").value.trim(), portId: Number(fixedPortId || byId("berthPortIdFixed")?.value || byId("berthPortId").value), capacity: Number(byId("berthCapacity").value || 1), status: byId("berthRecordStatus").value || null }; try { await api(id ? `berths/${id}` : "berths", { method: id ? "PUT" : "POST", body }); closeModal(); await renderPortDetail(); feedback(id ? "Berth updated." : "Berth created.", "success"); } catch (error) { modalError(error); } };
window.deleteBerth = async (id, portId) => { const berth = state.berths.find(row => row.id === id); if (!confirm(`Delete berth ${berthText(berth?.berthNo || id)}?`)) return; try { await api(`berths/${id}`, { method: "DELETE" }); await renderPortDetail(); feedback("Berth deleted.", "success"); } catch (error) { showError(error); } };

function renderSchedules() {
    const table = byId("schedulesTable"); if (!table) return;
    const actionHead = byId("schedulesActionHeader"); if (actionHead) actionHead.style.display = isAdmin() ? "" : "none";
    const notice = byId("scheduleRoleNotice"); if (notice && !isAdmin()) notice.textContent = "The server returns only schedules assigned to your account.";
    const rows = state.schedules.map(item => {
        const status = String(item.status || "").toUpperCase();
        const requestActions = status === "PENDING"
            ? `<button class="btn-sm btn-view" onclick="openRequestAssignment(${item.id})">Choose berth</button><button class="btn-sm btn-delete" onclick="rejectEntryRequest(${item.id})">Reject</button>`
            : ["REJECTED", "CANCELLED"].includes(status) ? ""
                : `<button class="btn-sm btn-edit" onclick="openEditScheduleModal(${item.id})">Edit</button><button class="btn-sm btn-delete" onclick="cancelSchedule(${item.id})">Cancel</button>`;
        return `<tr><td><code>${esc(item.scheduleId)}</code></td><td><strong>${esc(item.shipName || item.shipBusinessId)}</strong></td><td>${esc(item.portName || item.portBusinessId)}</td><td>${berthDisplay(item.berthNo, item.berthName)}</td><td>${formatDate(item.arrivalTime)}</td><td>${formatDate(item.departureTime)}</td><td>${badge(item.status)}</td>${isAdmin() ? `<td><div class="btn-action-group">${requestActions}</div></td>` : ""}</tr>`;
    });
    table.innerHTML = rows.join("") || `<tr><td colspan="${isAdmin() ? 8 : 7}" style="text-align:center;padding:24px">${isAdmin() ? "No schedules have been recorded." : "No schedules are assigned to your account."}</td></tr>`;
}

function scheduleForm(schedule) {
    if (!schedule) throw new Error("Only existing schedules can be edited here. Ships submit port-call requests for new schedules.");
    const initialPort = schedule?.portId || "";
    const datetime = value => value ? String(value).slice(0, 16) : "";
    const statuses = ["Scheduled", "Arrived", "Delayed"];
    if (String(schedule?.status || "").toUpperCase() === "CONFIRMED") statuses.unshift("CONFIRMED");
    return `<form id="scheduleForm" onsubmit="saveSchedule(event,${schedule ? schedule.id : "null"})"><label for="schedulePort">Port</label><select id="schedulePort" required onchange="loadAllocationOptions(this.value)"><option value="">Select a port</option>${portOptions(initialPort).map(port => `<option value="${port.value}" ${String(port.value) === String(initialPort) ? "selected" : ""}>${esc(port.label)}</option>`).join("")}</select><label for="scheduleShip">Incoming ship</label><select id="scheduleShip" required><option value="">Select a port first</option></select><div class="form-grid-2"><div>${input("Arrival", "scheduleArrival", datetime(schedule?.arrivalTime), "datetime-local")}</div><div>${input("Departure", "scheduleDeparture", datetime(schedule?.departureTime), "datetime-local")}</div></div>${input("Assign to USER username (optional)", "scheduleOwner", schedule?.ownerUsername || "", "text", false)}<button type="button" class="button button-outline" onclick="checkScheduleAvailability()">Check berth availability</button><div id="availabilityMessage" class="muted" role="status"></div><label for="scheduleBerth">Available berth</label><select id="scheduleBerth" required disabled><option value="">Check availability first</option></select>${select("Schedule status", "scheduleStatus", statuses.map(v => ({ value: v, label: v })), schedule?.status || "Scheduled")}<div id="scheduleConflicts"></div><p class="form-message" id="modalError" role="alert" hidden></p><div class="modal-footer"><button type="button" class="button button-outline" onclick="closeModal()">Cancel</button><button type="submit" class="button button-primary">${schedule ? "Update Schedule" : "Allocate Berth"}</button></div></form>`;
}

async function openSchedule(schedule) {
    try {
        window.editingSchedule = schedule || null;
        if (!state.ports.length) await loadPorts();
        showModal(schedule ? `Edit Schedule: ${schedule.scheduleId}` : "Allocate Berth & Schedule", scheduleForm(schedule));
        ["scheduleArrival", "scheduleDeparture", "scheduleShip"].forEach(id => byId(id)?.addEventListener("change", invalidateScheduleAvailability));
        const portSelect = byId("schedulePort");
        if (portSelect.value) { await window.loadAllocationOptions(portSelect.value); if (schedule) await window.checkScheduleAvailability(schedule); }
    } catch (error) { showError(error); }
}
function invalidateScheduleAvailability() {
    const berthSelect = byId("scheduleBerth");
    if (!berthSelect) return;
    berthSelect.innerHTML = `<option value="">Check availability for the updated selection</option>`;
    berthSelect.disabled = true;
    if (byId("availabilityMessage")) byId("availabilityMessage").textContent = "The port, ship, or requested period changed. Check availability again.";
    if (byId("scheduleConflicts")) byId("scheduleConflicts").innerHTML = "";
}
window.openEditScheduleModal = id => { const item = state.schedules.find(row => row.id === id); if (item) openSchedule(item); };
window.loadAllocationOptions = async portId => {
    const shipSelect = byId("scheduleShip"); const berthSelect = byId("scheduleBerth");
    if (!shipSelect || !berthSelect) return;
    invalidateScheduleAvailability();
    shipSelect.innerHTML = `<option value="">Loading ships…</option>`; berthSelect.disabled = true;
    if (!portId) { shipSelect.innerHTML = `<option value="">Select a port first</option>`; return; }
    try {
        const options = await api(`ports/${encodeURIComponent(portId)}/allocation-options`);
        shipSelect.innerHTML = `<option value="">Select an incoming ship</option>` + options.ships.map(ship => `<option value="${ship.id}">${esc(ship.shipName)} (${esc(ship.shipId)})</option>`).join("");
        berthSelect.innerHTML = `<option value="">Check availability for the requested period</option>`;
        const current = window.editingSchedule;
        if (current && current.portId === Number(portId)) { shipSelect.value = String(current.shipId); }
        byId("availabilityMessage").textContent = options.ships.length ? "Ships are provided by the allocation options API." : "No ships are registered yet.";
    } catch (error) { modalError(error); }
};
window.editingSchedule = null;
window.checkScheduleAvailability = async function(schedule = null) {
    const portId = byId("schedulePort")?.value; const shipSelect = byId("scheduleShip");
    const arrival = byId("scheduleArrival")?.value; const departure = byId("scheduleDeparture")?.value;
    const output = byId("availabilityMessage"); const berthSelect = byId("scheduleBerth"); const conflictsBox = byId("scheduleConflicts");
    if (!portId || !shipSelect?.value || !arrival || !departure) { output.textContent = "Select a port and ship and enter both date/time values first."; return; }
    if (!(new Date(arrival) < new Date(departure))) { output.textContent = "Arrival must be before departure."; return; }
    output.textContent = "Checking availability…"; berthSelect.disabled = true; conflictsBox.innerHTML = "";
    try {
    const params = new URLSearchParams({ portId, arrival, departure });
        const availability = await api(`berths/availability?${params}`);
        const slots = availability.berths || [];
        const candidates = slots.filter(berth => berth.available || (schedule && berth.conflicts?.length && berth.conflicts.every(conflict => conflict.scheduleDatabaseId === schedule.id)));
        berthSelect.innerHTML = `<option value="">${candidates.length ? "Select an available berth" : "No available berths"}</option>` + candidates.map(berth => `<option value="${berth.berthId}">${berthDisplay(berth.berthNo, berth.berthName)}</option>`).join("");
        if (schedule) berthSelect.value = String(schedule.berthId);
        berthSelect.disabled = candidates.length === 0;
        output.textContent = candidates.length ? `${candidates.length} berth(s) available for the entire requested period.` : availability.message || "No berth is available for this period.";
        const conflicts = slots.flatMap(berth => (berth.conflicts || []).map(conflict => ({ berth, conflict })));
        if (conflicts.length) conflictsBox.innerHTML = `<p><strong>Conflicting allocations</strong></p><ul>${conflicts.map(({ berth, conflict }) => `<li>${berthDisplay(berth.berthNo, berth.berthName)}: ${esc(conflict.shipName || conflict.shipBusinessId || "Ship")} (${formatDate(conflict.arrivalTime)} to ${formatDate(conflict.departureTime)})</li>`).join("")}</ul>`;
    } catch (error) { output.textContent = ""; modalError(error); }
};
window.saveSchedule = async (event, id) => {
    event.preventDefault(); const ownerUsername = byId("scheduleOwner").value.trim(); const body = { shipId: Number(byId("scheduleShip").value), portId: Number(byId("schedulePort").value), berthId: Number(byId("scheduleBerth").value), arrivalTime: byId("scheduleArrival").value, departureTime: byId("scheduleDeparture").value, ownerUsername: ownerUsername || null, status: byId("scheduleStatus").value };
    if (!body.shipId || !body.portId || !body.berthId) { modalError(new Error("Select a port, ship, check availability, and choose an available berth.")); return; }
    if (!id) { modalError(new Error("New schedules are created by confirming a ship port-call request.")); return; }
    try { await api(`schedules/${id}`, { method: "PUT", body }); closeModal(); await loadSchedules(); feedback("Schedule updated.", "success"); } catch (error) { modalError(error); if (error.details?.conflicts) { const box = byId("scheduleConflicts"); box.innerHTML = `<p><strong>Conflicting allocations</strong></p><ul>${error.details.conflicts.map(c => `<li>${esc(c.shipName || c.shipBusinessId || "Ship")}: ${formatDate(c.arrivalTime)} to ${formatDate(c.departureTime)}</li>`).join("")}</ul>`; } }
};
window.cancelSchedule = async id => { const item = state.schedules.find(row => row.id === id); if (!confirm(`Cancel schedule ${item?.scheduleId || id}?`)) return; try { await api(`schedules/${id}`, { method: "DELETE" }); await loadSchedules(); feedback("Schedule cancelled. Its berth is available for other periods.", "success"); } catch (error) { showError(error); } };

async function renderDashboard(user) {
    const isAdminUser = user.role === "ADMIN";
    const stats = byId("dashboardStats"); const table = byId("dashboardSchedule");
    if (byId("userVesselContainer")) byId("userVesselContainer").innerHTML = "";
    const departuresPanel = document.querySelector(".capacity");
    if (byId("adminControlsSection")) byId("adminControlsSection").innerHTML = "";
    try {
        const summary = await api("reports/summary");
        const cards = isAdminUser
            ? [["Ships", summary.totalShips, "Registered ships"], ["Ports", summary.totalPorts, "Registered terminals"], ["Berths", summary.totalBerths, "Registered berths"], ["Active & upcoming", summary.activeUpcomingSchedules, `${summary.cancelledSchedules} cancelled`]]
            : [["My active & upcoming", summary.activeUpcomingSchedules, `${summary.cancelledSchedules} cancelled in my scope`], ["Ships", summary.totalShips, "Operational directory"], ["Ports", summary.totalPorts, "Operational directory"], ["Berths", summary.totalBerths, "Operational directory"]];
        stats.innerHTML = cards.map(([label, value, hint]) => `<article class="stat-card"><p>${esc(label)}</p><strong>${esc(value)}</strong><small>${esc(hint)}</small></article>`).join("");
        table.innerHTML = summary.upcomingArrivals.map(item => `<tr><td><strong>${esc(item.shipName || item.shipBusinessId)}</strong></td><td>${esc(item.portName || item.portBusinessId)}</td><td>${formatDate(item.arrivalTime)}</td><td>${badge(item.status)}</td></tr>`).join("") || `<tr><td colspan="4" style="text-align:center;padding:24px">No upcoming arrivals${isAdminUser ? "." : " are assigned to your account."}</td></tr>`;
        if (departuresPanel) departuresPanel.innerHTML = summary.upcomingDepartures.map(item => `<p><strong>${esc(item.shipName || item.shipBusinessId)}</strong><br>${esc(item.portName || item.portBusinessId)} Â· ${formatDate(item.departureTime)}</p>`).join("") || `<p class="muted">No upcoming departures${isAdminUser ? "." : " are assigned to your account."}</p>`;
    } catch (error) {
        if (departuresPanel) departuresPanel.innerHTML = `<p class="muted">Unable to load upcoming departures.</p>`;
        showError(error);
    }
    try { if (isAdminUser) await renderAdminRequests(); else await renderShipRequestForm(user); }
    catch (error) { showError(error); }
}

async function renderShipRequestForm(user) {
    const [ports, requests] = await Promise.all([api("ports"), api("schedules")]);
    const vessel = byId("userVesselContainer");
    if (!vessel) return;
    vessel.innerHTML = `<section class="panel"><div class="panel-heading"><div><p class="eyebrow">PORT ENTRY</p><h2>Request a port call</h2><p class="muted">Choose a port and planned arrival and departure. The port team will confirm a berth.</p></div></div><form id="entryRequestForm"><div class="form-grid-2"><div><label for="requestPort">Port</label><select id="requestPort" required><option value="">Select a port</option>${ports.map(port => `<option value="${port.id}">${esc(port.portName)} (${esc(port.portId)})</option>`).join("")}</select></div><div>${input("Expected arrival", "requestArrival", "", "datetime-local")}</div><div>${input("Planned departure", "requestDeparture", "", "datetime-local")}</div></div><p class="form-message" id="requestFeedback" hidden></p><button class="button button-primary" type="submit">Submit entry request</button></form></section>`;
    const table = byId("dashboardSchedule");
    if (table) table.innerHTML = requests.map(item => `<tr><td><strong>${esc(item.shipName || item.shipBusinessId)}</strong></td><td>${esc(item.portName || item.portBusinessId)}</td><td>${formatDate(item.arrivalTime)}</td><td>${badge(item.status)}</td></tr>`).join("") || `<tr><td colspan="4">No port entry requests yet.</td></tr>`;
    byId("entryRequestForm").addEventListener("submit", async event => {
        event.preventDefault(); const arrivalTime = byId("requestArrival").value; const departureTime = byId("requestDeparture").value;
        if (!(new Date(arrivalTime) < new Date(departureTime))) { feedback("Arrival must be before departure.", "error", byId("requestFeedback")); return; }
        try { await api("requests", { method: "POST", body: { portId: Number(byId("requestPort").value), arrivalTime, departureTime } }); await renderShipRequestForm(user); feedback("Entry request submitted.", "success"); }
        catch (error) { feedback(error.message, "error", byId("requestFeedback")); }
    });
}

async function renderAdminRequests() {
    const host = byId("adminControlsSection"); if (!host) return;
    const requests = await api("requests");
    host.innerHTML = `<section class="panel"><div class="panel-heading"><div><p class="eyebrow">PORT OPERATIONS</p><h2>Pending entry requests</h2></div><a href="schedules.html">All schedules →</a></div><div class="table-wrap"><table><thead><tr><th>Ship</th><th>Port</th><th>Arrival</th><th>Departure</th><th>Status</th><th>Action</th></tr></thead><tbody>${requests.map(item => `<tr><td>${esc(item.shipName || item.shipBusinessId)}</td><td>${esc(item.portName || item.portBusinessId)}</td><td>${formatDate(item.arrivalTime)}</td><td>${formatDate(item.departureTime)}</td><td>${badge(item.status)}</td><td><button class="btn-sm btn-view" onclick="openRequestAssignment(${item.id})">Choose berth</button> <button class="btn-sm btn-delete" onclick="rejectEntryRequest(${item.id})">Reject</button></td></tr>`).join("") || `<tr><td colspan="6">No pending entry requests.</td></tr>`}</tbody></table></div></section>`;
}
window.openRequestAssignment = async id => {
    try {
        const request = (await api("requests")).find(item => item.id === id); if (!request) return;
        const params = new URLSearchParams({ portId: request.portId, arrival: request.arrivalTime, departure: request.departureTime });
        const availability = await api(`berths/availability?${params}`);
        const candidates = availability.berths.filter(item => item.available);
        showModal(`Assign berth · ${request.shipName || request.shipBusinessId}`, `<p>${esc(request.portName)} · ${formatDate(request.arrivalTime)} to ${formatDate(request.departureTime)}</p>${candidates.length ? candidates.map(berth => `<article class="berth-card"><h3>${berthDisplay(berth.berthNo, berth.berthName)}</h3><p>Available for this full period</p><button class="button button-primary" onclick="assignEntryRequest(${id},${berth.berthId})">Confirm assignment</button></article>`).join("") : `<p class="form-message error">${esc(availability.message || "No berths are available for this time window.")}</p>`}`);
    } catch (error) { showError(error); }
};
window.assignEntryRequest = async (requestId, berthId) => { try { await api(`requests/${requestId}/assign`, { method: "POST", body: { berthId } }); closeModal(); if (document.body.dataset.page === "dashboard") await renderDashboard(state.user); else await loadSchedules(); feedback("Berth assigned and request confirmed.", "success"); } catch (error) { modalError(error); } };
window.rejectEntryRequest = async id => { try { await api(`requests/${id}/reject`, { method: "POST" }); if (document.body.dataset.page === "dashboard") await renderDashboard(state.user); else if (document.body.dataset.page === "schedules") await loadSchedules(); else await renderAdminRequests(); feedback("Entry request rejected.", "success"); } catch (error) { showError(error); } };

function localDateTimeInput(date) {
    const part = value => String(value).padStart(2, "0");
    return `${date.getFullYear()}-${part(date.getMonth() + 1)}-${part(date.getDate())}T${part(date.getHours())}:${part(date.getMinutes())}`;
}

async function refreshReports() {
    const from = byId("reportFrom").value; const to = byId("reportTo").value;
    const selectedPort = byId("reportPortFilter").value;
    const params = new URLSearchParams({ from, to });
    if (selectedPort) params.set("portId", selectedPort);
    feedback("Loading report dataâ€¦", "info");
    try {
        const [summary, utilization] = await Promise.all([
            api("reports/summary"),
            api(`reports/berth-utilization?${params}`)
        ]);
        byId("reportStats").innerHTML = [
            ["Total ships", summary.totalShips], ["Total ports", summary.totalPorts],
            ["Total berths", summary.totalBerths], ["Active & upcoming schedules", summary.activeUpcomingSchedules],
            ["Cancelled schedules", summary.cancelledSchedules], ["Occupied berth-hours", utilization.occupiedBerthHours],
            ["Berth utilization", `${utilization.utilizationPercent}%`]
        ].map(([label, value]) => `<article class="report-card"><h3>${esc(label)}</h3><strong style="font-size:26px;color:var(--navy)">${esc(value)}</strong></article>`).join("") + `<p class="muted" style="grid-column:1/-1">Schedule scope: ${esc(summary.scheduleScope)}. Utilization interval: ${formatDate(utilization.from)} to ${formatDate(utilization.to)}. Allocated intervals are clipped to this range and merged per berth; cancelled allocations are excluded.</p>`;
        byId("reportTable").innerHTML = utilization.ports.map(port => `<tr><td><strong>${esc(port.portName)}</strong></td><td><code>${esc(port.portBusinessId)}</code></td><td>${port.berthCount}</td><td>${esc(port.totalBerthHours)}</td><td>${esc(port.occupiedBerthHours)}</td><td>${esc(port.utilizationPercent)}%</td></tr>`).join("") || `<tr><td colspan="6" style="text-align:center;padding:24px">No ports or berths are available for this report.</td></tr>`;
        byId("reportArrivals").innerHTML = summary.upcomingArrivals.map(item => `<tr><td>${esc(item.shipName || item.shipBusinessId)}</td><td>${esc(item.portName || item.portBusinessId)}</td><td>${formatDate(item.arrivalTime)}</td></tr>`).join("") || `<tr><td colspan="3">No upcoming arrivals in ${esc(summary.scheduleScope.toLowerCase())}.</td></tr>`;
        byId("reportDepartures").innerHTML = summary.upcomingDepartures.map(item => `<tr><td>${esc(item.shipName || item.shipBusinessId)}</td><td>${esc(item.portName || item.portBusinessId)}</td><td>${formatDate(item.departureTime)}</td></tr>`).join("") || `<tr><td colspan="3">No upcoming departures in ${esc(summary.scheduleScope.toLowerCase())}.</td></tr>`;

        const availabilityText = byId("reportAvailability");
        if (selectedPort) {
            const availabilityParams = new URLSearchParams({ portId: selectedPort, arrival: from, departure: to });
            const availability = await api(`reports/berth-availability?${availabilityParams}`);
            const availableCount = availability.berths.filter(berth => berth.available).length;
            availabilityText.textContent = `${availableCount} of ${availability.berths.length} berths at this port are available for the complete selected interval.${availability.message ? ` ${availability.message}` : ""}`;
        } else {
            availabilityText.textContent = "Choose one port to check its berth availability for this interval.";
        }
        feedback("");
    } catch (error) { showError(error); }
}

async function renderReports() {
    const from = new Date(); from.setSeconds(0, 0);
    const to = new Date(from); to.setDate(to.getDate() + 30);
    byId("reportFrom").value = localDateTimeInput(from);
    byId("reportTo").value = localDateTimeInput(to);
    try {
        const ports = await api("ports");
        byId("reportPortFilter").innerHTML = `<option value="">All ports</option>` + ports.map(port => `<option value="${port.id}">${esc(port.portName)} (${esc(port.portId)})</option>`).join("");
        byId("reportFilterForm").addEventListener("submit", event => { event.preventDefault(); refreshReports(); });
        await refreshReports();
    } catch (error) { showError(error); }
}
function renderSettings(user) {
    const target = byId("settingsProfileContainer"); if (!target || !user) return;
    const passwordField = (label, id, autocomplete) => `<div style="display:flex;align-items:end;gap:8px"><div style="flex:1">${input(label, id, "", "password", true, `autocomplete="${autocomplete}"`)}</div><button type="button" class="button button-outline" aria-label="Show ${label.toLowerCase()}" aria-pressed="false" onclick="togglePasswordVisibility('${id}',this)">👁 Show</button></div>`;
    target.innerHTML = `<div class="settings-grid"><article class="panel settings-profile-card"><h2>${esc(user.fullName)}</h2><p class="muted">${user.role === "ADMIN" ? "System Administrator" : "Maritime Operational User"}</p><label>Username</label><input value="${esc(user.username)}" disabled><label>Assigned Role</label><input value="${esc(user.role)}" disabled></article><article class="panel"><p class="eyebrow">PASSWORD MANAGEMENT</p><h2>Change password</h2><p class="muted">Enter your current password, then choose a new password.</p><form id="passwordChangeForm">${passwordField("Current Password", "currentPassword", "current-password")}${passwordField("New Password", "newPassword", "new-password")}${passwordField("Confirm New Password", "confirmNewPassword", "new-password")}<p id="passwordFeedback" class="form-message" role="status" aria-live="polite" hidden></p><button class="button button-primary" type="submit">Update Password</button></form></article><article class="panel"><p class="eyebrow">SYSTEM &amp; SECURITY</p><h2>Session Parameters</h2><p><strong>Authentication:</strong> Session-Validated</p><p><strong>Database:</strong> shipport_db</p></article></div>`;
    byId("passwordChangeForm").addEventListener("submit", async event => {
        event.preventDefault();
        const currentPassword = byId("currentPassword").value;
        const newPassword = byId("newPassword").value;
        const confirmNewPassword = byId("confirmNewPassword").value;
        const message = byId("passwordFeedback");
        const invalid = !currentPassword ? "Enter your current password."
            : !newPassword ? "Enter a new password."
            : newPassword.length < 8 ? "New password must be at least 8 characters."
            : newPassword !== confirmNewPassword ? "New password and confirmation do not match." : "";
        if (invalid) { feedback(invalid, "error", message); return; }
        try {
            const result = await api("auth/password", { method: "PUT", body: { currentPassword, newPassword, confirmNewPassword } });
            ["currentPassword", "newPassword", "confirmNewPassword"].forEach(id => { byId(id).value = ""; });
            feedback(result.message || "Password updated successfully.", "success", message);
        } catch (error) { feedback(error.message || "Unable to update password.", "error", message); }
    });
}
window.togglePasswordVisibility = (id, button) => {
    const field = byId(id);
    if (!field || !button) return;
    const show = field.type === "password";
    field.type = show ? "text" : "password";
    button.textContent = show ? "Hide" : "👁 Show";
    button.setAttribute("aria-pressed", String(show));
    button.setAttribute("aria-label", `${show ? "Hide" : "Show"} ${field.labels?.[0]?.textContent || "password"}`);
};

function validateUsername(value) { return !value.trim() ? "Please enter your username." : value.trim().length > 50 ? "Username must be 50 characters or fewer." : ""; }
function validatePassword(value) { return !value.trim() ? "Please enter your password." : ""; }
function setupForms() {
    const login = byId("loginForm");
    if (login) login.addEventListener("submit", event => { const invalid = validateUsername(byId("loginUsername").value) || validatePassword(byId("loginPassword").value); if (invalid) { event.preventDefault(); byId("loginMessage").textContent = invalid; } });
    const params = new URLSearchParams(location.search); if (byId("loginMessage") && params.has("error")) byId("loginMessage").textContent = params.get("error");
}
async function showLoggedInUser() {
    const authPage = document.body.classList.contains("auth-page");
    try {
        const user = await api("auth/session", { redirectOn401: false }); state.user = user;
        const admin = user.role === "ADMIN"; const page = document.body.dataset.page;
        if (!admin && page === "reports") { window.location.assign(new URL("dashboard.html", document.baseURI)); return null; }
        const name = byId("dashboardUserName"), role = byId("dashboardUserRole"), initials = byId("dashboardUserInitials");
        if (name) name.textContent = user.fullName; if (role) role.textContent = admin ? "Administrator" : "User";
        if (initials) initials.textContent = (user.fullName || "US").split(/\s+/).map(part => part[0]).join("").slice(0, 2).toUpperCase();
        if (byId("dashboardGreeting")) byId("dashboardGreeting").textContent = admin ? "Operations Command Center" : "My Operational Dashboard";
        if (byId("dashboardEyebrow")) byId("dashboardEyebrow").textContent = admin ? "SYSTEM MANAGEMENT CONSOLE" : "PERSONAL MARITIME OVERVIEW";
        if (byId("roleBadgeContainer")) byId("roleBadgeContainer").textContent = admin ? `Administrator session active (${user.fullName}).` : `Personal operational session (${user.fullName}).`;
        return user;
    } catch (error) { if (!authPage) window.location.assign(new URL("login.html", document.baseURI)); return null; }
}
function setupSearch() {
    const bind = (id, callback) => { const element = byId(id); if (!element) return; element.addEventListener("input", () => { clearTimeout(state.searchTimer); state.searchTimer = setTimeout(() => callback().catch(showError), 250); }); };
    bind("shipSearch", () => loadShips(byId("shipSearch").value.trim()));
    bind("portSearch", () => loadPorts(byId("portSearch").value.trim()));
}

document.addEventListener("DOMContentLoaded", async () => {
    setupForms();
    if (document.body.dataset.page === "berths") { window.location.replace(new URL("ports.html", document.baseURI)); return; }
    const user = await showLoggedInUser();
    if (!user && !document.body.classList.contains("auth-page")) return;
    const page = document.body.dataset.page; buildSidebar(page, user?.role || "USER"); setupSearch();
    try {
        if (page === "dashboard" && user) await renderDashboard(user);
        else if (page === "ships" && user) await loadShips();
        else if (page === "ports" && user) await loadPorts();
        else if (page === "port-detail" && user) await renderPortDetail();
        else if (page === "schedules" && user) await loadSchedules();
        else if (page === "reports" && user) renderReports();
        else if (page === "settings" && user) renderSettings(user);
    } catch (error) { showError(error); }
    const menu = byId("menuButton"); if (menu) menu.addEventListener("click", () => byId("sidebar")?.classList.toggle("open"));
});
