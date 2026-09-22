/**
 * FinTrack Transactions Page Logic
 */

let allCategories = [];
let currentTransactions = [];
let currentPage = 0;
let totalPages = 1;
let totalElements = 0;

let transactionModalInstance = null;
let viewDetailModalInstance = null;
let deleteConfirmModalInstance = null;
let pendingDeleteId = null;

document.addEventListener('DOMContentLoaded', async () => {
  if (!Auth.requireAuth()) return;

  transactionModalInstance = new bootstrap.Modal(document.getElementById('transactionModal'));
  viewDetailModalInstance = new bootstrap.Modal(document.getElementById('viewDetailModal'));
  deleteConfirmModalInstance = new bootstrap.Modal(document.getElementById('deleteConfirmModal'));

  await loadCategories();
  await loadTransactions();

  setupEventListeners();

  // If redirected with ?action=new, open add modal immediately
  const params = new URLSearchParams(window.location.search);
  if (params.get('action') === 'new') {
    openAddModal();
  }
});

async function loadCategories() {
  try {
    const res = await API.get('/categories');
    allCategories = (res && res.data) ? res.data : [];

    const filterCatSelect = document.getElementById('filter-category');
    if (filterCatSelect) {
      filterCatSelect.innerHTML = '<option value="">All Categories</option>' +
        allCategories.map(c => `<option value="${c.id}">${escapeHtml(c.name)} (${c.type})</option>`).join('');
    }
  } catch (err) {
    console.error('Failed to load categories', err);
  }
}

function updateModalCategoryDropdown(type, selectedCategoryId = null) {
  const modalCatSelect = document.getElementById('tx-category');
  if (!modalCatSelect) return;

  const filtered = allCategories.filter(c => c.type === type);
  modalCatSelect.innerHTML = '<option value="">Select Category...</option>' +
    filtered.map(c => `<option value="${c.id}" ${c.id === selectedCategoryId ? 'selected' : ''}>${escapeHtml(c.name)}</option>`).join('');
}

function getFilterParams() {
  const search = document.getElementById('filter-search').value.trim();
  const type = document.getElementById('filter-type').value;
  const categoryId = document.getElementById('filter-category').value;
  const startDate = document.getElementById('filter-start-date').value;
  const endDate = document.getElementById('filter-end-date').value;

  const sortValue = document.getElementById('sort-by').value;
  const [sortBy, sortDir] = sortValue.split('-');

  const pageSizeElem = document.getElementById('page-size-select');
  const size = pageSizeElem ? Number(pageSizeElem.value) : 10;

  return {
    search: search || undefined,
    type: type || undefined,
    categoryId: categoryId || undefined,
    startDate: startDate || undefined,
    endDate: endDate || undefined,
    sortBy,
    sortDir,
    page: currentPage,
    size
  };
}

async function loadTransactions(resetPage = false) {
  if (resetPage) {
    currentPage = 0;
  }

  const tbody = document.getElementById('transactions-tbody');
  if (!tbody) return;

  tbody.innerHTML = `
    <tr>
      <td colspan="7" class="text-center text-muted py-5">
        <span class="spinner-border spinner-border-sm me-2"></span> Loading transactions...
      </td>
    </tr>
  `;

  const params = getFilterParams();

  try {
    const res = await API.get('/transactions', params);
    if (!res || !res.data) {
      tbody.innerHTML = `<tr><td colspan="7" class="text-center text-muted py-4">No data received.</td></tr>`;
      return;
    }

    const pageData = res.data;
    currentTransactions = pageData.content || [];
    currentPage = pageData.page || 0;
    totalPages = pageData.totalPages || 1;
    totalElements = pageData.totalElements !== undefined ? pageData.totalElements : currentTransactions.length;

    // Update Filter Summary Cards
    const incElem = document.getElementById('summary-filtered-income');
    const expElem = document.getElementById('summary-filtered-expenses');
    const netElem = document.getElementById('summary-filtered-net');

    const incVal = pageData.filteredIncome !== undefined ? Number(pageData.filteredIncome) : 0;
    const expVal = pageData.filteredExpense !== undefined ? Number(pageData.filteredExpense) : 0;
    const netVal = pageData.filteredNet !== undefined ? Number(pageData.filteredNet) : (incVal - expVal);

    if (incElem) incElem.textContent = formatCurrency(incVal);
    if (expElem) expElem.textContent = formatCurrency(expVal);
    if (netElem) {
      netElem.textContent = (netVal >= 0 ? '+' : '') + formatCurrency(netVal);
      netElem.className = netVal >= 0 ? 'fw-bold text-success mb-0 mt-1' : 'fw-bold text-danger mb-0 mt-1';
    }

    renderTransactionsTable(currentTransactions, params);
    renderPaginationControls();
  } catch (err) {
    tbody.innerHTML = `
      <tr>
        <td colspan="7" class="text-center text-danger py-4">Failed to load transactions.</td>
      </tr>
    `;
  }
}

function renderTransactionsTable(list, filterParams) {
  const tbody = document.getElementById('transactions-tbody');
  const statsText = document.getElementById('filter-stats-text');

  const hasFilters = !!(filterParams.search || filterParams.type || filterParams.categoryId || filterParams.startDate || filterParams.endDate);

  if (statsText) {
    statsText.textContent = `Total matching: ${totalElements} transaction${totalElements === 1 ? '' : 's'}`;
  }

  if (list.length === 0) {
    if (hasFilters) {
      tbody.innerHTML = `
        <tr>
          <td colspan="7" class="text-center text-muted py-5">
            <i class="bi bi-funnel fs-2 opacity-50 d-block mb-2"></i>
            <h6 class="fw-semibold">No Transactions Match Filter</h6>
            <p class="small text-muted mb-3">Try adjusting or clearing your filters to see more results.</p>
            <button class="btn btn-outline-secondary btn-sm" onclick="resetAllFilters()">
              <i class="bi bi-arrow-counterclockwise me-1"></i> Reset Filters
            </button>
          </td>
        </tr>
      `;
    } else {
      tbody.innerHTML = `
        <tr>
          <td colspan="7" class="text-center text-muted py-5">
            <i class="bi bi-inbox fs-2 opacity-50 d-block mb-2"></i>
            <h6 class="fw-semibold">No Transactions Yet</h6>
            <p class="small text-muted mb-3">Record your first income or expense transaction to start tracking.</p>
            <button class="btn btn-fintrack-primary btn-sm" onclick="openAddModal()">
              <i class="bi bi-plus-lg me-1"></i> Add Transaction
            </button>
          </td>
        </tr>
      `;
    }
    return;
  }

  tbody.innerHTML = list.map(tx => {
    const isIncome = tx.type === 'INCOME';
    const amountSign = isIncome ? '+' : '-';
    const amountClass = isIncome ? 'text-success fw-bold' : 'text-danger fw-bold';

    return `
      <tr>
        <td class="text-muted small">#${tx.id}</td>
        <td>${formatDate(tx.transactionDate)}</td>
        <td>
          <span class="fw-semibold text-dark">${escapeHtml(tx.description || 'No description')}</span>
        </td>
        <td>
          <span class="badge ${isIncome ? 'badge-income' : 'badge-expense'}">${escapeHtml(tx.categoryName)}</span>
        </td>
        <td>
          <span class="badge ${isIncome ? 'bg-success-subtle text-success border border-success-subtle' : 'bg-danger-subtle text-danger border border-danger-subtle'}">
            ${tx.type}
          </span>
        </td>
        <td class="text-end ${amountClass}">
          ${amountSign}${formatCurrency(tx.amount)}
        </td>
        <td class="text-center">
          <div class="btn-group btn-group-sm">
            <button class="btn btn-outline-secondary" onclick="viewTransaction(${tx.id})" title="View Details">
              <i class="bi bi-eye"></i>
            </button>
            <button class="btn btn-outline-primary" onclick="openEditModal(${tx.id})" title="Edit">
              <i class="bi bi-pencil"></i>
            </button>
            <button class="btn btn-outline-danger" onclick="openDeleteModal(${tx.id})" title="Delete">
              <i class="bi bi-trash"></i>
            </button>
          </div>
        </td>
      </tr>
    `;
  }).join('');
}

function renderPaginationControls() {
  const infoElem = document.getElementById('pagination-info');
  const controlsElem = document.getElementById('pagination-controls');

  const pageSizeElem = document.getElementById('page-size-select');
  const size = pageSizeElem ? Number(pageSizeElem.value) : 10;

  const startIdx = totalElements === 0 ? 0 : (currentPage * size + 1);
  const endIdx = Math.min((currentPage + 1) * size, totalElements);

  if (infoElem) {
    infoElem.textContent = `Showing ${startIdx}–${endIdx} of ${totalElements} transactions`;
  }

  if (!controlsElem) return;

  if (totalPages <= 1) {
    controlsElem.innerHTML = '';
    return;
  }

  let html = '';

  // Previous button
  const prevDisabled = currentPage === 0 ? 'disabled' : '';
  html += `
    <li class="page-item ${prevDisabled}">
      <button class="page-link" onclick="goToPage(${currentPage - 1})" aria-label="Previous">
        <i class="bi bi-chevron-left"></i>
      </button>
    </li>
  `;

  // Page pill numbers (window of 5 pages)
  let startPage = Math.max(0, currentPage - 2);
  let endPage = Math.min(totalPages - 1, startPage + 4);
  if (endPage - startPage < 4) {
    startPage = Math.max(0, endPage - 4);
  }

  for (let p = startPage; p <= endPage; p++) {
    const activeClass = p === currentPage ? 'active' : '';
    html += `
      <li class="page-item ${activeClass}">
        <button class="page-link" onclick="goToPage(${p})">${p + 1}</button>
      </li>
    `;
  }

  // Next button
  const nextDisabled = (currentPage >= totalPages - 1) ? 'disabled' : '';
  html += `
    <li class="page-item ${nextDisabled}">
      <button class="page-link" onclick="goToPage(${currentPage + 1})" aria-label="Next">
        <i class="bi bi-chevron-right"></i>
      </button>
    </li>
  `;

  controlsElem.innerHTML = html;
}

function goToPage(page) {
  if (page < 0 || page >= totalPages) return;
  currentPage = page;
  loadTransactions(false);
}

function resetAllFilters() {
  document.getElementById('filter-search').value = '';
  document.getElementById('filter-type').value = '';
  document.getElementById('filter-category').value = '';
  document.getElementById('filter-start-date').value = '';
  document.getElementById('filter-end-date').value = '';
  document.getElementById('sort-by').value = 'transactionDate-desc';
  loadTransactions(true);
}

function setupEventListeners() {
  // Filter form triggers
  document.getElementById('filter-search').addEventListener('input', debounce(() => loadTransactions(true), 300));
  document.getElementById('filter-type').addEventListener('change', () => loadTransactions(true));
  document.getElementById('filter-category').addEventListener('change', () => loadTransactions(true));
  document.getElementById('filter-start-date').addEventListener('change', () => loadTransactions(true));
  document.getElementById('filter-end-date').addEventListener('change', () => loadTransactions(true));
  document.getElementById('sort-by').addEventListener('change', () => loadTransactions(true));

  const pageSizeElem = document.getElementById('page-size-select');
  if (pageSizeElem) {
    pageSizeElem.addEventListener('change', () => loadTransactions(true));
  }

  // Reset Filters Button
  document.getElementById('btn-reset-filters').addEventListener('click', resetAllFilters);

  // Add Transaction Trigger
  document.getElementById('btn-add-transaction').addEventListener('click', openAddModal);

  // Radio button change in modal (Expense vs Income)
  document.querySelectorAll('input[name="tx-type"]').forEach(radio => {
    radio.addEventListener('change', (e) => {
      updateModalCategoryDropdown(e.target.value);
    });
  });

  // Modal Form Submission
  document.getElementById('transaction-form').addEventListener('submit', handleFormSubmit);

  // Delete Confirmation
  document.getElementById('confirm-delete-btn').addEventListener('click', handleDeleteConfirm);

  // Export to CSV
  document.getElementById('export-csv-btn').addEventListener('click', exportToCSV);
}

function openAddModal() {
  document.getElementById('transactionModalTitle').textContent = 'Add Transaction';
  document.getElementById('tx-id').value = '';
  document.getElementById('tx-amount').value = '';
  document.getElementById('tx-description').value = '';
  document.getElementById('tx-date').value = new Date().toISOString().split('T')[0];

  document.getElementById('tx-type-expense').checked = true;
  updateModalCategoryDropdown('EXPENSE');

  transactionModalInstance.show();
}

function openEditModal(id) {
  const tx = currentTransactions.find(t => t.id === id);
  if (!tx) return;

  document.getElementById('transactionModalTitle').textContent = 'Edit Transaction';
  document.getElementById('tx-id').value = tx.id;
  document.getElementById('tx-amount').value = tx.amount;
  document.getElementById('tx-description').value = tx.description || '';
  document.getElementById('tx-date').value = tx.transactionDate;

  if (tx.type === 'INCOME') {
    document.getElementById('tx-type-income').checked = true;
    updateModalCategoryDropdown('INCOME', tx.categoryId);
  } else {
    document.getElementById('tx-type-expense').checked = true;
    updateModalCategoryDropdown('EXPENSE', tx.categoryId);
  }

  transactionModalInstance.show();
}

function formatDetailedDate(dateStr) {
  if (!dateStr) return 'N/A';
  const parts = dateStr.split('-');
  if (parts.length === 3) {
    const d = new Date(parts[0], parts[1] - 1, parts[2]);
    return d.toLocaleDateString('en-GB', { day: '2-digit', month: 'long', year: 'numeric' });
  }
  return dateStr;
}

function formatDetailedTimestamp(dateTimeStr) {
  if (!dateTimeStr) return 'N/A';
  const d = new Date(dateTimeStr);
  if (isNaN(d.getTime())) return dateTimeStr.replace('T', ' ').substring(0, 19);
  return d.toLocaleDateString('en-GB', {
    day: '2-digit',
    month: 'long',
    year: 'numeric'
  }) + ', ' + d.toLocaleTimeString('en-US', {
    hour: '2-digit',
    minute: '2-digit',
    hour12: true
  });
}

async function viewTransaction(id) {
  try {
    const res = await API.get(`/transactions/${id}`);
    const tx = res.data;

    document.getElementById('detail-id').textContent = `#${tx.id}`;
    document.getElementById('detail-category').textContent = `${tx.categoryName} (${tx.type})`;
    document.getElementById('detail-date').textContent = formatDetailedDate(tx.transactionDate);
    document.getElementById('detail-description').textContent = tx.description || 'None provided';
    document.getElementById('detail-created-at').textContent = formatDetailedTimestamp(tx.createdAt);

    const isIncome = tx.type === 'INCOME';
    const detailBadge = document.getElementById('detail-badge');
    detailBadge.className = `badge ${isIncome ? 'badge-income' : 'badge-expense'}`;
    detailBadge.textContent = tx.type;

    const detailAmount = document.getElementById('detail-amount');
    detailAmount.className = `fw-bold mb-0 ${isIncome ? 'text-success' : 'text-danger'}`;
    detailAmount.textContent = (isIncome ? '+' : '-') + formatCurrency(tx.amount);

    viewDetailModalInstance.show();
  } catch (err) {
    showToast('Failed to load transaction details', 'error');
  }
}

function openDeleteModal(id) {
  pendingDeleteId = id;
  deleteConfirmModalInstance.show();
}

async function handleDeleteConfirm() {
  if (!pendingDeleteId) return;

  const btn = document.getElementById('confirm-delete-btn');
  btn.disabled = true;

  try {
    await API.delete(`/transactions/${pendingDeleteId}`);
    deleteConfirmModalInstance.hide();
    showToast('Transaction deleted successfully', 'success');
    loadTransactions();
  } catch (err) {
    showToast(err.message || 'Failed to delete transaction', 'error');
  } finally {
    btn.disabled = false;
    pendingDeleteId = null;
  }
}

async function handleFormSubmit(e) {
  e.preventDefault();

  const id = document.getElementById('tx-id').value;
  const amount = document.getElementById('tx-amount').value;
  const type = document.querySelector('input[name="tx-type"]:checked').value;
  const categoryId = document.getElementById('tx-category').value;
  const transactionDate = document.getElementById('tx-date').value;
  const description = document.getElementById('tx-description').value.trim();

  let valid = true;
  if (!amount || Number(amount) <= 0) {
    document.getElementById('tx-amount').classList.add('is-invalid');
    valid = false;
  } else {
    document.getElementById('tx-amount').classList.remove('is-invalid');
  }

  if (!categoryId) {
    document.getElementById('tx-category').classList.add('is-invalid');
    valid = false;
  } else {
    document.getElementById('tx-category').classList.remove('is-invalid');
  }

  if (!transactionDate) {
    document.getElementById('tx-date').classList.add('is-invalid');
    valid = false;
  } else {
    document.getElementById('tx-date').classList.remove('is-invalid');
  }

  if (!valid) return;

  const payload = {
    amount: Number(amount),
    type,
    categoryId: Number(categoryId),
    transactionDate,
    description: description || null
  };

  const submitBtn = document.getElementById('save-tx-btn');
  submitBtn.disabled = true;

  try {
    if (id) {
      await API.put(`/transactions/${id}`, payload);
      showToast('Transaction updated successfully', 'success');
    } else {
      await API.post('/transactions', payload);
      showToast('Transaction added successfully', 'success');
    }

    transactionModalInstance.hide();
    loadTransactions();
  } catch (err) {
    showToast(err.message || 'Failed to save transaction', 'error');
  } finally {
    submitBtn.disabled = false;
  }
}

async function exportToCSV() {
  const exportBtn = document.getElementById('export-csv-btn');
  exportBtn.disabled = true;
  const originalHtml = exportBtn.innerHTML;
  exportBtn.innerHTML = `<span class="spinner-border spinner-border-sm me-1"></span> Exporting...`;

  try {
    const params = getFilterParams();
    delete params.page;
    delete params.size;

    const res = await API.get('/transactions/all', params);
    const transactionsToExport = (res && res.data) ? res.data : [];

    if (transactionsToExport.length === 0) {
      showToast('No transactions match the selected filters to export', 'warning');
      return;
    }

    const headers = ['Transaction ID', 'Date', 'Type', 'Category', 'Description', 'Amount (INR)', 'Recorded Timestamp'];
    const rows = transactionsToExport.map(t => [
      t.id,
      t.transactionDate,
      t.type,
      `"${(t.categoryName || '').replace(/"/g, '""')}"`,
      `"${(t.description || '').replace(/"/g, '""')}"`,
      t.amount,
      `"${(t.createdAt || '').replace('T', ' ')}"`
    ]);

    const csvContent = [headers.join(','), ...rows.map(r => r.join(','))].join('\r\n');
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);

    const a = document.createElement('a');
    a.href = url;
    a.download = `fintrack_transactions_${new Date().toISOString().split('T')[0]}.csv`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
    showToast(`Exported ${transactionsToExport.length} transactions successfully`, 'success');
  } catch (err) {
    showToast('Failed to export transactions to CSV', 'error');
  } finally {
    exportBtn.disabled = false;
    exportBtn.innerHTML = originalHtml;
  }
}

function debounce(fn, delay) {
  let timeout;
  return (...args) => {
    clearTimeout(timeout);
    timeout = setTimeout(() => fn(...args), delay);
  };
}
