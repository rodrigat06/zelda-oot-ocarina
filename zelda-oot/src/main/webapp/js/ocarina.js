/* ============================================================
   Zelda: Ocarina of Time — Minijuego de la Ocarina
   ============================================================ */

const OCARINA_NOTES = {
    arriba: { simbolo: '↑', boton: 'Arriba', nombre: 'D5', frecuencia: 587.33 },
    abajo: { simbolo: '↓', boton: 'Abajo', nombre: 'F4', frecuencia: 349.23 },
    izquierda: { simbolo: '←', boton: 'Izquierda', nombre: 'B4', frecuencia: 493.88 },
    derecha: { simbolo: '→', boton: 'Derecha', nombre: 'A4', frecuencia: 440 },
    a: { simbolo: 'A', boton: 'A', nombre: 'D4', frecuencia: 293.66 },
};

const OCARINA_KEYS = {
    ArrowUp: 'arriba',
    ArrowDown: 'abajo',
    ArrowLeft: 'izquierda',
    ArrowRight: 'derecha',
    KeyA: 'a',
};

const MELODY_RHYTHMS = {
    'Nana de Zelda': { tempo: 88, beats: [1, 1, 1, 1, 1, 1] },
    'Canción de Epona': { tempo: 108, beats: [1, 0.5, 0.5, 1, 0.5, 1.5] },
    'Canción de Saria': { tempo: 124, beats: [0.5, 0.5, 1, 0.5, 0.5, 1] },
    'Canción del Sol': { tempo: 112, beats: [1, 0.5, 0.5, 1, 0.5, 1.5] },
    'Canción del Tiempo': { tempo: 92, beats: [1, 1, 1, 1, 1, 2] },
    'Canción de las Tormentas': { tempo: 120, beats: [0.75, 0.75, 1, 0.75, 0.75, 1] },
};

const ocarinaGame = {
    songs: [],
    selectedSong: null,
    mode: 'practice',
    progress: 0,
    mistakes: 0,
    stage: 'ready',
    isPlaying: false,
    message: 'Elige una melodía para comenzar.',
    audioContext: null,
    breathBuffer: null,
    activeInputs: new Map(),
};

document.addEventListener('DOMContentLoaded', initOcarina);

function initOcarina() {
    document.querySelectorAll('.note-button').forEach(button => {
        button.addEventListener('pointerdown', event => {
            if (button.disabled) return;
            event.preventDefault();
            try {
                button.setPointerCapture(event.pointerId);
            } catch {}
            startPlayerNote(button.dataset.note, `pointer:${event.pointerId}`);
        });
        const releasePointer = event => releasePlayerNote(`pointer:${event.pointerId}`);
        button.addEventListener('pointerup', releasePointer);
        button.addEventListener('pointercancel', releasePointer);
        button.addEventListener('lostpointercapture', releasePointer);
    });
    document.querySelectorAll('.mode-button').forEach(button => {
        button.addEventListener('click', () => setOcarinaMode(button.dataset.mode));
    });
    document.getElementById('play-melody').addEventListener('click', () => playMelody(false));
    document.getElementById('start-challenge').addEventListener('click', () => playMelody(true));
    document.addEventListener('keydown', handleOcarinaKey);
    document.addEventListener('keyup', releaseOcarinaKey);
    window.addEventListener('blur', releaseAllPlayerNotes);
    document.addEventListener('visibilitychange', () => {
        if (document.hidden) releaseAllPlayerNotes();
    });

    loadOcarinaSongs();
    loadLeaderboard();
}

async function loadOcarinaSongs() {
    try {
        ocarinaGame.songs = await API.ocarina.getSongs();
        ocarinaGame.selectedSong = ocarinaGame.songs[0] || null;
        renderSongs();
        resetOcarinaRound('Elige práctica para descubrir las notas o inicia un reto.');
    } catch (error) {
        document.getElementById('song-list').textContent = 'No se pudieron cargar las melodías.';
        document.getElementById('selected-song-name').textContent = 'Sin conexión';
        showGameError('song-error', error.message);
    }
}

async function loadLeaderboard() {
    try {
        renderLeaderboard(await API.ocarina.getLeaderboard());
        document.getElementById('leaderboard-error').textContent = '';
    } catch (error) {
        document.getElementById('leaderboard-list').innerHTML = '<li class="empty-state">Marcador no disponible.</li>';
        showGameError('leaderboard-error', error.message);
    }
}

function renderSongs() {
    const list = document.getElementById('song-list');
    list.replaceChildren();

    ocarinaGame.songs.forEach((song, index) => {
        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'song-option';
        button.classList.toggle('selected', song.id === ocarinaGame.selectedSong?.id);
        button.disabled = ocarinaGame.isPlaying;

        const number = document.createElement('span');
        number.className = 'song-number';
        number.textContent = String(index + 1).padStart(2, '0');
        const details = document.createElement('span');
        details.className = 'song-details';
        const title = document.createElement('strong');
        title.textContent = song.nombre;
        const description = document.createElement('small');
        description.textContent = song.descripcion;
        details.append(title, description);
        const arrow = document.createElement('span');
        arrow.className = 'song-arrow';
        arrow.setAttribute('aria-hidden', 'true');
        arrow.textContent = '›';
        button.append(number, details, arrow);
        button.setAttribute('aria-pressed', String(song.id === ocarinaGame.selectedSong?.id));
        button.addEventListener('click', () => selectSong(song));
        list.appendChild(button);
    });
}

function selectSong(song) {
    if (ocarinaGame.isPlaying) return;
    ocarinaGame.selectedSong = song;
    renderSongs();
    resetOcarinaRound(ocarinaGame.mode === 'practice'
        ? 'Descubre la secuencia y tócala nota por nota.'
        : 'Pulsa «Iniciar reto» y escucha atentamente.');
}

function setOcarinaMode(mode) {
    if (ocarinaGame.isPlaying || !['practice', 'challenge'].includes(mode)) return;
    ocarinaGame.mode = mode;
    document.querySelectorAll('.mode-button').forEach(button => {
        const selected = button.dataset.mode === mode;
        button.classList.toggle('active', selected);
        button.setAttribute('aria-pressed', String(selected));
    });
    resetOcarinaRound(mode === 'practice'
        ? 'Descubre la secuencia y tócala nota por nota.'
        : 'Pulsa «Iniciar reto» y escucha atentamente.');
}

function resetOcarinaRound(message) {
    document.getElementById('sequence-display').classList.remove('song-complete');
    ocarinaGame.progress = 0;
    ocarinaGame.mistakes = 0;
    ocarinaGame.stage = 'ready';
    ocarinaGame.message = message;
    renderGame();
}

function renderGame() {
    const song = ocarinaGame.selectedSong;
    const sequence = getSelectedSequence();
    document.getElementById('selected-song-name').textContent = song?.nombre || 'Sin melodías';
    document.getElementById('game-message').textContent = ocarinaGame.message;
    document.getElementById('game-progress').textContent = ocarinaGame.mode === 'challenge'
        ? `${ocarinaGame.progress} / ${sequence.length} notas · ${ocarinaGame.mistakes} errores`
        : `${ocarinaGame.progress} / ${sequence.length} notas`;

    const display = document.getElementById('sequence-display');
    display.replaceChildren();
    sequence.forEach((note, index) => {
        const tile = document.createElement('span');
        tile.className = 'sequence-note';
        if (ocarinaGame.mode === 'practice' || index < ocarinaGame.progress) {
            const noteInfo = OCARINA_NOTES[note];
            const pitch = document.createElement('strong');
            pitch.className = 'sequence-pitch';
            pitch.textContent = noteInfo?.nombre || '•';
            const button = document.createElement('small');
            button.className = 'sequence-button';
            button.textContent = noteInfo ? `${noteInfo.simbolo} ${noteInfo.boton}` : '';
            tile.append(pitch, button);
            tile.setAttribute('aria-label', noteInfo ? `${noteInfo.nombre}, botón ${noteInfo.boton}` : 'Nota desconocida');
        } else {
            tile.textContent = '•';
            tile.classList.add('note-hidden');
            tile.setAttribute('aria-label', 'Nota por descubrir');
        }
        if (ocarinaGame.mode === 'practice' && index === ocarinaGame.progress && ocarinaGame.progress < sequence.length) {
            tile.classList.add('next-note');
        }
        display.appendChild(tile);
    });

    const practice = ocarinaGame.mode === 'practice';
    document.getElementById('play-melody').hidden = !practice;
    document.getElementById('start-challenge').hidden = practice;
    document.getElementById('start-challenge').disabled = ocarinaGame.isPlaying;
    document.getElementById('play-melody').disabled = ocarinaGame.isPlaying;
    document.querySelectorAll('.mode-button').forEach(button => button.disabled = ocarinaGame.isPlaying);
    document.querySelectorAll('.note-button').forEach(button => {
        button.disabled = !song || ocarinaGame.isPlaying || (ocarinaGame.mode === 'challenge' && ocarinaGame.stage !== 'playing');
    });
    renderSongs();
}

function getSelectedSequence() {
    if (!ocarinaGame.selectedSong?.secuencia) return [];
    return ocarinaGame.selectedSong.secuencia.split(',').map(note => note.trim()).filter(Boolean);
}

async function playMelody(challenge) {
    if (!ocarinaGame.selectedSong || ocarinaGame.isPlaying) return;
    if (challenge) {
        ocarinaGame.progress = 0;
        ocarinaGame.mistakes = 0;
        ocarinaGame.stage = 'preview';
    }
    ocarinaGame.isPlaying = true;
    ocarinaGame.message = challenge ? 'Escucha y memoriza la melodía…' : 'Así suena la melodía…';
    renderGame();

    const sequence = getSelectedSequence();
    await playMelodySequence(sequence);

    ocarinaGame.isPlaying = false;
    if (challenge) {
        ocarinaGame.stage = 'playing';
        ocarinaGame.message = '¡Tu turno! Repite la secuencia sin equivocarte.';
    } else {
        ocarinaGame.message = 'Ahora toca la melodía con los botones o el teclado.';
    }
    renderGame();
}

function startPlayerNote(note, source) {
    if (!OCARINA_NOTES[note] || ocarinaGame.isPlaying || !ocarinaGame.selectedSong
        || ocarinaGame.activeInputs.has(source)) return;
    if (ocarinaGame.mode === 'challenge' && ocarinaGame.stage !== 'playing') return;

    const input = { note, voice: null, released: false };
    ocarinaGame.activeInputs.set(source, input);
    playPlayerTone(note).then(voice => {
        if (!voice) return;
        input.voice = voice;
        if (input.released) releaseOcarinaVoice(voice);
    }).catch(() => {});
    flashNote(note);
    registerPlayerNote(note);
}

function registerPlayerNote(note) {
    const sequence = getSelectedSequence();
    if (ocarinaGame.progress === sequence.length) {
        ocarinaGame.progress = 0;
    }

    if (note === sequence[ocarinaGame.progress]) {
        ocarinaGame.progress++;
        if (ocarinaGame.progress === sequence.length) {
            completeSong();
        } else {
            ocarinaGame.message = '¡Nota correcta! Sigue la secuencia.';
        }
    } else if (ocarinaGame.mode === 'challenge') {
        ocarinaGame.mistakes++;
        ocarinaGame.progress = note === sequence[0] ? 1 : 0;
        ocarinaGame.message = 'Nota equivocada. La secuencia vuelve a empezar.';
    } else {
        ocarinaGame.progress = note === sequence[0] ? 1 : 0;
        ocarinaGame.message = 'Esa no era la siguiente nota. Inténtalo de nuevo.';
    }
    renderGame();
}

function completeSong() {
    const challenge = ocarinaGame.mode === 'challenge';
    const score = Math.max(0, 100 - ocarinaGame.mistakes * 10);
    ocarinaGame.stage = 'complete';
    ocarinaGame.isPlaying = true;
    ocarinaGame.message = challenge
        ? `¡Reto completado! Tu puntuación: ${score} puntos. Guardando…`
        : '¡Melodía completada! Escucha cómo suena la canción.';
    releaseAllPlayerNotes();
    document.getElementById('sequence-display').classList.add('song-complete');
    renderGame();

    if (challenge) saveChallengeScore(score);
    replayCompletedSong();
}

async function replayCompletedSong() {
    await delay(180);
    await playMelodySequence(getSelectedSequence());
    ocarinaGame.isPlaying = false;
    renderGame();
}

async function saveChallengeScore(score) {
    const songId = ocarinaGame.selectedSong.id;
    renderGame();

    try {
        const jugador = document.getElementById('player-name').value.trim();
        await API.ocarina.saveScore({ jugador, cancionId: songId, puntuacion: score });
        ocarinaGame.message = `¡Reto completado! ${score} puntos guardados en el marcador.`;
        await loadLeaderboard();
    } catch (error) {
        ocarinaGame.message = `Reto completado (${score} puntos), pero no se pudo guardar: ${error.message}`;
    }
    renderGame();
}

function handleOcarinaKey(event) {
    const panel = document.getElementById('ocarina');
    if (!panel.classList.contains('active')) return;
    if (event.target instanceof HTMLElement && (event.target.isContentEditable || ['INPUT', 'TEXTAREA', 'SELECT'].includes(event.target.tagName))) return;
    const note = OCARINA_KEYS[event.code];
    if (!note) return;
    event.preventDefault();
    startPlayerNote(note, `key:${event.code}`);
}

function releaseOcarinaKey(event) {
    if (OCARINA_KEYS[event.code]) releasePlayerNote(`key:${event.code}`);
}

function releasePlayerNote(source) {
    const input = ocarinaGame.activeInputs.get(source);
    if (!input) return;
    ocarinaGame.activeInputs.delete(source);
    input.released = true;
    if (input.voice) releaseOcarinaVoice(input.voice);
    if (![...ocarinaGame.activeInputs.values()].some(active => active.note === input.note)) {
        clearNoteFlash(input.note);
    }
}

function releaseAllPlayerNotes() {
    [...ocarinaGame.activeInputs.keys()].forEach(releasePlayerNote);
}

async function playPlayerTone(note) {
    const context = await resumeAudioContext();
    return context ? createOcarinaVoice(context, note) : null;
}

async function resumeAudioContext() {
    const AudioContext = window.AudioContext || window.webkitAudioContext;
    if (!AudioContext) return null;

    try {
        if (!ocarinaGame.audioContext) {
            ocarinaGame.audioContext = new AudioContext();
        }
        const context = ocarinaGame.audioContext;
        if (context.state === 'suspended') await context.resume();
        return context;
    } catch (error) {
        return null;
    }
}

function createOcarinaVoice(context, note, startAt = context.currentTime) {
    const noteInfo = OCARINA_NOTES[note];
    if (!noteInfo) return null;
    const oscillator = context.createOscillator();
    const overtone = context.createOscillator();
    const overtoneLevel = context.createGain();
    const filter = context.createBiquadFilter();
    const volume = context.createGain();
    const vibrato = context.createOscillator();
    const vibratoDepth = context.createGain();
    const overtoneVibratoDepth = context.createGain();
    const breath = context.createBufferSource();
    const breathFilter = context.createBiquadFilter();
    const breathLevel = context.createGain();

    oscillator.type = 'sine';
    oscillator.frequency.setValueAtTime(noteInfo.frecuencia, startAt);
    overtone.type = 'sine';
    overtone.frequency.setValueAtTime(noteInfo.frecuencia * 2, startAt);
    overtoneLevel.gain.setValueAtTime(0.018, startAt);
    filter.type = 'lowpass';
    filter.frequency.setValueAtTime(2600, startAt);
    filter.Q.setValueAtTime(0.55, startAt);
    vibrato.type = 'sine';
    vibrato.frequency.setValueAtTime(5.2, startAt);
    vibratoDepth.gain.setValueAtTime(0, startAt);
    vibratoDepth.gain.linearRampToValueAtTime(1.35, startAt + 0.65);
    overtoneVibratoDepth.gain.setValueAtTime(0, startAt);
    overtoneVibratoDepth.gain.linearRampToValueAtTime(2.7, startAt + 0.65);
    volume.gain.setValueAtTime(0.0001, startAt);
    volume.gain.exponentialRampToValueAtTime(0.15, startAt + 0.045);

    if (!ocarinaGame.breathBuffer) {
        ocarinaGame.breathBuffer = createBreathBuffer(context);
    }
    breath.buffer = ocarinaGame.breathBuffer;
    breath.loop = true;
    breathFilter.type = 'bandpass';
    breathFilter.frequency.setValueAtTime(1800, startAt);
    breathFilter.Q.setValueAtTime(0.65, startAt);
    breathLevel.gain.setValueAtTime(0.0001, startAt);
    breathLevel.gain.exponentialRampToValueAtTime(0.0035, startAt + 0.055);

    vibrato.connect(vibratoDepth);
    vibratoDepth.connect(oscillator.frequency);
    vibratoDepth.connect(overtoneVibratoDepth);
    overtoneVibratoDepth.connect(overtone.frequency);
    oscillator.connect(filter);
    overtone.connect(overtoneLevel);
    overtoneLevel.connect(filter);
    filter.connect(volume);
    breath.connect(breathFilter);
    breathFilter.connect(breathLevel);
    breathLevel.connect(volume);
    volume.connect(context.destination);
    oscillator.start(startAt);
    overtone.start(startAt);
    vibrato.start(startAt);
    breath.start(startAt);

    return { context, startedAt: startAt, oscillator, overtone, vibrato, breath, volume, breathLevel, stopped: false };
}

function createBreathBuffer(context) {
    const buffer = context.createBuffer(1, context.sampleRate, context.sampleRate);
    const samples = buffer.getChannelData(0);
    for (let index = 0; index < samples.length; index++) {
        samples[index] = (Math.random() * 2 - 1) * 0.35;
    }
    return buffer;
}

function releaseOcarinaVoice(voice, releaseAt = voice.context.currentTime, releaseSeconds = 0.13) {
    if (voice.stopped) return;
    voice.stopped = true;
    const releaseTime = Math.max(releaseAt, voice.startedAt + 0.045);
    const endTime = releaseTime + releaseSeconds;
    [voice.volume.gain, voice.breathLevel.gain].forEach((gain, index) => {
        gain.cancelScheduledValues(releaseTime);
        gain.setValueAtTime(index === 0 ? 0.15 : 0.0035, releaseTime);
        gain.linearRampToValueAtTime(0.0001, endTime);
    });
    [voice.oscillator, voice.overtone, voice.vibrato, voice.breath].forEach(source => source.stop(endTime + 0.02));
}

async function playMelodySequence(sequence) {
    const context = await resumeAudioContext();
    const rhythm = MELODY_RHYTHMS[ocarinaGame.selectedSong?.nombre] || { tempo: 100, beats: [] };
    const beatSeconds = 60 / rhythm.tempo;
    const startAt = context ? context.currentTime + 0.06 : 0;
    let elapsed = 0;

    sequence.forEach((note, index) => {
        const beatLength = (rhythm.beats[index] || 1) * beatSeconds;
        const duration = beatLength * 0.88;
        if (context) {
            const voice = createOcarinaVoice(context, note, startAt + elapsed);
            if (voice) releaseOcarinaVoice(voice, startAt + elapsed + duration);
        }
        window.setTimeout(() => flashNote(note, duration * 1000), elapsed * 1000);
        elapsed += beatLength;
    });
    await delay(elapsed * 1000 + (context ? 80 : 0));
}

function flashNote(note, duration = 0) {
    const button = document.querySelector(`.note-button[data-note="${note}"]`);
    if (!button) return;
    const noteInfo = OCARINA_NOTES[note];
    document.getElementById('last-played-note').textContent =
        `Última nota: ${noteInfo.nombre} · botón ${noteInfo.boton} (${noteInfo.simbolo})`;
    if (button._flashTimeout) window.clearTimeout(button._flashTimeout);
    button.classList.add('playing');
    if (duration > 0) {
        button._flashTimeout = window.setTimeout(() => button.classList.remove('playing'), duration);
    }
}

function clearNoteFlash(note) {
    const button = document.querySelector(`.note-button[data-note="${note}"]`);
    if (!button) return;
    if (button._flashTimeout) window.clearTimeout(button._flashTimeout);
    button.classList.remove('playing');
}

function renderLeaderboard(scores) {
    const list = document.getElementById('leaderboard-list');
    list.replaceChildren();
    if (!scores.length) {
        const empty = document.createElement('li');
        empty.className = 'empty-state';
        empty.textContent = 'Aún no hay puntuaciones. ¡Sé el primero!';
        list.appendChild(empty);
        return;
    }

    scores.forEach((score, index) => {
        const item = document.createElement('li');
        item.className = 'leaderboard-entry';
        const rank = document.createElement('span');
        rank.className = 'leaderboard-rank';
        rank.textContent = String(index + 1).padStart(2, '0');
        const details = document.createElement('span');
        details.className = 'leaderboard-details';
        const name = document.createElement('strong');
        name.textContent = score.jugador;
        const song = document.createElement('small');
        song.textContent = score.cancion;
        details.append(name, song);
        const points = document.createElement('strong');
        points.className = 'leaderboard-points';
        points.textContent = `${score.puntuacion}`;
        item.append(rank, details, points);
        list.appendChild(item);
    });
}

function showGameError(elementId, message) {
    document.getElementById(elementId).textContent = message;
}

function delay(milliseconds) {
    return new Promise(resolve => window.setTimeout(resolve, milliseconds));
}