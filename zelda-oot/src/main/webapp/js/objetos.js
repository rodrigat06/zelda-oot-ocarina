/* ============================================================
   Zelda: Ocarina of Time — CRUD de Objetos
   ============================================================ */

document.addEventListener('DOMContentLoaded', () => {
    loadObjetos();
    bindObjetoForm();
});

/* ---------- Cargar objetos ---------- */

async function loadObjetos() {
    const tbody = document.querySelector('#objetos-table tbody');
    const loading = document.getElementById('objetos-loading');
    const table = document.getElementById('objetos-table');

    loading.classList.remove('hidden');
    table.style.display = 'none';

    try {
        const objetos = await API.objetos.getAll();
        tbody.innerHTML = '';

        if (objetos.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="empty-state">No hay objetos registrados. ¡Abre cofres!</td></tr>';
        } else {
            objetos.forEach(o => {
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${escapeHtml(o.id)}</td>
                    <td><strong>${escapeHtml(o.nombre)}</strong></td>
                    <td>${tipoBadge(o.tipo)}</td>
                    <td>${escapeHtml(o.descripcion || '—')}</td>
                    <td>
                        <button class="btn btn-edit" onclick="editObjeto(${o.id}, '${escapeHtml(o.nombre).replace(/'/g, "\\'")}', '${escapeHtml(o.tipo).replace(/'/g, "\\'")}', '${escapeHtml(o.descripcion || '').replace(/'/g, "\\'")}')">✏️ Editar</button>
                        <button class="btn btn-danger" onclick="deleteObjeto(${o.id}, '${escapeHtml(o.nombre).replace(/'/g, "\\'")}')">🗑️ Eliminar</button>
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

/* ---------- Formulario de objetos ---------- */

function bindObjetoForm() {
    const form = document.getElementById('objeto-form');
    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        hideError('objeto-error');

        const id = document.getElementById('objeto-id').value;
        const nombre = document.getElementById('objeto-nombre').value.trim();
        const tipo = document.getElementById('objeto-tipo').value;
        const descripcion = document.getElementById('objeto-descripcion').value.trim();

        if (!nombre) {
            showError('objeto-error', 'El nombre del objeto es obligatorio.');
            return;
        }
        if (!tipo) {
            showError('objeto-error', 'Debes seleccionar un tipo de objeto.');
            return;
        }

        const body = { nombre, tipo, descripcion };

        try {
            if (id) {
                await API.objetos.update(parseInt(id), body);
            } else {
                await API.objetos.create(body);
            }
            cancelObjeto();
            loadObjetos();
        } catch (error) {
            showError('objeto-error', error.message);
        }
    });
}

function editObjeto(id, nombre, tipo, descripcion) {
    document.getElementById('objeto-id').value = id;
    document.getElementById('objeto-nombre').value = nombre;
    document.getElementById('objeto-tipo').value = tipo;
    document.getElementById('objeto-descripcion').value = descripcion;
    document.getElementById('objeto-form-title').textContent = 'Editar Objeto';
    hideError('objeto-error');
    document.getElementById('objeto-form').scrollIntoView({ behavior: 'smooth' });
}

async function deleteObjeto(id, nombre) {
    if (!confirmAction(`¿Estás seguro de eliminar el objeto "${nombre}"? Si está asignado a alguna mazmorra, no se podrá eliminar.`)) {
        return;
    }

    try {
        await API.objetos.delete(id);
        loadObjetos();
    } catch (error) {
        alert('Error: ' + error.message);
    }
}

function cancelObjeto() {
    document.getElementById('objeto-form').reset();
    document.getElementById('objeto-id').value = '';
    document.getElementById('objeto-form-title').textContent = 'Nuevo Objeto';
    hideError('objeto-error');
}
