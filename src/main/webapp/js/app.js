const api = {
  list: '/api/todos',
  create: '/api/todos',
  update: (id) => `/api/todos/${id}`,
  complete: (id) => `/api/todos/${id}/complete`,
  del: (id) => `/api/todos/${id}`
};

const taskInput = document.getElementById('taskInput');
const addBtn = document.getElementById('addBtn');
const taskList = document.getElementById('taskList');
const emptyMsg = document.getElementById('emptyMsg');

addBtn.addEventListener('click', createTask);
taskInput.addEventListener('keydown', (e) => { if (e.key === 'Enter') createTask(); });

function showEmpty(show) {
  emptyMsg.style.display = show ? 'block' : 'none';
}

async function fetchJSON(url, options) {
  const res = await fetch(url, options);
  if (!res.ok) {
    const txt = await res.text();
    throw new Error(txt || res.statusText);
  }
  if (res.status === 204) return null;
  return res.json();
}

async function loadTasks() {
  try {
    const tasks = await fetchJSON(api.list);
    render(tasks);
  } catch (err) {
    console.error('Failed to load tasks', err);
  }
}

function render(tasks) {
  taskList.innerHTML = '';
  if (!tasks || tasks.length === 0) {
    showEmpty(true);
    return;
  }
  showEmpty(false);
  tasks.forEach(t => {
    const li = document.createElement('li');
    li.className = 'task-item';

    const main = document.createElement('div');
    main.className = 'task-main';

    const title = document.createElement('div');
    title.className = 'task-title' + (t.completed ? ' completed' : '');
    title.textContent = t.title;
    title.title = t.title;

    main.appendChild(title);

    const actions = document.createElement('div');
    actions.className = 'task-actions';

    const completeBtn = document.createElement('button');
    completeBtn.className = 'btn primary';
    completeBtn.textContent = t.completed ? 'Undo' : 'Complete';
    completeBtn.addEventListener('click', () => toggleComplete(t.id));

    const editBtn = document.createElement('button');
    editBtn.className = 'btn';
    editBtn.textContent = 'Edit';
    editBtn.addEventListener('click', () => editTask(t, title));

    const delBtn = document.createElement('button');
    delBtn.className = 'btn';
    delBtn.textContent = 'Delete';
    delBtn.addEventListener('click', () => deleteTask(t.id));

    actions.appendChild(completeBtn);
    actions.appendChild(editBtn);
    actions.appendChild(delBtn);

    li.appendChild(main);
    li.appendChild(actions);

    taskList.appendChild(li);
  });
}

async function createTask() {
  const title = taskInput.value && taskInput.value.trim();
  if (!title) return;
  try {
    await fetchJSON(api.create, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title })
    });
    taskInput.value = '';
    loadTasks();
  } catch (err) {
    console.error('Create failed', err);
    alert('Failed to create task');
  }
}

function editTask(task, titleEl) {
  const old = task.title;
  const input = document.createElement('input');
  input.type = 'text';
  input.value = old;
  input.style.fontSize = '16px';
  titleEl.replaceWith(input);
  input.focus();
  input.select();

  const finish = async () => {
    const v = input.value && input.value.trim();
    if (!v) { input.focus(); return; }
    try {
      await fetchJSON(api.update(task.id), {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ title: v })
      });
      loadTasks();
    } catch (err) {
      console.error('Update failed', err);
      alert('Failed to update task');
    }
  };

  input.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') finish();
    if (e.key === 'Escape') loadTasks();
  });
  input.addEventListener('blur', finish);
}

async function toggleComplete(id) {
  try {
    await fetchJSON(api.complete(id), { method: 'POST' });
    loadTasks();
  } catch (err) {
    console.error('Toggle failed', err);
  }
}

async function deleteTask(id) {
  if (!confirm('Delete this task?')) return;
  try {
    await fetchJSON(api.del(id), { method: 'DELETE' });
    loadTasks();
  } catch (err) {
    console.error('Delete failed', err);
  }
}

// initial load
loadTasks();
