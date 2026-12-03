// Frontend de IncidenciasCentro. Se sirve desde el mismo Spring Boot.
const API_URL = "";

const $ = (id) => document.getElementById(id);
let jwt = localStorage.getItem("incidencias_jwt");
let jwtClaims = null;
let showingAll = false;

function decodeToken(token) {
    try {
        const payload = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
        const decoded = atob(payload);
        const escaped = Array.from(decoded, char =>
            "%" + char.charCodeAt(0).toString(16).padStart(2, "0")
        ).join("");
        return JSON.parse(decodeURIComponent(escaped));
    } catch {
        return null;
    }
}

function userRoles() {
    return Array.isArray(jwtClaims?.roles) ? jwtClaims.roles : [];
}

function hasRole(...roles) {
    return roles.some(role => userRoles().includes(role));
}

function showMessage(message, type = "error") {
    $("message").textContent = message;
    $("message").className = `message ${type}`;
    window.scrollTo({ top: 0, behavior: "smooth" });
}

function clearMessage() {
    $("message").textContent = "";
    $("message").className = "message hidden";
}

function apiErrorMessage(status, data) {
    const detail = data?.detail || data?.message || data?.error || data?.title;
    if (status === 401) return detail || "No autorizado. Comprueba tus credenciales o inicia sesión de nuevo.";
    if (status === 403) return detail || "No tienes permisos para realizar esta operación.";
    if (status === 404) return detail || "No se ha encontrado el recurso o no tienes permiso para verlo.";
    if (status === 400 || status === 422) return detail || "La petición no es válida. Revisa los datos introducidos.";
    if (status === 409) return detail || "Ya existe una cuenta con ese correo.";
    return detail || `Error del servidor (HTTP ${status}).`;
}

async function apiRequest(path, options = {}) {
    const headers = { Accept: "application/json", ...(options.headers || {}) };

    if (options.body !== undefined) headers["Content-Type"] = "application/json";
    if (jwt && options.auth !== false) headers.Authorization = `Bearer ${jwt}`;

    const response = await fetch(API_URL + path, { ...options, headers });

    if (response.status === 204) return null;

    const responseText = await response.text();
    let data = null;
    if (responseText) {
        try { data = JSON.parse(responseText); }
        catch { data = { message: responseText }; }
    }

    if (!response.ok) {
        const message = apiErrorMessage(response.status, data);
        if (response.status === 401 && options.auth !== false) logout(false);
        throw new Error(message);
    }
    return data;
}

function logout(showConfirmation = true) {
    jwt = null;
    jwtClaims = null;
    localStorage.removeItem("incidencias_jwt");
    $("authPanel").classList.remove("hidden");
    $("appPanel").classList.add("hidden");
    $("logoutBtn").classList.add("hidden");
    $("sessionInfo").textContent = "Gestión de incidencias";
    if (showConfirmation) showMessage("Has cerrado la sesión correctamente.", "success");
}

function activateSession() {
    jwtClaims = jwt ? decodeToken(jwt) : null;

    if (!jwtClaims || (jwtClaims.exp && jwtClaims.exp * 1000 <= Date.now())) {
        logout(false);
        return;
    }

    $("authPanel").classList.add("hidden");
    $("appPanel").classList.remove("hidden");
    $("logoutBtn").classList.remove("hidden");
    $("sessionInfo").textContent = `${jwtClaims.sub || "Usuario"} · ${userRoles().join(", ")}`;
    $("welcomeText").textContent = `Sesión iniciada como ${jwtClaims.sub || "usuario"}.`;

    $("allIncidentsBtn").classList.toggle("hidden", !hasRole("ROLE_TECNICO", "ROLE_ADMIN"));
    $("adminPanel").classList.toggle("hidden", !hasRole("ROLE_ADMIN"));

    loadIncidents(false);
    if (hasRole("ROLE_ADMIN")) loadUsers();
}

function switchAuthForm(showRegister) {
    clearMessage();
    $("loginForm").classList.toggle("hidden", showRegister);
    $("registerForm").classList.toggle("hidden", !showRegister);
    $("showLogin").classList.toggle("active", !showRegister);
    $("showRegister").classList.toggle("active", showRegister);
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    })[char]);
}

function getOwnerName(incident) {
    const user = incident.usuario || {};
    return [user.nombre, user.apellido].filter(Boolean).join(" ") || user.email || "Usuario";
}

// Registro: el backend asigna ROLE_USER automáticamente.
$("registerForm").addEventListener("submit", async event => {
    event.preventDefault();
    clearMessage();

    const email = $("regEmail").value.trim();
    const request = {
        nombre: $("regNombre").value.trim(),
        apellido: $("regApellido").value.trim(),
        dni: $("regDni").value.trim().toUpperCase(),
        telefono: $("regTelefono").value.trim() || null,
        email,
        password: $("regPassword").value
    };

    try {
        await apiRequest("/api/auth/registro", {
            method: "POST",
            auth: false,
            body: JSON.stringify(request)
        });

        $("registerForm").reset();
        switchAuthForm(false);
        $("loginEmail").value = email;

        showMessage(
            "Cuenta creada correctamente. Ya puedes iniciar sesión.",
            "success"
        );
    } catch (error) {
        showMessage(error.message);
    }
});

// Inicio de sesión: guarda el JWT devuelto por TokenResponse.
$("loginForm").addEventListener("submit", async event => {
    event.preventDefault();
    clearMessage();

    try {
        const result = await apiRequest("/api/auth/login", {
            method: "POST",
            auth: false,
            body: JSON.stringify({
                email: $("loginEmail").value.trim(),
                password: $("loginPassword").value
            })
        });

        if (!result?.token) throw new Error("La API no ha devuelto el campo 'token'.");
        jwt = result.token;
        localStorage.setItem("incidencias_jwt", jwt);
        activateSession();
        showMessage("Sesión iniciada correctamente.", "success");
    } catch (error) {
        showMessage(error.message);
    }
});

$("showLogin").addEventListener("click", () => switchAuthForm(false));
$("showRegister").addEventListener("click", () => switchAuthForm(true));
$("logoutBtn").addEventListener("click", () => logout(true));

// Crear una incidencia. El autor lo determina el backend usando el JWT.
$("incidentForm").addEventListener("submit", async event => {
    event.preventDefault();
    clearMessage();

    try {
        await apiRequest("/api/incidencias", {
            method: "POST",
            body: JSON.stringify({
                titulo: $("incidentTitle").value.trim(),
                descripcion: $("incidentDescription").value.trim()
            })
        });
        $("incidentForm").reset();
        showMessage("Incidencia creada correctamente.", "success");
        loadIncidents(false);
    } catch (error) {
        showMessage(error.message);
    }
});

async function loadIncidents(all = false) {
    showingAll = all && hasRole("ROLE_TECNICO", "ROLE_ADMIN");
    $("listTitle").textContent = showingAll ? "Todas las incidencias" : "Mis incidencias";
    $("incidentsList").innerHTML = '<div class="empty-state">Cargando incidencias...</div>';

    try {
        const endpoint = showingAll ? "/api/incidencias/todas" : "/api/incidencias";
        const incidents = await apiRequest(endpoint);
        renderIncidents(incidents);
    } catch (error) {
        $("incidentsList").innerHTML = `<div class="empty-state">${escapeHtml(error.message)}</div>`;
    }
}

function renderIncidents(incidents) {
    if (!Array.isArray(incidents) || incidents.length === 0) {
        $("incidentsList").innerHTML = '<div class="empty-state">No hay incidencias que mostrar.</div>';
        return;
    }

    $("incidentsList").innerHTML = incidents.map(incident => {
        const status = String(incident.estado || "").toUpperCase();
        const canChangeStatus = hasRole("ROLE_TECNICO", "ROLE_ADMIN");
        const canDelete = hasRole("ROLE_ADMIN");

        return `
      <article class="incident-card">
        <div class="toolbar">
          <span class="status ${escapeHtml(status)}">${escapeHtml(status || "SIN ESTADO")}</span>
          <small>#${escapeHtml(incident.id)}</small>
        </div>
        <h3>${escapeHtml(incident.titulo)}</h3>
        <p>${escapeHtml(incident.descripcion)}</p>
        <p><small>Fecha: ${escapeHtml(incident.fechaCreacion || "—")}</small></p>
        ${showingAll ? `<p><small>Autor: ${escapeHtml(getOwnerName(incident))}</small></p>` : ""}
        <div class="actions">
          <button class="btn btn-secondary btn-small" data-view="${escapeHtml(incident.id)}" type="button">Ver detalle</button>
          ${canChangeStatus ? `
            <select id="state-${escapeHtml(incident.id)}" aria-label="Nuevo estado">
              <option value="ABIERTA" ${status === "ABIERTA" ? "selected" : ""}>ABIERTA</option>
              <option value="EN_PROCESO" ${status === "EN_PROCESO" ? "selected" : ""}>EN_PROCESO</option>
              <option value="RESUELTA" ${status === "RESUELTA" ? "selected" : ""}>RESUELTA</option>
            </select>
            <button class="btn btn-small" data-state="${escapeHtml(incident.id)}" type="button">Guardar estado</button>
          ` : ""}
          ${canDelete ? `<button class="btn btn-danger btn-small" data-delete="${escapeHtml(incident.id)}" type="button">Eliminar</button>` : ""}
        </div>
        <div id="detail-${escapeHtml(incident.id)}" class="detail-box hidden"></div>
      </article>
    `;
    }).join("");

    document.querySelectorAll("[data-view]").forEach(button =>
        button.addEventListener("click", () => viewIncident(button.dataset.view))
    );
    document.querySelectorAll("[data-state]").forEach(button =>
        button.addEventListener("click", () => updateIncidentState(button.dataset.state))
    );
    document.querySelectorAll("[data-delete]").forEach(button =>
        button.addEventListener("click", () => deleteIncident(button.dataset.delete))
    );
}

// Consultar una incidencia por su ID. El backend comprueba si el usuario puede verla.
async function viewIncident(id) {
    const detail = $(`detail-${id}`);
    try {
        const incident = await apiRequest(`/api/incidencias/${encodeURIComponent(id)}`);
        detail.classList.remove("hidden");
        detail.innerHTML = `
      <p><strong>Detalle de la incidencia #${escapeHtml(incident.id)}</strong></p>
      <p>Título: ${escapeHtml(incident.titulo)}</p>
      <p>Descripción: ${escapeHtml(incident.descripcion)}</p>
      <p>Estado: ${escapeHtml(incident.estado)}</p>
      <p>Fecha: ${escapeHtml(incident.fechaCreacion)}</p>
      <p>Autor: ${escapeHtml(getOwnerName(incident))}</p>
    `;
    } catch (error) {
        showMessage(error.message);
    }
}

// El controlador recibe el enum Estado como una cadena JSON, por ejemplo "EN_PROCESO".
async function updateIncidentState(id) {
    const state = $(`state-${id}`).value;
    try {
        await apiRequest(`/api/incidencias/${encodeURIComponent(id)}/estado`, {
            method: "PUT",
            body: JSON.stringify(state)
        });
        showMessage("Estado actualizado correctamente.", "success");
        loadIncidents(showingAll);
    } catch (error) {
        showMessage(error.message);
    }
}

// El backend limita esta operación al rol ROLE_ADMIN.
async function deleteIncident(id) {
    if (!confirm(`¿Seguro que quieres eliminar la incidencia #${id}?`)) return;

    try {
        await apiRequest(`/api/incidencias/${encodeURIComponent(id)}`, { method: "DELETE" });
        showMessage("Incidencia eliminada.", "success");
        loadIncidents(showingAll);
    } catch (error) {
        showMessage(error.message);
    }
}

// Gestión de roles: endpoints protegidos para ROLE_ADMIN.
async function loadUsers() {
    $("usersList").innerHTML = '<div class="empty-state">Cargando usuarios...</div>';

    try {
        const users = await apiRequest("/api/usuarios");
        if (!Array.isArray(users) || users.length === 0) {
            $("usersList").innerHTML = '<div class="empty-state">No hay usuarios.</div>';
            return;
        }

        $("usersList").innerHTML = users.map(user => {
            const currentRole = String(user.rol || "ROLE_USER").split(",")[0].trim();
            return `
        <div class="user-row">
          <div class="user-info">
            <strong>${escapeHtml(user.nombre)} ${escapeHtml(user.apellido)}</strong>
            <small>${escapeHtml(user.email)} · ID ${escapeHtml(user.id)}</small>
          </div>
          <div class="user-actions">
            <select id="role-${escapeHtml(user.id)}" aria-label="Rol de ${escapeHtml(user.email)}">
              <option value="ROLE_USER" ${currentRole === "ROLE_USER" ? "selected" : ""}>Usuario</option>
              <option value="ROLE_TECNICO" ${currentRole === "ROLE_TECNICO" ? "selected" : ""}>Técnico</option>
              <option value="ROLE_ADMIN" ${currentRole === "ROLE_ADMIN" ? "selected" : ""}>Administrador</option>
            </select>
            <button class="btn btn-small" data-role="${escapeHtml(user.id)}" type="button">Guardar rol</button>
          </div>
        </div>
      `;
        }).join("");

        document.querySelectorAll("[data-role]").forEach(button =>
            button.addEventListener("click", () => changeUserRole(button.dataset.role))
        );
    } catch (error) {
        $("usersList").innerHTML = `<div class="empty-state">${escapeHtml(error.message)}</div>`;
    }
}

async function changeUserRole(id) {
    const rol = $(`role-${id}`).value;
    if (!confirm(`¿Cambiar el rol del usuario #${id} a ${rol}?`)) return;

    try {
        await apiRequest(`/api/usuarios/${encodeURIComponent(id)}/rol`, {
            method: "PUT",
            body: JSON.stringify({ rol })
        });
        showMessage("Rol actualizado correctamente.", "success");
        loadUsers();
    } catch (error) {
        showMessage(error.message);
    }
}

$("myIncidentsBtn").addEventListener("click", () => {
    clearMessage();
    loadIncidents(false);
});
$("allIncidentsBtn").addEventListener("click", () => {
    clearMessage();
    loadIncidents(true);
});
$("refreshBtn").addEventListener("click", () => loadIncidents(showingAll));

// Recuperar la sesión guardada al recargar la página.
if (jwt) activateSession();
