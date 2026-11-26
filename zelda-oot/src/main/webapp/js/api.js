/* ============================================================
   Zelda: Ocarina of Time — Módulo de llamadas a la API REST
   ============================================================ */

const API = {
    base: '/api',

    /* ---------- Helpers ---------- */

    /**
     * Realiza una petición GET y devuelve el JSON parseado.
     */
    async get(endpoint, params = {}) {
        const url = new URL(`${this.base}${endpoint}`, window.location.origin);
        for (const [key, value] of Object.entries(params)) {
            if (value !== null && value !== undefined && value !== '') {
                url.searchParams.append(key, value);
            }
        }
        return this.request(url.toString());
    },

    /**
     * Realiza una petición POST con cuerpo JSON.
     */
    async post(endpoint, body) {
        return this.request(`${this.base}${endpoint}`, {
            method: 'POST',
            body: JSON.stringify(body),
        });
    },

    /**
     * Realiza una petición PUT con cuerpo JSON.
     */
    async put(endpoint, params, body) {
        const url = new URL(`${this.base}${endpoint}`, window.location.origin);
        for (const [key, value] of Object.entries(params)) {
            if (value !== null && value !== undefined && value !== '') {
                url.searchParams.append(key, value);
            }
        }
        return this.request(url.toString(), {
            method: 'PUT',
            body: JSON.stringify(body),
        });
    },

    /**
     * Realiza una petición DELETE.
     */
    async delete(endpoint, params = {}) {
        const url = new URL(`${this.base}${endpoint}`, window.location.origin);
        for (const [key, value] of Object.entries(params)) {
            if (value !== null && value !== undefined && value !== '') {
                url.searchParams.append(key, value);
            }
        }
        return this.request(url.toString(), { method: 'DELETE' });
    },

    /**
     * Ejecuta la petición fetch y maneja errores HTTP.
     * Devuelve el JSON de la respuesta. Si el servidor responde
     * con un campo "error", lanza una excepción con ese mensaje.
     */
    async request(url, options = {}) {
        const headers = { 'Content-Type': 'application/json' };
        if (options.headers) {
            Object.assign(headers, options.headers);
        }

        try {
            const response = await fetch(url, { ...options, headers });

            if (!response.ok) {
                const data = await response.json().catch(() => ({}));
                const errorMsg = data.error || `Error ${response.status}: ${response.statusText}`;
                throw new Error(errorMsg);
            }

            return response.json();
        } catch (error) {
            if (error instanceof TypeError && error.message.includes('fetch')) {
                throw new Error('No se pudo conectar con el servidor. Verifica que la aplicación esté en ejecución.');
            }
            throw error;
        }
    },

    /* ---------- Regiones ---------- */

    regiones: {
        getAll: () => API.get('/regiones'),
        getById: (id) => API.get('/regiones', { id }),
        create: (body) => API.post('/regiones', body),
        update: (id, body) => API.put('/regiones', { id }, body),
        delete: (id) => API.delete('/regiones', { id }),
    },

    /* ---------- Mazmorras ---------- */

    mazmorras: {
        getAll: () => API.get('/mazmorras'),
        getById: (id) => API.get('/mazmorras', { id }),
        getByRegion: (regionId) => API.get('/mazmorras', { regionId }),
        create: (body) => API.post('/mazmorras', body),
        update: (id, body) => API.put('/mazmorras', { id }, body),
        delete: (id) => API.delete('/mazmorras', { id }),
    },

    /* ---------- Objetos ---------- */

    objetos: {
        getAll: () => API.get('/objetos'),
        getById: (id) => API.get('/objetos', { id }),
        getByTipo: (tipo) => API.get('/objetos', { tipo }),
        create: (body) => API.post('/objetos', body),
        update: (id, body) => API.put('/objetos', { id }, body),
        delete: (id) => API.delete('/objetos', { id }),
    },

    /* ---------- Ocarina ---------- */

    ocarina: {
        getSongs: () => API.get('/ocarina/canciones'),
        getLeaderboard: () => API.get('/ocarina/puntuaciones'),
        saveScore: (body) => API.post('/ocarina/puntuaciones', body),
    },
};

/* ---------- Utilidades UI ---------- */

/**
 * Muestra un mensaje de error en el elemento indicado.
 */
function showError(elementId, message) {
    const el = document.getElementById(elementId);
    el.textContent = message;
    el.classList.add('visible');
}

/**
 * Oculta un mensaje de error.
 */
function hideError(elementId) {
    const el = document.getElementById(elementId);
    el.textContent = '';
    el.classList.remove('visible');
}

/**
 * Muestra/oculta el indicador de carga.
 */
function setLoading(elementId, loading) {
    const el = document.getElementById(elementId);
    if (loading) {
        el.classList.remove('hidden');
    } else {
        el.classList.add('hidden');
    }
}

/**
 * Confirma una acción destructiva.
 */
function confirmAction(message) {
    return confirm(message || '¿Estás seguro de que deseas eliminar este elemento?');
}

/**
 * Formatea el tipo de objeto para mostrar como badge.
 */
function tipoBadge(tipo) {
    const labels = {
        item: '🗡️ Item',
        corazon: '❤️ Corazón',
        llave: '🔑 Llave',
        medicina: '🧪 Medicina',
    };
    return `<span class="badge badge-${tipo}">${labels[tipo] || tipo}</span>`;
}

/**
 * Escapa HTML para prevenir XSS en los valores mostrados.
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text || '';
    return div.innerHTML;
}
