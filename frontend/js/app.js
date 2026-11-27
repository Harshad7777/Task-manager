const API_TASKS = '/api/tasks';
const API_AUTH = '/api/auth';
const TOKEN_KEY = 'taskflow_token';
const USER_KEY = 'taskflow_user';

const state = {
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: JSON.parse(localStorage.getItem(USER_KEY) || 'null'),
  tasks: [],
  page: 1,
  limit: 8,
  totalPages: 1,
  status: '',
  priority: '',
  search: '',
  sortBy: 'created_at',
  sortOrder: 'desc',
  deleteTargetId: null,
  detailTask: null,
};

// DOM elements
const els = {
  authScreen: document.getElementById('auth-screen'),
  appShell: document.getElementById('app-shell'),
  tabLogin: document.getElementById('tab-login'),
  tabRegister: document.getElementById('tab-register'),
  loginForm: document.getElementById('login-form'),
  loginEmail: document.getElementById('login-email'),
  loginPassword: document.getElementById('login-password'),
  errLoginEmail: document.getElementById('err-login-email'),
  errLoginPassword: document.getElementById('err-login-password'),
  loginGeneralError: document.getElementById('login-general-error'),
  btnLoginSubmit: document.getElementById('btn-login-submit'),

  registerForm: document.getElementById('register-form'),
  regName: document.getElementById('reg-name'),
  regEmail: document.getElementById('reg-email'),
  regPassword: document.getElementById('reg-password'),
  regConfirm: document.getElementById('reg-confirm'),
  errRegName: document.getElementById('err-reg-name'),
  errRegEmail: document.getElementById('err-reg-email'),
  errRegPassword: document.getElementById('err-reg-password'),
  errRegConfirm: document.getElementById('err-reg-confirm'),
  regGeneralError: document.getElementById('reg-general-error'),
  btnRegSubmit: document.getElementById('btn-reg-submit'),

  userDisplay: document.getElementById('user-display'),
  btnLogout: document.getElementById('btn-logout'),

  taskList: document.getElementById('task-list'),
  loadingState: document.getElementById('loading-state'),
  errorState: document.getElementById('error-state'),
  errorMessage: document.getElementById('error-message'),
  emptyState: document.getElementById('empty-state'),
  pagination: document.getElementById('pagination'),
  paginationInfo: document.getElementById('pagination-info'),
  btnPrevPage: document.getElementById('btn-prev-page'),
  btnNextPage: document.getElementById('btn-next-page'),

  statTotal: document.getElementById('stat-total'),
  statTodo: document.getElementById('stat-todo'),
  statProgress: document.getElementById('stat-progress'),
  statDone: document.getElementById('stat-done'),
  statOverdue: document.getElementById('stat-overdue'),

  searchInput: document.getElementById('search-input'),
  filterStatus: document.getElementById('filter-status'),
  filterPriority: document.getElementById('filter-priority'),
  sortBy: document.getElementById('sort-by'),
  sortOrder: document.getElementById('sort-order'),
  btnResetFilters: document.getElementById('btn-reset-filters'),

  btnNewTask: document.getElementById('btn-new-task'),
  btnEmptyCreate: document.getElementById('btn-empty-create'),
  btnRetry: document.getElementById('btn-retry'),

  taskModal: document.getElementById('task-modal'),
  taskModalTitle: document.getElementById('task-modal-title'),
  taskForm: document.getElementById('task-form'),
  taskId: document.getElementById('task-id'),
  taskTitle: document.getElementById('task-title'),
  taskDescription: document.getElementById('task-description'),
  taskStatus: document.getElementById('task-status'),
  taskPriority: document.getElementById('task-priority'),
  taskDueDate: document.getElementById('task-due-date'),
  errTitle: document.getElementById('err-title'),
  errDescription: document.getElementById('err-description'),
  errStatus: document.getElementById('err-status'),
  errPriority: document.getElementById('err-priority'),
  errDueDate: document.getElementById('err-due-date'),
  formGeneralError: document.getElementById('form-general-error'),
  btnSaveTask: document.getElementById('btn-save-task'),
  btnCancelTask: document.getElementById('btn-cancel-task'),
  btnCloseTaskModal: document.getElementById('btn-close-task-modal'),

  detailModal: document.getElementById('detail-modal'),
  detailTitle: document.getElementById('detail-title'),
  detailBadges: document.getElementById('detail-badges'),
  detailDescription: document.getElementById('detail-description'),
  detailDueDate: document.getElementById('detail-due-date'),
  detailCreatedAt: document.getElementById('detail-created-at'),
  detailUpdatedAt: document.getElementById('detail-updated-at'),
  btnDetailEdit: document.getElementById('btn-detail-edit'),
  btnDetailClose: document.getElementById('btn-detail-close'),
  btnCloseDetailModal: document.getElementById('btn-close-detail-modal'),

  deleteModal: document.getElementById('delete-modal'),
  deleteTaskName: document.getElementById('delete-task-name'),
  btnCancelDelete: document.getElementById('btn-cancel-delete'),
  btnCloseDeleteModal: document.getElementById('btn-close-delete-modal'),
  btnConfirmDelete: document.getElementById('btn-confirm-delete'),

  toastContainer: document.getElementById('toast-container'),
};

function showToast(message, type = 'success') {
  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;
  toast.textContent = message;
  els.toastContainer.appendChild(toast);
  setTimeout(() => toast.remove(), 3500);
}

function setSession(token, user) {
  state.token = token;
  state.user = user;
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

function clearSession() {
  state.token = '';
  state.user = null;
  state.tasks = [];
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

function showAuthScreen(mode = 'login') {
  els.appShell.classList.add('hidden');
  els.authScreen.classList.remove('hidden');
  switchAuthTab(mode);
}

function showAppShell() {
  els.authScreen.classList.add('hidden');
  els.appShell.classList.remove('hidden');
  els.userDisplay.textContent = state.user ? state.user.name : '';
  loadTasks();
}

function switchAuthTab(mode) {
  clearAuthErrors();
  if (mode === 'register') {
    els.tabRegister.classList.add('active');
    els.tabRegister.setAttribute('aria-selected', 'true');
    els.tabLogin.classList.remove('active');
    els.tabLogin.setAttribute('aria-selected', 'false');
    els.loginForm.classList.add('hidden');
    els.registerForm.classList.remove('hidden');
    els.regName.focus();
  } else {
    els.tabLogin.classList.add('active');
    els.tabLogin.setAttribute('aria-selected', 'true');
    els.tabRegister.classList.remove('active');
    els.tabRegister.setAttribute('aria-selected', 'false');
    els.registerForm.classList.add('hidden');
    els.loginForm.classList.remove('hidden');
    els.loginEmail.focus();
  }
}

function clearAuthErrors() {
  els.errLoginEmail.textContent = '';
  els.errLoginPassword.textContent = '';
  els.loginGeneralError.textContent = '';
  els.loginGeneralError.classList.add('hidden');

  els.errRegName.textContent = '';
  els.errRegEmail.textContent = '';
  els.errRegPassword.textContent = '';
  els.errRegConfirm.textContent = '';
  els.regGeneralError.textContent = '';
  els.regGeneralError.classList.add('hidden');
}

function formatStatusLabel(status) {
  if (status === 'in_progress') return 'In Progress';
  if (status === 'done') return 'Done';
  return 'To Do';
}

function formatPriorityLabel(priority) {
  if (priority === 'high') return 'High';
  if (priority === 'low') return 'Low';
  return 'Medium';
}

function isOverdue(task) {
  if (!task.due_date || task.status === 'done') return false;
  const today = new Date().toISOString().slice(0, 10);
  return task.due_date < today;
}

async function apiRequest(url, options = {}, requiresAuth = true) {
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  if (requiresAuth && state.token) {
    headers.Authorization = `Bearer ${state.token}`;
  }

  const res = await fetch(url, { ...options, headers });
  const data = await res.json().catch(() => null);

  if (res.status === 401 && requiresAuth) {
    clearSession();
    showAuthScreen('login');
    showToast('Session expired. Please sign in again.', 'error');
    throw new Error('Authentication required');
  }

  if (!res.ok) {
    const err = new Error(data?.error?.message || `Request failed (${res.status})`);
    err.status = res.status;
    err.details = data?.error?.details || null;
    throw err;
  }
  return data;
}

// Auth handlers
els.tabLogin.addEventListener('click', () => switchAuthTab('login'));
els.tabRegister.addEventListener('click', () => switchAuthTab('register'));

els.loginForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  clearAuthErrors();

  const email = els.loginEmail.value.trim();
  const password = els.loginPassword.value;

  let valid = true;
  if (!email || !email.includes('@')) {
    els.errLoginEmail.textContent = 'Please enter a valid email address.';
    valid = false;
  }
  if (!password) {
    els.errLoginPassword.textContent = 'Password is required.';
    valid = false;
  }
  if (!valid) return;

  els.btnLoginSubmit.disabled = true;
  els.btnLoginSubmit.textContent = 'Signing in...';

  try {
    const data = await apiRequest(
      `${API_AUTH}/login`,
      { method: 'POST', body: JSON.stringify({ email, password }) },
      false
    );
    setSession(data.token, data.user);
    els.loginForm.reset();
    showToast(`Welcome back, ${data.user.name}!`);
    showAppShell();
  } catch (err) {
    if (err.details) {
      if (err.details.email) els.errLoginEmail.textContent = err.details.email.join(', ');
      if (err.details.password) els.errLoginPassword.textContent = err.details.password.join(', ');
    } else {
      els.loginGeneralError.textContent = err.message;
      els.loginGeneralError.classList.remove('hidden');
    }
  } finally {
    els.btnLoginSubmit.disabled = false;
    els.btnLoginSubmit.textContent = 'Sign In';
  }
});

els.registerForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  clearAuthErrors();

  const name = els.regName.value.trim();
  const email = els.regEmail.value.trim();
  const password = els.regPassword.value;
  const confirm = els.regConfirm.value;

  let valid = true;
  if (name.length < 2) {
    els.errRegName.textContent = 'Name must be at least 2 characters.';
    valid = false;
  }
  if (!email || !email.includes('@')) {
    els.errRegEmail.textContent = 'Please enter a valid email address.';
    valid = false;
  }
  if (password.length < 6) {
    els.errRegPassword.textContent = 'Password must be at least 6 characters.';
    valid = false;
  }
  if (password !== confirm) {
    els.errRegConfirm.textContent = 'Passwords do not match.';
    valid = false;
  }
  if (!valid) return;

  els.btnRegSubmit.disabled = true;
  els.btnRegSubmit.textContent = 'Creating account...';

  try {
    const data = await apiRequest(
      `${API_AUTH}/register`,
      { method: 'POST', body: JSON.stringify({ name, email, password }) },
      false
    );
    setSession(data.token, data.user);
    els.registerForm.reset();
    showToast(`Account created! Welcome, ${data.user.name}.`);
    showAppShell();
  } catch (err) {
    if (err.details) {
      if (err.details.name) els.errRegName.textContent = err.details.name.join(', ');
      if (err.details.email) els.errRegEmail.textContent = err.details.email.join(', ');
      if (err.details.password) els.errRegPassword.textContent = err.details.password.join(', ');
    } else {
      els.regGeneralError.textContent = err.message;
      els.regGeneralError.classList.remove('hidden');
    }
  } finally {
    els.btnRegSubmit.disabled = false;
    els.btnRegSubmit.textContent = 'Create Account';
  }
});

els.btnLogout.addEventListener('click', () => {
  clearSession();
  showToast('Signed out');
  showAuthScreen('login');
});

// Task CRUD
async function loadTasks() {
  els.loadingState.classList.remove('hidden');
  els.errorState.classList.add('hidden');
  els.emptyState.classList.add('hidden');
  els.taskList.innerHTML = '';
  els.pagination.classList.add('hidden');

  const params = new URLSearchParams();
  if (state.status) params.set('status', state.status);
  if (state.priority) params.set('priority', state.priority);
  if (state.search.trim()) params.set('search', state.search.trim());
  params.set('sortBy', state.sortBy);
  params.set('sortOrder', state.sortOrder);
  params.set('page', String(state.page));
  params.set('limit', String(state.limit));

  try {
    const data = await apiRequest(`${API_TASKS}?${params.toString()}`);
    state.tasks = data.tasks || [];
    state.totalPages = data.pagination?.totalPages || 1;
    state.page = data.pagination?.page || 1;

    renderSummary(data.summary);
    renderTasks();
    renderPagination(data.pagination);
  } catch (err) {
    if (err.message !== 'Authentication required') {
      els.errorMessage.textContent = err.message || 'Failed to load tasks.';
      els.errorState.classList.remove('hidden');
    }
  } finally {
    els.loadingState.classList.add('hidden');
  }
}

function renderSummary(summary) {
  if (!summary) return;
  els.statTotal.textContent = summary.total ?? 0;
  els.statTodo.textContent = summary.todo ?? 0;
  els.statProgress.textContent = summary.in_progress ?? 0;
  els.statDone.textContent = summary.done ?? 0;
  els.statOverdue.textContent = summary.overdue ?? 0;
}

function renderTasks() {
  els.taskList.innerHTML = '';
  if (state.tasks.length === 0) {
    els.emptyState.classList.remove('hidden');
    return;
  }

  for (const task of state.tasks) {
    const card = document.createElement('article');
    card.className = `task-card ${task.status === 'done' ? 'is-done' : ''}`;

    const overdue = isOverdue(task);

    const main = document.createElement('div');
    main.className = 'task-main';

    const headerLine = document.createElement('div');
    headerLine.className = 'task-header-line';

    const titleEl = document.createElement('h3');
    titleEl.className = 'task-title';
    titleEl.textContent = task.title;
    titleEl.addEventListener('click', () => openDetailModal(task));

    const statusBadge = document.createElement('span');
    statusBadge.className = `badge badge-status-${task.status}`;
    statusBadge.textContent = formatStatusLabel(task.status);

    const priorityBadge = document.createElement('span');
    priorityBadge.className = `badge badge-priority-${task.priority}`;
    priorityBadge.textContent = formatPriorityLabel(task.priority);

    headerLine.append(titleEl, statusBadge, priorityBadge);
    main.appendChild(headerLine);

    if (task.description) {
      const descEl = document.createElement('p');
      descEl.className = 'task-desc';
      descEl.textContent = task.description;
      main.appendChild(descEl);
    }

    const meta = document.createElement('div');
    meta.className = 'task-meta';
    const dueSpan = document.createElement('span');
    dueSpan.className = overdue ? 'due-overdue' : '';
    dueSpan.textContent = `Due: ${task.due_date}${overdue ? ' (Overdue)' : ''}`;
    meta.appendChild(dueSpan);
    main.appendChild(meta);

    const actions = document.createElement('div');
    actions.className = 'task-actions';

    const quickStatus = document.createElement('select');
    quickStatus.className = 'status-select-inline';
    quickStatus.setAttribute('aria-label', `Change status for ${task.title}`);
    ['todo', 'in_progress', 'done'].forEach((val) => {
      const opt = document.createElement('option');
      opt.value = val;
      opt.textContent = formatStatusLabel(val);
      if (task.status === val) opt.selected = true;
      quickStatus.appendChild(opt);
    });
    quickStatus.addEventListener('change', async (e) => {
      try {
        await apiRequest(`${API_TASKS}/${task.id}`, {
          method: 'PATCH',
          body: JSON.stringify({ status: e.target.value }),
        });
        showToast('Task status updated');
        loadTasks();
      } catch (err) {
        showToast(err.message, 'error');
        loadTasks();
      }
    });

    const editBtn = document.createElement('button');
    editBtn.type = 'button';
    editBtn.className = 'btn btn-secondary btn-sm';
    editBtn.textContent = 'Edit';
    editBtn.addEventListener('click', () => openTaskModal(task));

    const deleteBtn = document.createElement('button');
    deleteBtn.type = 'button';
    deleteBtn.className = 'btn btn-danger btn-sm';
    deleteBtn.textContent = 'Delete';
    deleteBtn.addEventListener('click', () => openDeleteModal(task));

    actions.append(quickStatus, editBtn, deleteBtn);
    card.append(main, actions);
    els.taskList.appendChild(card);
  }
}

function renderPagination(pagination) {
  if (!pagination || pagination.totalPages <= 1) {
    els.pagination.classList.add('hidden');
    return;
  }
  els.pagination.classList.remove('hidden');
  els.paginationInfo.textContent = `Page ${pagination.page} of ${pagination.totalPages} (${pagination.total} tasks)`;
  els.btnPrevPage.disabled = pagination.page <= 1;
  els.btnNextPage.disabled = pagination.page >= pagination.totalPages;
}

function clearFormErrors() {
  els.errTitle.textContent = '';
  els.errDescription.textContent = '';
  els.errStatus.textContent = '';
  els.errPriority.textContent = '';
  els.errDueDate.textContent = '';
  els.formGeneralError.textContent = '';
  els.formGeneralError.classList.add('hidden');
}

function openTaskModal(task = null) {
  clearFormErrors();
  if (task) {
    els.taskModalTitle.textContent = 'Edit Task';
    els.taskId.value = task.id;
    els.taskTitle.value = task.title;
    els.taskDescription.value = task.description || '';
    els.taskStatus.value = task.status;
    els.taskPriority.value = task.priority;
    els.taskDueDate.value = task.due_date;
  } else {
    els.taskModalTitle.textContent = 'New Task';
    els.taskId.value = '';
    els.taskForm.reset();
    els.taskStatus.value = 'todo';
    els.taskPriority.value = 'medium';
    els.taskDueDate.value = new Date().toISOString().slice(0, 10);
  }
  els.taskModal.classList.remove('hidden');
  els.taskTitle.focus();
}

function closeTaskModal() {
  els.taskModal.classList.add('hidden');
}

function openDetailModal(task) {
  state.detailTask = task;
  els.detailTitle.textContent = task.title;
  els.detailDescription.textContent = task.description || 'No description provided.';
  els.detailDueDate.textContent = task.due_date;
  els.detailCreatedAt.textContent = task.created_at ? task.created_at.replace('T', ' ').replace('Z', '') : '-';
  els.detailUpdatedAt.textContent = task.updated_at ? task.updated_at.replace('T', ' ').replace('Z', '') : '-';

  els.detailBadges.innerHTML = '';
  const statusBadge = document.createElement('span');
  statusBadge.className = `badge badge-status-${task.status}`;
  statusBadge.textContent = formatStatusLabel(task.status);
  const priorityBadge = document.createElement('span');
  priorityBadge.className = `badge badge-priority-${task.priority}`;
  priorityBadge.textContent = `Priority: ${formatPriorityLabel(task.priority)}`;
  els.detailBadges.append(statusBadge, priorityBadge);

  els.detailModal.classList.remove('hidden');
}

function closeDetailModal() {
  els.detailModal.classList.add('hidden');
  state.detailTask = null;
}

function openDeleteModal(task) {
  state.deleteTargetId = task.id;
  els.deleteTaskName.textContent = `"${task.title}"`;
  els.deleteModal.classList.remove('hidden');
}

function closeDeleteModal() {
  els.deleteModal.classList.add('hidden');
  state.deleteTargetId = null;
}

els.taskForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  clearFormErrors();

  const title = els.taskTitle.value.trim();
  const description = els.taskDescription.value.trim();
  const status = els.taskStatus.value;
  const priority = els.taskPriority.value;
  const dueDate = els.taskDueDate.value;

  let valid = true;
  if (!title) {
    els.errTitle.textContent = 'Title is required.';
    valid = false;
  }
  if (!dueDate) {
    els.errDueDate.textContent = 'Due date is required.';
    valid = false;
  }
  if (!valid) return;

  const id = els.taskId.value;
  const payload = { title, description, status, priority, due_date: dueDate };

  els.btnSaveTask.disabled = true;
  els.btnSaveTask.textContent = 'Saving...';

  try {
    if (id) {
      await apiRequest(`${API_TASKS}/${id}`, {
        method: 'PUT',
        body: JSON.stringify(payload),
      });
      showToast('Task updated successfully');
    } else {
      await apiRequest(API_TASKS, {
        method: 'POST',
        body: JSON.stringify(payload),
      });
      showToast('Task created successfully');
    }
    closeTaskModal();
    loadTasks();
  } catch (err) {
    if (err.details) {
      if (err.details.title) els.errTitle.textContent = err.details.title.join(', ');
      if (err.details.description) els.errDescription.textContent = err.details.description.join(', ');
      if (err.details.status) els.errStatus.textContent = err.details.status.join(', ');
      if (err.details.priority) els.errPriority.textContent = err.details.priority.join(', ');
      if (err.details.dueDate || err.details.due_date) {
        els.errDueDate.textContent = (err.details.dueDate || err.details.due_date).join(', ');
      }
    } else {
      els.formGeneralError.textContent = err.message;
      els.formGeneralError.classList.remove('hidden');
    }
  } finally {
    els.btnSaveTask.disabled = false;
    els.btnSaveTask.textContent = 'Save Task';
  }
});

els.btnConfirmDelete.addEventListener('click', async () => {
  if (!state.deleteTargetId) return;
  els.btnConfirmDelete.disabled = true;
  try {
    await apiRequest(`${API_TASKS}/${state.deleteTargetId}`, { method: 'DELETE' });
    showToast('Task deleted');
    closeDeleteModal();
    if (state.tasks.length === 1 && state.page > 1) {
      state.page -= 1;
    }
    loadTasks();
  } catch (err) {
    showToast(err.message, 'error');
  } finally {
    els.btnConfirmDelete.disabled = false;
  }
});

let searchTimeout;
els.searchInput.addEventListener('input', (e) => {
  clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    state.search = e.target.value;
    state.page = 1;
    loadTasks();
  }, 250);
});

els.filterStatus.addEventListener('change', (e) => {
  state.status = e.target.value;
  state.page = 1;
  loadTasks();
});

els.filterPriority.addEventListener('change', (e) => {
  state.priority = e.target.value;
  state.page = 1;
  loadTasks();
});

els.sortBy.addEventListener('change', (e) => {
  state.sortBy = e.target.value;
  state.page = 1;
  loadTasks();
});

els.sortOrder.addEventListener('change', (e) => {
  state.sortOrder = e.target.value;
  state.page = 1;
  loadTasks();
});

els.btnResetFilters.addEventListener('click', () => {
  state.status = '';
  state.priority = '';
  state.search = '';
  state.sortBy = 'created_at';
  state.sortOrder = 'desc';
  state.page = 1;

  els.searchInput.value = '';
  els.filterStatus.value = '';
  els.filterPriority.value = '';
  els.sortBy.value = 'created_at';
  els.sortOrder.value = 'desc';
  loadTasks();
});

els.btnPrevPage.addEventListener('click', () => {
  if (state.page > 1) {
    state.page -= 1;
    loadTasks();
  }
});

els.btnNextPage.addEventListener('click', () => {
  if (state.page < state.totalPages) {
    state.page += 1;
    loadTasks();
  }
});

els.btnNewTask.addEventListener('click', () => openTaskModal());
els.btnEmptyCreate.addEventListener('click', () => openTaskModal());
els.btnRetry.addEventListener('click', () => loadTasks());

els.btnCancelTask.addEventListener('click', closeTaskModal);
els.btnCloseTaskModal.addEventListener('click', closeTaskModal);
els.btnDetailClose.addEventListener('click', closeDetailModal);
els.btnCloseDetailModal.addEventListener('click', closeDetailModal);
els.btnDetailEdit.addEventListener('click', () => {
  const t = state.detailTask;
  closeDetailModal();
  if (t) openTaskModal(t);
});
els.btnCancelDelete.addEventListener('click', closeDeleteModal);
els.btnCloseDeleteModal.addEventListener('click', closeDeleteModal);

// Bootstrapping: verify stored token or show login
async function init() {
  if (!state.token) {
    showAuthScreen('login');
    return;
  }
  try {
    const data = await apiRequest(`${API_AUTH}/me`);
    state.user = data.user;
    localStorage.setItem(USER_KEY, JSON.stringify(data.user));
    showAppShell();
  } catch {
    clearSession();
    showAuthScreen('login');
  }
}

init();
