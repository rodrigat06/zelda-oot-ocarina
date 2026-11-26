/* ============================================================
   Zelda: Ocarina of Time — CRUD de Mazmorras
   ============================================================ */

document.addEventListener('DOMContentLoaded', () => {
    loadRegionesForSelect();
    loadMazmorras();
    bindMazmorraForm();
});

/* ---------- Poblar selector de regiones ---------- */

async function loadRegionesForSelect() {
    const select = document.getElementById('mazmorra-regionId');
    try {
        const regiones = await API.regiones.getAll();
        select.innerHTML = '<option value="">— Seleccionar región —</option>';
        regiones.forEach(r => {
            const option = document.createElement('option');
            option.value = r.id;
            option.textContent = r.nombre;
            select.appendChild(option);
        });
    } catch (error) {
        console.error('No se pudieron cargar las regiones:', error);
    }
}

/* ---------- Cargar mazmorras ---------- */

async function loadMazmorras() {
    const tbody = document.querySelector('#mazmorras-table tbody');
    const loading = document.getElementById('mazmorras-loading');
    const table = document.getElementById('mazmorras-table');

    loading.classList.remove('hidden');
    table.style.display = 'none';

    try {
        const mazmorras = await API.mazmorras.getAll();
        tbody.innerHTML = '';

        if (mazmorras.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="empty-state">No hay mazmorras registradas. ¡Es hora de explorar!</td></tr>';
        } else {
            mazmorras.forEach(m => {
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${escapeHtml(m.id)}</td>
                    <td><strong>${escapeHtml(m.nombre)}</strong></td>
                    <td>${escapeHtml(m.jefe)}</td>
                    <td>${escapeHtml(m.objeto)}</td>
                    <td>${escapeHtml(m.regionNombre || '—')}</td>
                    <td>
                        <button class="btn btn-edit" onclick="editMazmorra(${m.id}, '${escapeHtml(m.nombre).replace(/'/g, "\\'")}', '${escapeHtml(m.jefe).replace(/'/g, "\\'")}', '${escapeHtml(m.objeto).replace(/'/g, "\\'")}', ${m.regionId || ''})">✏️ Editar</button>
                        <button class="btn btn-danger" onclick="deleteMazmorra(${m.id}, '${escapeHtml(m.nombre).replace(/'/g, "\\'")}')">🗑️ Eliminar</button>
                    </td>
                `;
                tbody.appendChild(tr);
            });
        }
    } catch (error) {
        tbody.innerHTML = `<tr><td colspan="6" class="empty-state" style="color:var(--danger-light)">${escapeHtml(error.message)}</td></tr>`;
    } finally {
        loading.classList.add('hidden');
        table.style.display = '';
    }
}

/* ---------- Formulario de mazmorras ---------- */

function bindMazmorraForm() {
    const form = document.getElementById('mazmorra-form');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        hideError('mazmorra-error');

        const id = document.getElementById('mazmorra-id').value;
        const nombre = document.getElementById('mazmorra-nombre').value.trim();
        const jefe = document.getElementById('mazmorra-jefe').value.trim();
        const objeto = document.getElementById('mazmorra-objeto').value.trim();
        const regionId = document.getElementById('mazmorra-regionId').value;

        if (!nombre) {
            showError('mazmorra-error', 'El nombre de la mazmorra es obligatorio.');
            return;
        }
        if (!jefe) {
            showError('mazmorra-error', 'El nombre del jefe es obligatorio.');
            return;
        }
        if (!objeto) {
            showError('mazmorra-error', 'El objeto obtenido es obligatorio.');
            return;
        }
        if (!regionId) {
            showError('mazmorra-error', 'Debes seleccionar una región.');
            return;
        }

        const body = { nombre, jefe, objeto, regionId: parseInt(regionId) };

        try {
            if (id) {
                await API.mazmorras.update(parseInt(id), body);
            } else {
                await API.mazmorras.create(body);
            }
            cancelMazmorra();
            loadMazmorras();
        } catch (error) {
            showError('mazmorra-error', error.message);
        }
    });
}

function editMazmorra(id, nombre, jefe, objeto, regionId) {
    document.getElementById('mazmorra-id').value = id;
    document.getElementById('mazmorra-nombre').value = nombre;
    document.getElementById('mazmorra-jefe').value = jefe;
    document.getElementById('mazmorra-objeto').value = objeto;
    if (regionId) {
        document.getElementById('mazmorra-regionId').value = regionId;
    }
    document.getElementById('mazmorra-form-title').textContent = 'Editar Mazmorra';
    hideError('mazmorra-error');
    document.getElementById('mazmorra-form').scrollIntoView({ behavior: 'smooth' });
}

async function deleteMazmorra(id, nombre) {
    if (!confirmAction(`¿Estás seguro de eliminar la mazmorra "${nombre}"?`)) {
        return;
    }

    try {
        await API.mazmorras.delete(id);
        loadMazmorras();
    } catch (error) {
        alert('Error: ' + error.message);
    }
}

function cancelMazmorra() {
    document.getElementById('mazmorra-form').reset();
    document.getElementById('mazmorra-id').value = '';
    document.getElementById('mazmorra-form-title').textContent = 'Nueva Mazmorra';
    hideError('mazmorra-error');
}
