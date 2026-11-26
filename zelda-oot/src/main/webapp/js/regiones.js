/* ============================================================
   Zelda: Ocarina of Time — CRUD de Regiones
   ============================================================ */

document.addEventListener('DOMContentLoaded', () => {
    initTabs();
    loadRegiones();
    bindRegionForm();
});

/* ---------- Pestañas ---------- */

function initTabs() {
    document.querySelectorAll('.tab').forEach(tab => {
        tab.addEventListener('click', () => {
            document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
            document.querySelectorAll('.panel').forEach(p => p.classList.remove('active'));
            tab.classList.add('active');
            const panelId = tab.getAttribute('data-tab');
            document.getElementById(panelId).classList.add('active');
        });
    });
}

/* ---------- Cargar regiones ---------- */

async function loadRegiones() {
    const tbody = document.querySelector('#regiones-table tbody');
    const loading = document.getElementById('regiones-loading');
    const table = document.getElementById('regiones-table');

    loading.classList.remove('hidden');
    table.style.display = 'none';

    try {
        const regiones = await API.regiones.getAll();
        tbody.innerHTML = '';

        if (regiones.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="empty-state">No hay regiones registradas. ¡Explora Hyrule!</td></tr>';
        } else {
            regiones.forEach(r => {
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${escapeHtml(r.id)}</td>
                    <td><strong>${escapeHtml(r.nombre)}</strong></td>
                    <td>${escapeHtml(r.descripcion || '—')}</td>
                    <td>${r.totalMazmorras || 0}</td>
                    <td>
                        <button class="btn btn-edit" onclick="editRegion(${r.id}, '${escapeHtml(r.nombre).replace(/'/g, "\\'")}', '${escapeHtml(r.descripcion || '').replace(/'/g, "\\'")}')">✏️ Editar</button>
                        <button class="btn btn-danger" onclick="deleteRegion(${r.id}, '${escapeHtml(r.nombre).replace(/'/g, "\\'")}')">🗑️ Eliminar</button>
                    </td>
                `;
                tbody.appendChild(tr);
            });
        }
    } catch (error) {
        tbody.innerHTML = `<tr><td colspan="5" class="empty-state" style="color:var(--danger-light)">${escapeHtml(error.message)}</td></tr>`;
    } finally {
        loading.classList.add('hidden');
        table.style.display = '';
    }
}

/* ---------- Formulario de regiones ---------- */

function bindRegionForm() {
    const form = document.getElementById('region-form');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        hideError('region-error');

        const id = document.getElementById('region-id').value;
        const nombre = document.getElementById('region-nombre').value.trim();
        const descripcion = document.getElementById('region-descripcion').value.trim();

        if (!nombre) {
            showError('region-error', 'El nombre de la región es obligatorio.');
            return;
        }

        const body = { nombre, descripcion };

        try {
            if (id) {
                await API.regiones.update(parseInt(id), body);
            } else {
                await API.regiones.create(body);
            }
            cancelRegion();
            loadRegiones();
        } catch (error) {
            showError('region-error', error.message);
        }
    });
}

function editRegion(id, nombre, descripcion) {
    document.getElementById('region-id').value = id;
    document.getElementById('region-nombre').value = nombre;
    document.getElementById('region-descripcion').value = descripcion;
    document.getElementById('region-form-title').textContent = 'Editar Región';
    hideError('region-error');
    document.getElementById('region-form').scrollIntoView({ behavior: 'smooth' });
}

async function deleteRegion(id, nombre) {
    if (!confirmAction(`¿Estás seguro de eliminar la región "${nombre}"? Si tiene mazmorras asociadas, no se podrá eliminar.`)) {
        return;
    }

    try {
        await API.regiones.delete(id);
        loadRegiones();
    } catch (error) {
        alert('Error: ' + error.message);
    }
}

function cancelRegion() {
    document.getElementById('region-form').reset();
    document.getElementById('region-id').value = '';
    document.getElementById('region-form-title').textContent = 'Nueva Región';
    hideError('region-error');
}
