/**
 * FinTrack Budget Management Logic
 */

let expenseCategories = [];
let currentBudgets = [];
let budgetModalInstance = null;
let deleteBudgetModalInstance = null;
let pendingDeleteBudgetId = null;

document.addEventListener('DOMContentLoaded', async () => {
  if (!Auth.requireAuth()) return;

  budgetModalInstance = new bootstrap.Modal(document.getElementById('budgetModal'));
  deleteBudgetModalInstance = new bootstrap.Modal(document.getElementById('deleteBudgetModal'));

  // Initialize selector with current month and year
  const now = new Date();
  const currentMonth = now.getMonth() + 1;
  const currentYear = now.getFullYear();

  document.getElementById('budget-select-month').value = currentMonth;
  document.getElementById('budget-select-year').value = currentYear;
  document.getElementById('budget-modal-month').value = currentMonth;
  document.getElementById('budget-modal-year').value = currentYear;

  await loadExpenseCategories();
  await loadBudgets();

  setupEventListeners();
});

async function loadExpenseCategories() {
  try {
    const res = await API.get('/categories', { type: 'EXPENSE' });
    expenseCategories = (res && res.data) ? res.data : [];

    const select = document.getElementById('budget-category');
    if (select) {
      select.innerHTML = '<option value="">Select Expense Category...</option>' +
        expenseCategories.map(c => `<option value="${c.id}">${escapeHtml(c.name)}</option>`).join('');
    }
  } catch (err) {
    console.error('Failed to load expense categories', err);
  }
}

async function loadBudgets() {
  const container = document.getElementById('budgets-grid-container');
  if (!container) return;

  const month = document.getElementById('budget-select-month').value;
  const year = document.getElementById('budget-select-year').value;

  container.innerHTML = `
    <div class="col-12 text-center text-muted py-5">
      <span class="spinner-border spinner-border-sm me-2"></span> Loading budgets...
    </div>
  `;

  try {
    const res = await API.get('/budgets', { month, year });
    currentBudgets = (res && res.data) ? res.data : [];
    renderBudgets(currentBudgets);
  } catch (err) {
    container.innerHTML = `
      <div class="col-12 text-center text-danger py-4">
        Failed to load budgets for selected period.
      </div>
    `;
  }
}

function renderBudgets(budgets) {
  const container = document.getElementById('budgets-grid-container');

  // Update Summary numbers
  let totalBudget = 0;
  let totalSpent = 0;

  budgets.forEach(b => {
    totalBudget += Number(b.amount || 0);
    totalSpent += Number(b.spent || 0);
  });

  const totalRemaining = totalBudget - totalSpent;

  document.getElementById('total-budgeted-amount').textContent = formatCurrency(totalBudget);
  document.getElementById('total-spent-amount').textContent = formatCurrency(totalSpent);
  const remElem = document.getElementById('total-remaining-amount');
  remElem.textContent = formatCurrency(totalRemaining);
  remElem.className = totalRemaining < 0 ? 'fw-bold text-danger mt-1 mb-0' : 'fw-bold text-success mt-1 mb-0';

  if (budgets.length === 0) {
    container.innerHTML = `
      <div class="col-12 text-center text-muted py-5">
        <i class="bi bi-wallet2 fs-2 opacity-50 d-block mb-2"></i>
        <h5 class="fw-semibold">No Budgets Created</h5>
        <p class="small text-muted mb-3">You have not configured any category budgets for this month.</p>
        <button class="btn btn-outline-primary btn-sm" onclick="openAddBudgetModal()">
          <i class="bi bi-plus-lg me-1"></i> Create First Budget
        </button>
      </div>
    `;
    return;
  }

  container.innerHTML = budgets.map(b => {
    let statusBadge = 'status-normal';
    let progressClass = 'progress-normal';
    let statusText = 'Normal';

    if (b.status === 'WARNING') {
      statusBadge = 'status-warning';
      progressClass = 'progress-warning';
      statusText = 'Warning';
    } else if (b.status === 'CRITICAL') {
      statusBadge = 'status-critical';
      progressClass = 'progress-critical';
      statusText = 'Critical';
    } else if (b.status === 'EXCEEDED') {
      statusBadge = 'status-exceeded';
      progressClass = 'progress-exceeded';
      statusText = 'Exceeded';
    }

    const clampedPercent = Math.min(b.utilization, 100);

    return `
      <div class="col-md-6 col-lg-4">
        <div class="card-fintrack p-3 h-100 position-relative">
          <div class="d-flex justify-content-between align-items-start mb-2">
            <div>
              <h6 class="fw-bold text-dark mb-0">${escapeHtml(b.categoryName)}</h6>
              <span class="badge ${statusBadge} mt-1">${statusText} (${b.utilization}%)</span>
            </div>
            <div class="dropdown">
              <button class="btn btn-link text-muted p-0" type="button" data-bs-toggle="dropdown">
                <i class="bi bi-three-dots-vertical"></i>
              </button>
              <ul class="dropdown-menu dropdown-menu-end shadow-sm border-0">
                <li>
                  <button class="dropdown-item small" onclick="openEditBudgetModal(${b.id})">
                    <i class="bi bi-pencil me-2 text-primary"></i> Edit Limit
                  </button>
                </li>
                <li>
                  <button class="dropdown-item small text-danger" onclick="openDeleteBudgetModal(${b.id})">
                    <i class="bi bi-trash me-2"></i> Delete
                  </button>
                </li>
              </ul>
            </div>
          </div>

          <!-- Progress bar with threshold color -->
          <div class="progress ${progressClass} my-3" style="height: 10px;">
            <div class="progress-bar" role="progressbar" style="width: ${clampedPercent}%"
                 aria-valuenow="${clampedPercent}" aria-valuemin="0" aria-valuemax="100"></div>
          </div>

          <div class="row g-2 pt-1 border-top small">
            <div class="col-4">
              <span class="text-muted d-block">Budget</span>
              <strong class="text-dark">${formatCurrency(b.amount)}</strong>
            </div>
            <div class="col-4 text-center">
              <span class="text-muted d-block">Spent</span>
              <strong class="text-danger">${formatCurrency(b.spent)}</strong>
            </div>
            <div class="col-4 text-end">
              <span class="text-muted d-block">Remaining</span>
              <strong class="${b.remaining < 0 ? 'text-danger' : 'text-success'}">
                ${formatCurrency(b.remaining)}
              </strong>
            </div>
          </div>
        </div>
      </div>
    `;
  }).join('');
}

function setupEventListeners() {
  document.getElementById('budget-select-month').addEventListener('change', loadBudgets);
  document.getElementById('budget-select-year').addEventListener('change', loadBudgets);
  document.getElementById('btn-add-budget').addEventListener('click', openAddBudgetModal);
  document.getElementById('budget-form').addEventListener('submit', handleBudgetSubmit);
  document.getElementById('confirm-budget-delete-btn').addEventListener('click', handleBudgetDeleteConfirm);
}

function openAddBudgetModal() {
  document.getElementById('budgetModalTitle').textContent = 'Create Monthly Budget';
  document.getElementById('budget-id').value = '';
  document.getElementById('budget-category').value = '';
  document.getElementById('budget-category').disabled = false;
  document.getElementById('budget-amount').value = '';

  const curMonth = document.getElementById('budget-select-month').value;
  const curYear = document.getElementById('budget-select-year').value;
  document.getElementById('budget-modal-month').value = curMonth;
  document.getElementById('budget-modal-year').value = curYear;

  budgetModalInstance.show();
}

function openEditBudgetModal(id) {
  const b = currentBudgets.find(item => item.id === id);
  if (!b) return;

  document.getElementById('budgetModalTitle').textContent = 'Edit Budget';
  document.getElementById('budget-id').value = b.id;
  document.getElementById('budget-category').value = b.categoryId;
  document.getElementById('budget-category').disabled = true; // Category cannot be changed in edit
  document.getElementById('budget-amount').value = b.amount;
  document.getElementById('budget-modal-month').value = b.month;
  document.getElementById('budget-modal-year').value = b.year;

  budgetModalInstance.show();
}

function openDeleteBudgetModal(id) {
  pendingDeleteBudgetId = id;
  deleteBudgetModalInstance.show();
}

async function handleBudgetDeleteConfirm() {
  if (!pendingDeleteBudgetId) return;

  const btn = document.getElementById('confirm-budget-delete-btn');
  btn.disabled = true;

  try {
    await API.delete(`/budgets/${pendingDeleteBudgetId}`);
    deleteBudgetModalInstance.hide();
    showToast('Budget deleted successfully', 'success');
    loadBudgets();
  } catch (err) {
    showToast(err.message || 'Failed to delete budget', 'error');
  } finally {
    btn.disabled = false;
    pendingDeleteBudgetId = null;
  }
}

async function handleBudgetSubmit(e) {
  e.preventDefault();

  const id = document.getElementById('budget-id').value;
  const categoryId = document.getElementById('budget-category').value;
  const amount = document.getElementById('budget-amount').value;
  const month = document.getElementById('budget-modal-month').value;
  const year = document.getElementById('budget-modal-year').value;

  let valid = true;
  if (!categoryId) {
    document.getElementById('budget-category').classList.add('is-invalid');
    valid = false;
  } else {
    document.getElementById('budget-category').classList.remove('is-invalid');
  }

  if (!amount || Number(amount) <= 0) {
    document.getElementById('budget-amount').classList.add('is-invalid');
    valid = false;
  } else {
    document.getElementById('budget-amount').classList.remove('is-invalid');
  }

  if (!valid) return;

  const payload = {
    categoryId: Number(categoryId),
    amount: Number(amount),
    month: Number(month),
    year: Number(year)
  };

  const btn = document.getElementById('save-budget-btn');
  btn.disabled = true;

  try {
    if (id) {
      await API.put(`/budgets/${id}`, payload);
      showToast('Budget updated successfully', 'success');
    } else {
      await API.post('/budgets', payload);
      showToast('Budget created successfully', 'success');
    }

    budgetModalInstance.hide();
    loadBudgets();
  } catch (err) {
    showToast(err.message || 'Failed to save budget', 'error');
  } finally {
    btn.disabled = false;
  }
}
