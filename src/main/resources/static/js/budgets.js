/**
 * FinTrack Budget Management Logic
 */

let expenseCategories = [];
let currentBudgets = [];

let createBudgetModalInstance = null;
let createCategoryModalInstance = null;
let editBudgetModalInstance = null;
let editTotalBudgetModalInstance = null;
let addExpenseModalInstance = null;
let deleteBudgetModalInstance = null;
let pendingDeleteBudgetId = null;

const MONTH_NAMES = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December'
];

function getMonthName(monthNumber) {
  const idx = Number(monthNumber) - 1;
  return MONTH_NAMES[idx] || `Month ${monthNumber}`;
}

document.addEventListener('DOMContentLoaded', async () => {
  if (!Auth.requireAuth()) return;

  createBudgetModalInstance = new bootstrap.Modal(document.getElementById('createBudgetModal'));
  createCategoryModalInstance = new bootstrap.Modal(document.getElementById('createCategoryModal'));
  editBudgetModalInstance = new bootstrap.Modal(document.getElementById('editBudgetModal'));
  editTotalBudgetModalInstance = new bootstrap.Modal(document.getElementById('editTotalBudgetModal'));
  addExpenseModalInstance = new bootstrap.Modal(document.getElementById('addExpenseModal'));
  deleteBudgetModalInstance = new bootstrap.Modal(document.getElementById('deleteBudgetModal'));

  // Initialize period selector with query params or default to September 2026
  const urlParams = new URLSearchParams(window.location.search);
  const paramMonth = urlParams.get('month');
  const paramYear = urlParams.get('year');

  const selMonth = document.getElementById('budget-select-month');
  const selYear = document.getElementById('budget-select-year');
  if (paramMonth && selMonth) {
    selMonth.value = paramMonth;
  } else if (selMonth) {
    selMonth.value = '9';
  }
  if (paramYear && selYear) {
    selYear.value = paramYear;
  } else if (selYear) {
    selYear.value = '2026';
  }

  await loadExpenseCategories();
  await loadBudgets();

  setupEventListeners();
});

async function loadExpenseCategories() {
  try {
    const res = await API.get('/categories', { type: 'EXPENSE' });
    expenseCategories = (res && res.data) ? res.data : [];
  } catch (err) {
    console.error('Failed to load expense categories', err);
  }
}

/**
 * Dynamically populates the expense categories dropdown in the Create Monthly Budget modal,
 * filtering out categories that already have a budget for the selected month and year.
 */
async function populateCreateBudgetCategories(selectedCategoryId = null) {
  const select = document.getElementById('create-budget-category');
  if (!select) return;

  if (!expenseCategories || expenseCategories.length === 0) {
    await loadExpenseCategories();
  }

  const month = parseInt(document.getElementById('create-budget-month').value, 10);
  const year = parseInt(document.getElementById('create-budget-year').value, 10);

  let budgetedCategoryIds = new Set();
  const pageMonth = parseInt(document.getElementById('budget-select-month').value, 10);
  const pageYear = parseInt(document.getElementById('budget-select-year').value, 10);

  if (month === pageMonth && year === pageYear && currentBudgets && currentBudgets.length > 0) {
    currentBudgets.forEach(b => budgetedCategoryIds.add(Number(b.categoryId)));
  } else {
    try {
      const res = await API.get('/budgets', { month, year });
      if (res && res.data) {
        res.data.forEach(b => budgetedCategoryIds.add(Number(b.categoryId)));
      }
    } catch (e) {
      console.warn('Failed to fetch existing budgets for period', e);
    }
  }

  // Filter to expense categories that do NOT already have a budget for this month/year
  const available = expenseCategories.filter(c => !budgetedCategoryIds.has(Number(c.id)));

  if (available.length === 0) {
    select.innerHTML = '<option value="">All expense categories already have budgets for this period</option>';
    select.disabled = true;
  } else {
    select.disabled = false;
    select.innerHTML = '<option value="">Select Expense Category...</option>' +
      available.map(c => `<option value="${c.id}">${escapeHtml(c.name)}</option>`).join('');

    if (selectedCategoryId) {
      select.value = selectedCategoryId;
    }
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

  // Calculate Overview Stats
  let totalBudget = 0;
  let totalSpent = 0;
  let attentionCount = 0;
  let exceededCount = 0;

  budgets.forEach(b => {
    totalBudget += Number(b.amount || 0);
    totalSpent += Number(b.spent || 0);
    if (b.status === 'EXCEEDED') {
      exceededCount++;
      attentionCount++;
    } else if (b.status === 'CRITICAL' || b.status === 'WARNING') {
      attentionCount++;
    }
  });

  const totalRemaining = totalBudget - totalSpent;
  const overallUtilization = totalBudget > 0
    ? ((totalSpent / totalBudget) * 100).toFixed(1)
    : 0;

  // Update Overview cards
  const totalBudgetElem = document.getElementById('total-budgeted-amount');
  if (totalBudgetElem) totalBudgetElem.textContent = formatCurrency(totalBudget);

  const totalSpentElem = document.getElementById('total-spent-amount');
  if (totalSpentElem) totalSpentElem.textContent = formatCurrency(totalSpent);

  const remElem = document.getElementById('total-remaining-amount');
  if (remElem) {
    remElem.textContent = formatCurrency(totalRemaining);
    remElem.className = totalRemaining < 0 ? 'fw-bold text-danger mt-1 mb-0' : 'fw-bold text-success mt-1 mb-0';
  }

  // Overall Utilization Card
  const utilBadge = document.getElementById('overall-utilization-badge');
  if (utilBadge) utilBadge.textContent = `${overallUtilization}%`;

  const utilBar = document.getElementById('overall-utilization-bar');
  if (utilBar) {
    const clampedOverall = Math.min(Number(overallUtilization), 100);
    utilBar.style.width = `${clampedOverall}%`;
    utilBar.className = 'progress-bar';
    if (overallUtilization > 100) {
      utilBar.classList.add('bg-danger');
    } else if (overallUtilization > 90) {
      utilBar.classList.add('bg-warning');
    } else if (overallUtilization >= 75) {
      utilBar.classList.add('bg-warning');
    } else {
      utilBar.classList.add('bg-success');
    }
  }

  const attElem = document.getElementById('stat-attention-count');
  if (attElem) attElem.innerHTML = `<i class="bi bi-exclamation-circle me-1 text-warning"></i> Attention: ${attentionCount}`;

  const excElem = document.getElementById('stat-exceeded-count');
  if (excElem) excElem.innerHTML = `<i class="bi bi-x-octagon-fill me-1"></i> Exceeded: ${exceededCount}`;

  // Empty state
  if (budgets.length === 0) {
    container.innerHTML = `
      <div class="col-12 text-center text-muted py-5">
        <i class="bi bi-wallet2 fs-2 opacity-50 d-block mb-2"></i>
        <h5 class="fw-semibold">No Budgets Created for this Period</h5>
        <p class="small text-muted mb-3">You have not configured any category budgets for this month.</p>
        <button class="btn btn-outline-primary btn-sm" onclick="openAddBudgetModal()">
          <i class="bi bi-plus-lg me-1"></i> Create Monthly Budget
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

    // Progress bar strictly capped at 100%
    const clampedPercent = Math.min(Math.max(b.utilization, 0), 100);

    // Overflow callout when spent > amount
    const overflowCallout = b.status === 'EXCEEDED' && b.exceededAmount > 0
      ? `<div class="alert alert-danger py-1 px-2 mt-2 mb-0 small d-flex align-items-center justify-content-between border-danger-subtle">
           <span class="d-flex align-items-center gap-1">
             <i class="bi bi-exclamation-octagon-fill text-danger"></i>
             <span>Exceeded by:</span>
           </span>
           <strong class="text-danger">${formatCurrency(b.exceededAmount)}</strong>
         </div>`
      : '';

    return `
      <div class="col-md-6 col-lg-4">
        <div class="card-fintrack p-3 h-100 position-relative d-flex flex-column justify-content-between">
          <div>
            <div class="d-flex justify-content-between align-items-start mb-2">
              <div>
                <h6 class="fw-bold text-dark mb-0">${escapeHtml(b.categoryName)}</h6>
                <div class="d-flex align-items-center gap-2 mt-1">
                  <span class="badge ${statusBadge}">${statusText}</span>
                  <span class="small text-muted fw-semibold">${b.utilization}% used</span>
                </div>
              </div>
              <div class="dropdown">
                <button class="btn btn-link text-muted p-0" type="button" data-bs-toggle="dropdown" aria-expanded="false" title="Budget actions">
                  <i class="bi bi-three-dots-vertical fs-5"></i>
                </button>
                <ul class="dropdown-menu dropdown-menu-end shadow-sm border-0">
                  <li>
                    <button class="dropdown-item small" type="button" onclick="openEditBudgetModal(${b.id})">
                      <i class="bi bi-pencil me-2 text-primary"></i> Edit Budget
                    </button>
                  </li>
                  <li><hr class="dropdown-divider my-1"></li>
                  <li>
                    <button class="dropdown-item small text-danger" type="button" onclick="openDeleteBudgetModal(${b.id})">
                      <i class="bi bi-trash me-2"></i> Delete Budget
                    </button>
                  </li>
                </ul>
              </div>
            </div>

            <!-- Progress bar capped at 100% -->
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
                <strong class="${b.spent > b.amount ? 'text-danger fw-bold' : 'text-dark'}">${formatCurrency(b.spent)}</strong>
              </div>
              <div class="col-4 text-end">
                <span class="text-muted d-block">Remaining</span>
                <strong class="${b.remaining < 0 ? 'text-danger' : 'text-success'}">
                  ${formatCurrency(b.remaining)}
                </strong>
              </div>
            </div>
          </div>

          <div>
            ${overflowCallout}
            <div class="mt-3 pt-2 border-top">
              <button class="btn btn-outline-primary btn-sm w-100 d-flex align-items-center justify-content-center gap-1"
                      onclick="openAddExpenseForBudget(${b.id})" title="Add expense directly to this budget">
                <i class="bi bi-plus-lg"></i> Add Expense
              </button>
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

  // Period change in create budget modal re-filters unbudgeted categories
  document.getElementById('create-budget-month').addEventListener('change', () => populateCreateBudgetCategories());
  document.getElementById('create-budget-year').addEventListener('change', () => populateCreateBudgetCategories());

  // Quick create category modal triggers
  const btnOpenCreateCat = document.getElementById('btn-open-create-category-modal');
  if (btnOpenCreateCat) {
    btnOpenCreateCat.addEventListener('click', openCreateCategoryModal);
  }

  const btnCancelCreateCat = document.getElementById('cancel-create-category-btn');
  if (btnCancelCreateCat) {
    btnCancelCreateCat.addEventListener('click', cancelCreateCategoryModal);
  }

  // Modal form submissions
  document.getElementById('create-budget-form').addEventListener('submit', handleCreateBudgetSubmit);
  document.getElementById('quick-create-category-form').addEventListener('submit', handleQuickCreateCategorySubmit);
  document.getElementById('edit-budget-form').addEventListener('submit', handleEditBudgetSubmit);
  document.getElementById('add-expense-form').addEventListener('submit', handleAddExpenseSubmit);
  document.getElementById('confirm-budget-delete-btn').addEventListener('click', handleBudgetDeleteConfirm);

  // Live dynamic remaining calculation when editing budget amount
  const editAmountInput = document.getElementById('edit-budget-amount');
  if (editAmountInput) {
    editAmountInput.addEventListener('input', handleEditAmountInput);
  }

  // Edit Total Budget triggers
  const btnEditTotal = document.getElementById('btn-edit-total-budget');
  if (btnEditTotal) {
    btnEditTotal.addEventListener('click', openEditTotalBudgetModal);
  }

  const btnDistribute = document.getElementById('btn-distribute-total-budget');
  if (btnDistribute) {
    btnDistribute.addEventListener('click', handleDistributeTotalBudget);
  }

  const editTotalForm = document.getElementById('edit-total-budget-form');
  if (editTotalForm) {
    editTotalForm.addEventListener('submit', handleEditTotalBudgetSubmit);
  }

  const editTotalTargetInput = document.getElementById('edit-total-target-amount');
  if (editTotalTargetInput) {
    editTotalTargetInput.addEventListener('input', updateEditTotalAllocatedSum);
  }

  const catTbody = document.getElementById('edit-total-categories-tbody');
  if (catTbody) {
    catTbody.addEventListener('input', (e) => {
      if (e.target.classList.contains('edit-total-cat-input')) {
        updateEditTotalAllocatedSum();
      }
    });
  }
}

async function openAddBudgetModal() {
  const form = document.getElementById('create-budget-form');
  form.reset();

  document.getElementById('create-budget-category').classList.remove('is-invalid');
  document.getElementById('create-budget-amount').classList.remove('is-invalid');

  // Pre-fill with currently viewed period on page
  const curMonth = document.getElementById('budget-select-month').value;
  const curYear = document.getElementById('budget-select-year').value;
  document.getElementById('create-budget-month').value = curMonth;
  document.getElementById('create-budget-year').value = curYear;

  await populateCreateBudgetCategories();
  createBudgetModalInstance.show();
}

function openCreateCategoryModal() {
  createBudgetModalInstance.hide();

  const form = document.getElementById('quick-create-category-form');
  form.reset();
  document.getElementById('new-category-name').classList.remove('is-invalid');

  createCategoryModalInstance.show();
  setTimeout(() => {
    document.getElementById('new-category-name').focus();
  }, 400);
}

function cancelCreateCategoryModal() {
  createCategoryModalInstance.hide();
  createBudgetModalInstance.show();
}

async function handleQuickCreateCategorySubmit(e) {
  e.preventDefault();

  const nameInput = document.getElementById('new-category-name');
  const name = nameInput.value.trim();

  if (!name || name.length < 2) {
    nameInput.classList.add('is-invalid');
    return;
  }
  nameInput.classList.remove('is-invalid');

  const saveBtn = document.getElementById('save-new-category-btn');
  saveBtn.disabled = true;

  try {
    const res = await API.post('/categories', {
      name: name,
      type: 'EXPENSE'
    });

    const newCategory = res.data;
    showToast(`Category '${newCategory.name}' created successfully`, 'success');

    // Reload all expense categories
    await loadExpenseCategories();

    // Close category modal and reopen budget creation modal with new category selected
    createCategoryModalInstance.hide();
    createBudgetModalInstance.show();

    await populateCreateBudgetCategories(newCategory.id);

    // Focus on the amount input for seamless experience
    setTimeout(() => {
      document.getElementById('create-budget-amount').focus();
    }, 400);
  } catch (err) {
    showToast(err.message || 'Failed to create category', 'error');
  } finally {
    saveBtn.disabled = false;
  }
}

function openEditBudgetModal(id) {
  const b = currentBudgets.find(item => item.id === id);
  if (!b) return;

  const form = document.getElementById('edit-budget-form');
  form.reset();

  document.getElementById('edit-budget-id').value = b.id;
  document.getElementById('edit-budget-category-display').textContent = b.categoryName;
  document.getElementById('edit-budget-period-display').textContent = `${getMonthName(b.month)} ${b.year}`;

  const amountInput = document.getElementById('edit-budget-amount');
  amountInput.value = b.amount;
  amountInput.dataset.spent = b.spent != null ? b.spent : 0;
  amountInput.classList.remove('is-invalid');

  document.getElementById('edit-budget-spent-display').textContent = formatCurrency(b.spent);

  // Initial calculation of remaining
  updateEditRemainingDisplay(Number(b.amount || 0), Number(b.spent || 0));

  editBudgetModalInstance.show();
}

function handleEditAmountInput(e) {
  const amountVal = parseFloat(e.target.value);
  const spentVal = parseFloat(e.target.dataset.spent) || 0;
  const remDisplay = document.getElementById('edit-budget-remaining-display');

  if (isNaN(amountVal)) {
    remDisplay.textContent = '--';
    remDisplay.className = 'fs-6 fw-bold text-muted';
    return;
  }

  updateEditRemainingDisplay(amountVal, spentVal);
}

function updateEditRemainingDisplay(amount, spent) {
  const remaining = amount - spent;
  const remDisplay = document.getElementById('edit-budget-remaining-display');
  remDisplay.textContent = formatCurrency(remaining);
  remDisplay.className = remaining < 0 ? 'fs-6 fw-bold text-danger' : 'fs-6 fw-bold text-success';
}

function openAddExpenseForBudget(id) {
  const b = currentBudgets.find(item => item.id === id);
  if (!b) return;

  const form = document.getElementById('add-expense-form');
  form.reset();

  document.getElementById('expense-budget-id').value = b.id;
  document.getElementById('expense-category-id').value = b.categoryId;
  document.getElementById('expense-category-name-display').textContent = b.categoryName;

  const amountInput = document.getElementById('expense-amount');
  amountInput.value = '';
  amountInput.classList.remove('is-invalid');

  const descInput = document.getElementById('expense-description');
  descInput.value = '';

  // Constrain transaction date strictly to the budget month & year
  const year = b.year;
  const month = b.month;
  const startDate = `${year}-${String(month).padStart(2, '0')}-01`;
  const lastDay = new Date(year, month, 0).getDate();
  const endDate = `${year}-${String(month).padStart(2, '0')}-${String(lastDay).padStart(2, '0')}`;

  const dateInput = document.getElementById('expense-date');
  dateInput.min = startDate;
  dateInput.max = endDate;
  dateInput.classList.remove('is-invalid');

  // Default to today if current date falls within budget month/year, else use start of the month
  const today = new Date();
  const todayMonth = today.getMonth() + 1;
  const todayYear = today.getFullYear();

  if (todayYear === year && todayMonth === month) {
    const todayStr = `${todayYear}-${String(todayMonth).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
    dateInput.value = todayStr;
  } else {
    dateInput.value = startDate;
  }

  const dateHelp = document.getElementById('expense-date-help');
  if (dateHelp) {
    dateHelp.textContent = `Date must be within budget period: ${startDate} to ${endDate}`;
  }

  addExpenseModalInstance.show();
}

function openDeleteBudgetModal(id) {
  pendingDeleteBudgetId = id;
  deleteBudgetModalInstance.show();
}

async function handleCreateBudgetSubmit(e) {
  e.preventDefault();

  const categorySelect = document.getElementById('create-budget-category');
  const amountInput = document.getElementById('create-budget-amount');
  const monthSelect = document.getElementById('create-budget-month');
  const yearInput = document.getElementById('create-budget-year');

  const categoryId = categorySelect.value;
  const amountVal = parseFloat(amountInput.value);
  const monthVal = parseInt(monthSelect.value, 10);
  const yearVal = parseInt(yearInput.value, 10);

  let valid = true;
  if (!categoryId) {
    categorySelect.classList.add('is-invalid');
    valid = false;
  } else {
    categorySelect.classList.remove('is-invalid');
  }

  if (!amountVal || isNaN(amountVal) || amountVal <= 0) {
    amountInput.classList.add('is-invalid');
    valid = false;
  } else {
    amountInput.classList.remove('is-invalid');
  }

  if (!valid) return;

  const saveBtn = document.getElementById('save-create-budget-btn');
  saveBtn.disabled = true;

  try {
    await API.post('/budgets', {
      categoryId: Number(categoryId),
      amount: amountVal,
      month: monthVal,
      year: yearVal
    });

    showToast('Monthly budget created successfully', 'success');
    createBudgetModalInstance.hide();

    // Align period selector to newly created budget period and refresh
    document.getElementById('budget-select-month').value = monthVal;
    document.getElementById('budget-select-year').value = yearVal;
    await loadBudgets();
  } catch (err) {
    showToast(err.message || 'Failed to create budget', 'error');
  } finally {
    saveBtn.disabled = false;
  }
}

async function handleEditBudgetSubmit(e) {
  e.preventDefault();

  const id = document.getElementById('edit-budget-id').value;
  const amountInput = document.getElementById('edit-budget-amount');
  const amountVal = parseFloat(amountInput.value);

  if (!amountVal || isNaN(amountVal) || amountVal <= 0) {
    amountInput.classList.add('is-invalid');
    return;
  }
  amountInput.classList.remove('is-invalid');

  const saveBtn = document.getElementById('save-edit-budget-btn');
  saveBtn.disabled = true;

  try {
    // Sends { "amount": newAmount } to existing budget ID via PUT /api/budgets/{id}
    await API.put(`/budgets/${id}`, { amount: amountVal });
    showToast('Budget limit updated successfully', 'success');
    editBudgetModalInstance.hide();
    await loadBudgets();
  } catch (err) {
    showToast(err.message || 'Failed to update budget', 'error');
  } finally {
    saveBtn.disabled = false;
  }
}

function openEditTotalBudgetModal() {
  if (!currentBudgets || currentBudgets.length === 0) {
    showToast('No budgets exist for the selected month. Please create category budgets first.', 'warning');
    return;
  }

  const month = document.getElementById('budget-select-month').value;
  const year = document.getElementById('budget-select-year').value;

  document.getElementById('edit-total-period-display').textContent = `${getMonthName(month)} ${year}`;

  const currentTotal = currentBudgets.reduce((sum, b) => sum + Number(b.amount || 0), 0);
  document.getElementById('edit-total-current-display').textContent = formatCurrency(currentTotal);
  document.getElementById('edit-total-target-amount').value = currentTotal > 0 ? currentTotal.toFixed(2) : '';

  const tbody = document.getElementById('edit-total-categories-tbody');
  tbody.innerHTML = currentBudgets.map(b => `
    <tr>
      <td class="ps-3 fw-semibold text-dark">${escapeHtml(b.categoryName)}</td>
      <td class="text-end text-muted small">${formatCurrency(b.spent)}</td>
      <td class="text-end">
        <div class="input-group input-group-sm">
          <span class="input-group-text bg-light">₹</span>
          <input type="number" step="0.01" min="0.01" class="form-control text-end edit-total-cat-input fw-bold"
                 data-budget-id="${b.id}" data-category-name="${escapeHtml(b.categoryName)}"
                 value="${Number(b.amount).toFixed(2)}" required>
        </div>
      </td>
    </tr>
  `).join('');

  updateEditTotalAllocatedSum();
  editTotalBudgetModalInstance.show();
}

function updateEditTotalAllocatedSum() {
  const inputs = document.querySelectorAll('.edit-total-cat-input');
  let sum = 0;
  inputs.forEach(inp => {
    const val = parseFloat(inp.value);
    if (!isNaN(val) && val > 0) {
      sum += val;
    }
  });

  const sumDisplay = document.getElementById('edit-total-allocated-sum');
  if (sumDisplay) {
    sumDisplay.textContent = formatCurrency(sum);
  }

  const targetInput = document.getElementById('edit-total-target-amount');
  const indicator = document.getElementById('edit-total-diff-indicator');
  if (targetInput && indicator) {
    const targetVal = parseFloat(targetInput.value);
    if (!isNaN(targetVal) && targetVal > 0) {
      const diff = Math.round((targetVal - sum) * 100) / 100;
      if (Math.abs(diff) < 0.01) {
        indicator.innerHTML = '<span class="text-success fw-semibold"><i class="bi bi-check-circle-fill me-1"></i>Allocations match target total</span>';
      } else if (diff > 0) {
        indicator.innerHTML = `<span class="text-warning fw-semibold"><i class="bi bi-info-circle me-1"></i>${formatCurrency(diff)} remaining to allocate</span>`;
      } else {
        indicator.innerHTML = `<span class="text-danger fw-semibold"><i class="bi bi-exclamation-triangle me-1"></i>Allocations exceed target by ${formatCurrency(Math.abs(diff))}</span>`;
      }
    } else {
      indicator.innerHTML = '';
    }
  }
}

function handleDistributeTotalBudget() {
  const targetInput = document.getElementById('edit-total-target-amount');
  const targetVal = parseFloat(targetInput.value);

  if (isNaN(targetVal) || targetVal <= 0) {
    showToast('Please enter a valid target total budget greater than 0', 'warning');
    targetInput.focus();
    return;
  }

  const inputs = Array.from(document.querySelectorAll('.edit-total-cat-input'));
  if (inputs.length === 0) return;

  // Calculate current total of the categories to scale proportionally
  let currentTotal = 0;
  inputs.forEach(inp => {
    const val = parseFloat(inp.value) || 0;
    currentTotal += val;
  });

  if (currentTotal <= 0) {
    // Distribute equally
    const equalShare = Math.floor((targetVal / inputs.length) * 100) / 100;
    let distributedSum = 0;
    inputs.forEach((inp, idx) => {
      if (idx === inputs.length - 1) {
        const lastShare = Math.round((targetVal - distributedSum) * 100) / 100;
        inp.value = Math.max(lastShare, 0.01).toFixed(2);
      } else {
        inp.value = equalShare.toFixed(2);
        distributedSum += equalShare;
      }
    });
  } else {
    // Distribute proportionally
    let distributedSum = 0;
    inputs.forEach((inp, idx) => {
      if (idx === inputs.length - 1) {
        // Last item absorbs any rounding difference to ensure exact match
        const lastShare = Math.round((targetVal - distributedSum) * 100) / 100;
        inp.value = Math.max(lastShare, 0.01).toFixed(2);
      } else {
        const curVal = parseFloat(inp.value) || 0;
        const proportion = curVal / currentTotal;
        const share = Math.round(targetVal * proportion * 100) / 100;
        inp.value = Math.max(share, 0.01).toFixed(2);
        distributedSum += share;
      }
    });
  }

  updateEditTotalAllocatedSum();
  showToast(`Distributed ${formatCurrency(targetVal)} across ${inputs.length} categories`, 'info');
}

async function handleEditTotalBudgetSubmit(e) {
  e.preventDefault();

  const inputs = Array.from(document.querySelectorAll('.edit-total-cat-input'));
  if (inputs.length === 0) return;

  let valid = true;
  const batchRequests = [];

  inputs.forEach(inp => {
    const val = parseFloat(inp.value);
    if (isNaN(val) || val <= 0) {
      inp.classList.add('is-invalid');
      valid = false;
    } else {
      inp.classList.remove('is-invalid');
      batchRequests.push({
        id: Number(inp.dataset.budgetId),
        amount: val
      });
    }
  });

  if (!valid) {
    showToast('All category budget amounts must be positive numbers', 'error');
    return;
  }

  const saveBtn = document.getElementById('save-total-budget-btn');
  saveBtn.disabled = true;

  try {
    await API.put('/budgets/batch', batchRequests);
    showToast('Total monthly budget updated successfully', 'success');
    editTotalBudgetModalInstance.hide();
    await loadBudgets();
  } catch (err) {
    showToast(err.message || 'Failed to update total monthly budget', 'error');
  } finally {
    saveBtn.disabled = false;
  }
}

async function handleAddExpenseSubmit(e) {
  e.preventDefault();

  const categoryId = document.getElementById('expense-category-id').value;
  const categoryName = document.getElementById('expense-category-name-display').textContent;
  const amountInput = document.getElementById('expense-amount');
  const dateInput = document.getElementById('expense-date');
  const descInput = document.getElementById('expense-description');

  const amountVal = parseFloat(amountInput.value);
  const dateVal = dateInput.value;
  const descVal = descInput.value ? descInput.value.trim() : '';

  let valid = true;
  if (!amountVal || isNaN(amountVal) || amountVal <= 0) {
    amountInput.classList.add('is-invalid');
    valid = false;
  } else {
    amountInput.classList.remove('is-invalid');
  }

  if (!dateVal || (dateInput.min && dateVal < dateInput.min) || (dateInput.max && dateVal > dateInput.max)) {
    dateInput.classList.add('is-invalid');
    valid = false;
  } else {
    dateInput.classList.remove('is-invalid');
  }

  if (!valid) return;

  const saveBtn = document.getElementById('save-expense-btn');
  saveBtn.disabled = true;

  try {
    // Regular transaction creation via POST /api/transactions
    await API.post('/transactions', {
      amount: amountVal,
      type: 'EXPENSE',
      categoryId: Number(categoryId),
      transactionDate: dateVal,
      description: descVal || `Expense for ${categoryName}`
    });

    showToast(`Expense of ${formatCurrency(amountVal)} recorded for ${categoryName}`, 'success');
    addExpenseModalInstance.hide();
    await loadBudgets();
  } catch (err) {
    showToast(err.message || 'Failed to record expense', 'error');
  } finally {
    saveBtn.disabled = false;
  }
}

async function handleBudgetDeleteConfirm() {
  if (!pendingDeleteBudgetId) return;

  const btn = document.getElementById('confirm-budget-delete-btn');
  btn.disabled = true;

  try {
    await API.delete(`/budgets/${pendingDeleteBudgetId}`);
    deleteBudgetModalInstance.hide();
    showToast('Budget deleted successfully (existing transactions remain intact)', 'success');
    await loadBudgets();
  } catch (err) {
    showToast(err.message || 'Failed to delete budget', 'error');
  } finally {
    btn.disabled = false;
    pendingDeleteBudgetId = null;
  }
}
