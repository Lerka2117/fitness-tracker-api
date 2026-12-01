const state = {
  token: localStorage.getItem('fittrack.token'),
  refreshToken: localStorage.getItem('fittrack.refresh'),
  register: false,
  workouts: [],
  api: localStorage.getItem('fittrack.api') || location.origin,
};
const $ = id => document.getElementById(id);
const today = new Date();
$('todayLabel').textContent = today.toLocaleDateString('ru-RU', { day: 'numeric', month: 'short' });

function clearSession() {
  state.token = null;
  state.refreshToken = null;
  localStorage.removeItem('fittrack.token');
  localStorage.removeItem('fittrack.refresh');
  localStorage.removeItem('fittrack.profile');
  authScreen();
}

async function api(path, options = {}) {
  const headers = { ...(options.headers || {}) };
  if (state.token) headers.Authorization = `Bearer ${state.token}`;
  if (options.body && !(options.body instanceof FormData)) headers['Content-Type'] = 'application/json';
  let response = await fetch(`${state.api}${path}`, { ...options, headers });

  if (response.status === 401 && state.refreshToken && path !== '/refresh') {
    try {
      const renewed = await fetch(`${state.api}/refresh`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ refreshToken: state.refreshToken }),
      });
      if (!renewed.ok) throw new Error('Не удалось обновить сессию');
      const data = await renewed.json();
      state.token = data.accessToken || data.token;
      if (!state.token) throw new Error('Сервер не вернул access token');
      localStorage.setItem('fittrack.token', state.token);
      headers.Authorization = `Bearer ${state.token}`;
      response = await fetch(`${state.api}${path}`, { ...options, headers });
    } catch (error) {
      clearSession();
      throw error;
    }
  }

  if (!response.ok) {
    let message = `Ошибка ${response.status}`;
    try {
      const data = await response.json();
      message = data.message || data.error || message;
    } catch { /* Response has no JSON body. */ }
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
}

function authScreen() {
  $('authView').classList.toggle('hidden', !!state.token);
  $('mainView').classList.toggle('hidden', !state.token);
  $('bottomNav').classList.toggle('hidden', !state.token);
  if (state.token) {
    loadWorkouts();
    loadProfile();
  }
}

function showAuthError(message) { $('authError').textContent = message; }
$('authToggle').onclick = () => {
  state.register = !state.register;
  $('authTitle').textContent = state.register ? 'Создай свой аккаунт' : 'С возвращением';
  $('usernameLabel').classList.toggle('hidden', !state.register);
  $('username').required = state.register;
  $('authSubmit').innerHTML = state.register ? 'Зарегистрироваться <span>→</span>' : 'Войти <span>→</span>';
  $('authToggle').textContent = state.register ? 'Уже есть аккаунт? Войти' : 'Новый пользователь? Создать аккаунт';
};
$('authForm').onsubmit = async event => {
  event.preventDefault();
  showAuthError('');
  $('authSubmit').disabled = true;
  try {
    const body = { email: $('email').value, password: $('password').value };
    if (state.register) body.username = $('username').value;
    const data = await api(state.register ? '/registration' : '/sign-in', {
      method: 'POST', body: JSON.stringify(body),
    });
    state.token = data.token;
    state.refreshToken = data.refreshToken;
    localStorage.setItem('fittrack.token', state.token);
    localStorage.setItem('fittrack.refresh', state.refreshToken || '');
    authScreen();
  } catch (error) {
    showAuthError(error.message);
  } finally {
    $('authSubmit').disabled = false;
  }
};

async function loadProfile() {
  try {
    const profile = await api('/profile');
    $('profileName').textContent = profile.username || 'Пользователь';
    $('profileEmail').textContent = profile.email || '';
    $('profileError').textContent = '';
  } catch (error) {
    $('profileName').textContent = 'Не удалось загрузить профиль';
    $('profileEmail').textContent = '';
    $('profileError').textContent = error.message;
  }
}

async function loadWorkouts() {
  try {
    const data = await api('/workouts?page=0&size=100&sortBy=date&sortDir=DESC');
    state.workouts = data.content || [];
    renderWorkouts();
  } catch (error) {
    $('workoutList').innerHTML = `<div class="empty-state"><span>↻</span><p>${escapeHtml(error.message)}<br>Проверь адрес сервера в настройках.</p></div>`;
  }
}

function renderWorkouts() {
  const workouts = state.workouts;
  const startOfWeek = new Date();
  startOfWeek.setHours(0, 0, 0, 0);
  startOfWeek.setDate(startOfWeek.getDate() - 6);
  const recent = workouts.filter(workout => new Date(`${workout.date}T00:00:00`) >= startOfWeek);
  $('weekCount').textContent = recent.length;
  $('weekMinutes').textContent = recent.reduce((sum, workout) => sum + (workout.durationMinutes || 0), 0);
  if (!workouts.length) {
    $('workoutList').innerHTML = '<div class="empty-state"><span>✳</span><p>Пока нет тренировок — добавь первую!</p></div>';
    return;
  }
  const icons = { CARDIO: '↗', STRENGTH: '✦', YOGA: '☯' };
  $('workoutList').innerHTML = workouts.map(workout => `
    <article class="workout-item">
      <div class="workout-symbol">${icons[workout.type] || '✳'}</div>
      <div class="workout-info"><strong>${escapeHtml(workout.title)}</strong>
        <span>${new Date(`${workout.date}T00:00:00`).toLocaleDateString('ru-RU', { day: 'numeric', month: 'short' })} · ${typeRu(workout.type)}</span>
      </div>
      <span class="workout-duration">${workout.durationMinutes} мин</span>
      <button class="delete-workout" data-workout-id="${Number(workout.id)}" aria-label="Удалить тренировку ${escapeHtml(workout.title)}" title="Удалить">
        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 7h16M10 11v6m4-6v6M6 7l1 14h10l1-14M9 7V4h6v3"/></svg>
      </button>
    </article>`).join('');
}

function typeRu(type) { return ({ CARDIO: 'Кардио', STRENGTH: 'Силовая', YOGA: 'Йога' })[type] || type; }
function escapeHtml(value = '') {
  return String(value).replace(/[&<>"']/g, char => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;',
  })[char]);
}

$('workoutList').addEventListener('click', async event => {
  const button = event.target.closest('.delete-workout');
  if (!button) return;
  const id = button.dataset.workoutId;
  if (!id || !confirm('Удалить эту тренировку? Это действие нельзя отменить.')) return;
  button.disabled = true;
  try {
    await api(`/workouts/${encodeURIComponent(id)}`, { method: 'DELETE' });
    state.workouts = state.workouts.filter(workout => String(workout.id) !== id);
    renderWorkouts();
  } catch (error) {
    button.disabled = false;
    alert(`Не удалось удалить тренировку: ${error.message}`);
  }
});

$('addWorkout').onclick = () => $('workoutDialog').showModal();
$('workoutForm').onsubmit = async event => {
  event.preventDefault();
  try {
    await api('/workouts', {
      method: 'POST',
      body: JSON.stringify({
        title: $('workoutName').value,
        type: $('workoutType').value,
        date: new Date().toISOString().slice(0, 10),
        durationMinutes: +$('workoutDuration').value,
        caloriesBurned: $('workoutCalories').value ? +$('workoutCalories').value : null,
        notes: $('workoutNotes').value,
      }),
    });
    $('workoutDialog').close();
    event.target.reset();
    $('workoutDuration').value = 45;
    await loadWorkouts();
  } catch (error) { alert(error.message); }
};

function addMessage(text, sender) {
  const message = document.createElement('div');
  message.className = `bubble ${sender}-bubble`;
  message.textContent = text;
  $('chatMessages').append(message);
  $('chatMessages').scrollTop = $('chatMessages').scrollHeight;
  return message;
}

function sendChat(text) {
  if (!text.trim()) return;
  addMessage(text, 'user');
  const pending = addMessage('Подбираю ответ…', 'coach');
  const isPlan = /составь план|создай план|программа на неделю/i.test(text);
  const profile = {
    goal: $('profileGoal').value,
    experienceLevel: $('profileLevel').value,
    equipment: $('profileEquipment').value,
    injuries: $('profileInjuries').value,
  };
  localStorage.setItem('fittrack.profile', JSON.stringify(profile));
  api(isPlan ? '/ai/plan' : '/ai/chat', {
    method: 'POST', body: JSON.stringify({ message: text, ...profile }),
  }).then(data => {
    pending.textContent = data.reply || data.message || 'Сервис не вернул ответ.';
  }).catch(error => {
    pending.textContent = error.message;
  });
}

const savedProfile = JSON.parse(localStorage.getItem('fittrack.profile') || '{}');
if (savedProfile.goal) $('profileGoal').value = savedProfile.goal;
if (savedProfile.experienceLevel) $('profileLevel').value = savedProfile.experienceLevel;
$('profileEquipment').value = savedProfile.equipment || '';
$('profileInjuries').value = savedProfile.injuries || '';
$('openCoach').onclick = () => $('coachDialog').showModal();
$('closeCoach').onclick = () => $('coachDialog').close();
$('chatForm').onsubmit = event => {
  event.preventDefault();
  const text = $('chatInput').value.trim();
  $('chatInput').value = '';
  sendChat(text);
};
document.querySelectorAll('[data-prompt]').forEach(button => {
  button.onclick = () => sendChat(button.dataset.prompt);
});

document.querySelectorAll('.nav-item').forEach(button => {
  button.onclick = () => {
    document.querySelectorAll('.nav-item').forEach(item => item.classList.remove('selected'));
    button.classList.add('selected');
    if (button.dataset.go === 'coach') $('coachDialog').showModal();
    else if (button.dataset.go === 'profile') openSettings();
    else if (button.dataset.go === 'workouts') $('addWorkout').scrollIntoView({ behavior: 'smooth', block: 'center' });
    else window.scrollTo({ top: 0, behavior: 'smooth' });
  };
});

function openSettings() {
  $('settingsDialog').showModal();
  if (state.token) loadProfile();
}
$('profileButton').onclick = openSettings;
$('apiBaseInput').value = state.api;
$('saveSettings').onclick = () => {
  const value = $('apiBaseInput').value.trim().replace(/\/$/, '');
  if (value) {
    state.api = value;
    localStorage.setItem('fittrack.api', value);
  }
};

async function logout() {
  try {
    if (state.token) await api('/logout', { method: 'POST' });
  } catch (error) {
    console.warn('Server logout failed; clearing the local session.', error);
  } finally {
    clearSession();
  }
}
$('logoutButton').onclick = async event => {
  event.preventDefault();
  await logout();
  $('settingsDialog').close();
};

if ('serviceWorker' in navigator) navigator.serviceWorker.register('./sw.js').catch(() => {});
authScreen();
