/**
 * FinTrack Categories Management Logic
 */

let allCategoriesList = [];
let categoryModalInstance = null;
let deleteCategoryModalInstance = null;
let pendingDeleteCatId = null;

document.addEventListener('DOMContentLoaded', async () => {
  if (!Auth.requireAuth()) return;

  categoryModalInstance = new bootstrap.Modal(document.getElementById('categoryModal'));
  deleteCategoryModalInstance = new bootstrap.Modal(document.getElementById('deleteCategoryModal'));

  // Initialize selector with current month and year
  const now = new Date();
  const curMonth = now.getMonth() + 1;
  const curYear = now.getFullYear();

  const monthSelect = document.getElementById('cat-select-month');
  const yearSelect = document.getElementById('cat-select-year');
  if (monthSelect) monthSelect.value = curMonth;
  if (yearSelect) yearSelect.value = curYear;

  await loadCategories();

  setupEventListeners();
});

async function loadCategories() {
  const expenseTbody = document.getElementById('expense-categories-tbody');
  const incomeTbody = document.getElementById('income-categories-tbody');

  const month = document.getElementById('cat-select-month') ? document.getElementById('cat-select-month').value : null;
  const year = document.getElementById('cat-select-year') ? document.getElementById('cat-select-year').value : null;

  try {
    const res = await API.get('/categories', { month, year });
    allCategoriesList = (res && res.data) ? res.data : [];

    const expenseList = allCategoriesList.filter(c => c.type === 'EXPENSE');
    const incomeList = allCategoriesList.filter(c => c.type === 'INCOME');

    const countExpElem = document.getElementById('count-expense');
    const countIncElem = document.getElementById('count-income');
    if (countExpElem) countExpElem.textContent = expenseList.length;
    if (countIncElem) countIncElem.textContent = incomeList.length;

    renderCategoryTable(expenseTbody, expenseList, 'EXPENSE');
    renderCategoryTable(incomeTbody, incomeList, 'INCOME');
  } catch (err) {
    showToast('Failed to load categories', 'error');
  }
}

function renderCategoryTable(tbody, list, type) {
  if (!tbody) return;

  if (list.length === 0) {
    tbody.innerHTML = `
      <tr>
        <td colspan="6" class="text-center text-muted py-5">
          <i class="bi bi-tags fs-2 opacity-50 d-block mb-2"></i>
          <p class="mb-2">No ${type.toLowerCase()} categories found.</p>
          <button class="btn btn-outline-primary btn-sm" onclick="openAddCategoryModal()">
            <i class="bi bi-plus-lg me-1"></i> Add Custom Category
          </button>
        </td>
      </tr>
    `;
    return;
  }

  tbody.innerHTML = list.map(cat => {
    const isIncome = cat.type === 'INCOME';
    const isDefault = cat.default;
    const originBadge = isDefault
      ? '<span class="badge badge-default"><i class="bi bi-lock-fill me-1"></i> System Default</span>'
      : '<span class="badge badge-custom"><i class="bi bi-person-fill me-1"></i> Custom</span>';

    const txCount = cat.transactionCount !== undefined ? cat.transactionCount : 0;
    const totalAmount = cat.totalAmount !== undefined ? cat.totalAmount : 0;
    const amountColor = isIncome ? 'text-success fw-bold' : 'text-danger fw-bold';

    // System default categories have NO delete button and NO edit button
    const actionsHtml = isDefault
      ? `<span class="text-muted small d-inline-flex align-items-center gap-1" title="System default category is locked">
           <i class="bi bi-shield-lock text-secondary"></i>
           <span>Protected</span>
         </span>`
      : `<div class="btn-group btn-group-sm">
           <button class="btn btn-outline-primary" onclick="openEditCategoryModal(${cat.id})" title="Edit Custom Category">
             <i class="bi bi-pencil"></i>
           </button>
           <button class="btn btn-outline-danger" onclick="openDeleteCatModal(${cat.id})" title="Delete Custom Category">
             <i class="bi bi-trash"></i>
           </button>
         </div>`;

    return `
      <tr>
        <td>
          <span class="fw-semibold text-dark">${escapeHtml(cat.name)}</span>
        </td>
        <td>
          <span class="badge ${isIncome ? 'badge-income' : 'badge-expense'}">${cat.type}</span>
        </td>
        <td class="text-center">
          <span class="badge bg-light text-dark border px-2 py-1">${txCount} tx</span>
        </td>
        <td class="text-end ${amountColor}">
          ${formatCurrency(totalAmount)}
        </td>
        <td>${originBadge}</td>
        <td class="text-center">${actionsHtml}</td>
      </tr>
    `;
  }).join('');
}

function setupEventListeners() {
  const btnAdd = document.getElementById('btn-add-category');
  if (btnAdd) btnAdd.addEventListener('click', openAddCategoryModal);

  const monthSelect = document.getElementById('cat-select-month');
  const yearSelect = document.getElementById('cat-select-year');
  if (monthSelect) monthSelect.addEventListener('change', loadCategories);
  if (yearSelect) yearSelect.addEventListener('change', loadCategories);

  const form = document.getElementById('category-form');
  if (form) form.addEventListener('submit', handleCategorySubmit);

  const confirmDeleteBtn = document.getElementById('confirm-cat-delete-btn');
  if (confirmDeleteBtn) confirmDeleteBtn.addEventListener('click', handleCategoryDeleteConfirm);
}

function openAddCategoryModal() {
  document.getElementById('categoryModalTitle').textContent = 'Create Custom Category';
  document.getElementById('cat-id').value = '';
  document.getElementById('cat-name').value = '';
  document.getElementById('cat-type-expense').checked = true;
  document.getElementById('cat-name').classList.remove('is-invalid');
  document.getElementById('save-cat-btn').textContent = 'Create Category';

  // Enable type radio buttons
  document.getElementById('cat-type-expense').disabled = false;
  document.getElementById('cat-type-income').disabled = false;

  categoryModalInstance.show();
}

function openEditCategoryModal(id) {
  const cat = allCategoriesList.find(c => c.id === id);
  if (!cat) return;

  if (cat.default) {
    showToast('System default categories cannot be modified', 'warning');
    return;
  }

  document.getElementById('categoryModalTitle').textContent = 'Edit Custom Category';
  document.getElementById('cat-id').value = cat.id;
  document.getElementById('cat-name').value = cat.name;
  document.getElementById('cat-name').classList.remove('is-invalid');
  document.getElementById('save-cat-btn').textContent = 'Save Changes';

  if (cat.type === 'INCOME') {
    document.getElementById('cat-type-income').checked = true;
  } else {
    document.getElementById('cat-type-expense').checked = true;
  }

  categoryModalInstance.show();
}

function openDeleteCatModal(id) {
  const cat = allCategoriesList.find(c => c.id === id);
  if (cat && cat.default) {
    showToast('System default categories cannot be deleted', 'error');
    return;
  }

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

  const id = document.getElementById('cat-id').value;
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
    if (id) {
      await API.put(`/categories/${id}`, { name, type });
      showToast(`Category '${name}' updated successfully`, 'success');
    } else {
      await API.post('/categories', { name, type });
      showToast(`Category '${name}' created successfully`, 'success');
    }

    categoryModalInstance.hide();
    loadCategories();
  } catch (err) {
    showToast(err.message || 'Failed to save category', 'error');
  } finally {
    btn.disabled = false;
  }
}
