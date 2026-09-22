/**
 * FinTrack Categories Management Logic
 */

let categoryModalInstance = null;
let deleteCategoryModalInstance = null;
let pendingDeleteCatId = null;

document.addEventListener('DOMContentLoaded', async () => {
  if (!Auth.requireAuth()) return;

  categoryModalInstance = new bootstrap.Modal(document.getElementById('categoryModal'));
  deleteCategoryModalInstance = new bootstrap.Modal(document.getElementById('deleteCategoryModal'));

  await loadCategories();

  setupEventListeners();
});

async function loadCategories() {
  const expenseTbody = document.getElementById('expense-categories-tbody');
  const incomeTbody = document.getElementById('income-categories-tbody');

  try {
    const res = await API.get('/categories');
    const categories = (res && res.data) ? res.data : [];

    const expenseList = categories.filter(c => c.type === 'EXPENSE');
    const incomeList = categories.filter(c => c.type === 'INCOME');

    document.getElementById('count-expense').textContent = expenseList.length;
    document.getElementById('count-income').textContent = incomeList.length;

    renderCategoryTable(expenseTbody, expenseList);
    renderCategoryTable(incomeTbody, incomeList);
  } catch (err) {
    showToast('Failed to load categories', 'error');
  }
}

function renderCategoryTable(tbody, list) {
  if (!tbody) return;

  if (list.length === 0) {
    tbody.innerHTML = `
      <tr>
        <td colspan="4" class="text-center text-muted py-4">No categories found.</td>
      </tr>
    `;
    return;
  }

  tbody.innerHTML = list.map(cat => {
    const isIncome = cat.type === 'INCOME';
    const originBadge = cat.default
      ? '<span class="badge badge-default"><i class="bi bi-lock-fill me-1"></i> System Default</span>'
      : '<span class="badge badge-custom"><i class="bi bi-person-fill me-1"></i> Custom</span>';

    const actionButton = cat.default
      ? `<button class="btn btn-sm btn-outline-secondary" disabled title="Default categories cannot be deleted">
           <i class="bi bi-trash"></i>
         </button>`
      : `<button class="btn btn-sm btn-outline-danger" onclick="openDeleteCatModal(${cat.id})" title="Delete Custom Category">
           <i class="bi bi-trash"></i>
         </button>`;

    return `
      <tr>
        <td><strong class="text-dark">${escapeHtml(cat.name)}</strong></td>
        <td>
          <span class="badge ${isIncome ? 'badge-income' : 'badge-expense'}">${cat.type}</span>
        </td>
        <td>${originBadge}</td>
        <td class="text-center">${actionButton}</td>
      </tr>
    `;
  }).join('');
}

function setupEventListeners() {
  document.getElementById('btn-add-category').addEventListener('click', openAddCategoryModal);
  document.getElementById('category-form').addEventListener('submit', handleCategorySubmit);
  document.getElementById('confirm-cat-delete-btn').addEventListener('click', handleCategoryDeleteConfirm);
}

function openAddCategoryModal() {
  document.getElementById('cat-name').value = '';
  document.getElementById('cat-type-expense').checked = true;
  document.getElementById('cat-name').classList.remove('is-invalid');
  categoryModalInstance.show();
}

function openDeleteCatModal(id) {
  pendingDeleteCatId = id;
  deleteCategoryModalInstance.show();
}

async function handleCategoryDeleteConfirm() {
  if (!pendingDeleteCatId) return;

  const btn = document.getElementById('confirm-cat-delete-btn');
  btn.disabled = true;

  try {
    await API.delete(`/categories/${pendingDeleteCatId}`);
    deleteCategoryModalInstance.hide();
    showToast('Category deleted successfully', 'success');
    loadCategories();
  } catch (err) {
    showToast(err.message || 'Failed to delete category', 'error');
  } finally {
    btn.disabled = false;
    pendingDeleteCatId = null;
  }
}

async function handleCategorySubmit(e) {
  e.preventDefault();

  const nameInput = document.getElementById('cat-name');
  const name = nameInput.value.trim();
  const type = document.querySelector('input[name="cat-modal-type"]:checked').value;

  if (!name || name.length < 2) {
    nameInput.classList.add('is-invalid');
    return;
  }
  nameInput.classList.remove('is-invalid');

  const btn = document.getElementById('save-cat-btn');
  btn.disabled = true;

  try {
    await API.post('/categories', { name, type });
    showToast(`Category '${name}' created successfully`, 'success');
    categoryModalInstance.hide();
    loadCategories();
  } catch (err) {
    showToast(err.message || 'Failed to create category', 'error');
  } finally {
    btn.disabled = false;
  }
}
