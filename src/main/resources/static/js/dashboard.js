/**
 * FinTrack Dashboard Logic
 */

document.addEventListener('DOMContentLoaded', async () => {
  if (!Auth.requireAuth()) return;

  await Promise.all([
    loadSummary(),
    loadMonthlyChart(),
    loadCategoryChart(),
    loadRecentTransactions(),
    loadBudgetUtilization()
  ]);
});

let monthlyChartInstance = null;
let categoryChartInstance = null;

async function loadSummary() {
  try {
    const res = await API.get('/dashboard/summary');
    if (!res || !res.data) return;

    const data = res.data;
    document.getElementById('stat-total-income').textContent = formatCurrency(data.totalIncome);
    document.getElementById('stat-total-expenses').textContent = formatCurrency(data.totalExpenses);
    document.getElementById('stat-balance').textContent = formatCurrency(data.balance);

    document.getElementById('stat-month-income').textContent = `This Month: ${formatCurrency(data.currentMonthIncome)}`;
    document.getElementById('stat-month-expenses').textContent = `This Month: ${formatCurrency(data.currentMonthExpenses)}`;

    document.getElementById('stat-top-category').textContent = data.highestSpendingCategory || 'None';
    document.getElementById('stat-top-amount').textContent = `${formatCurrency(data.highestSpendingAmount)} spent`;
  } catch (err) {
    console.error('Failed to load summary', err);
    showToast('Failed to load summary metrics', 'error');
  }
}

async function loadMonthlyChart() {
  const canvas = document.getElementById('monthlyTrendChart');
  if (!canvas) return;

  try {
    const res = await API.get('/dashboard/monthly', { months: 6 });
    const records = (res && res.data) ? res.data : [];

    const labels = records.map(r => r.monthName);
    const incomeData = records.map(r => Number(r.income));
    const expenseData = records.map(r => Number(r.expense));

    if (monthlyChartInstance) {
      monthlyChartInstance.destroy();
    }

    const ctx = canvas.getContext('2d');
    monthlyChartInstance = new Chart(ctx, {
      type: 'bar',
      data: {
        labels,
        datasets: [
          {
            label: 'Income (₹)',
            data: incomeData,
            backgroundColor: '#10b981',
            borderRadius: 6,
            barPercentage: 0.6,
          },
          {
            label: 'Expenses (₹)',
            data: expenseData,
            backgroundColor: '#f43f5e',
            borderRadius: 6,
            barPercentage: 0.6,
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: {
            position: 'top',
            labels: { font: { family: 'Inter', size: 12 } }
          },
          tooltip: {
            callbacks: {
              label: (context) => `${context.dataset.label}: ₹${context.raw.toLocaleString('en-IN')}`
            }
          }
        },
        scales: {
          x: { grid: { display: false } },
          y: {
            beginAtZero: true,
            ticks: {
              callback: (value) => '₹' + (value >= 1000 ? (value / 1000) + 'k' : value)
            }
          }
        }
      }
    });
  } catch (err) {
    console.error('Failed to load monthly chart', err);
  }
}

async function loadCategoryChart() {
  const canvas = document.getElementById('categoryChart');
  const emptyContainer = document.getElementById('category-chart-empty');
  if (!canvas) return;

  try {
    const now = new Date();
    const res = await API.get('/dashboard/categories', {
      month: now.getMonth() + 1,
      year: now.getFullYear()
    });

    const categories = (res && res.data) ? res.data : [];

    if (categories.length === 0) {
      canvas.style.display = 'none';
      if (emptyContainer) emptyContainer.classList.remove('d-none');
      return;
    }

    canvas.style.display = 'block';
    if (emptyContainer) emptyContainer.classList.add('d-none');

    const labels = categories.map(c => c.categoryName);
    const dataValues = categories.map(c => Number(c.amount));

    const colorPalette = [
      '#2563eb', '#10b981', '#f59e0b', '#f43f5e', '#8b5cf6',
      '#06b6d4', '#ec4899', '#84cc16', '#64748b'
    ];

    if (categoryChartInstance) {
      categoryChartInstance.destroy();
    }

    const ctx = canvas.getContext('2d');
    categoryChartInstance = new Chart(ctx, {
      type: 'doughnut',
      data: {
        labels,
        datasets: [{
          data: dataValues,
          backgroundColor: colorPalette.slice(0, labels.length),
          borderWidth: 2,
          borderColor: '#ffffff',
          hoverOffset: 6
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        cutout: '65%',
        plugins: {
          legend: {
            position: 'bottom',
            labels: { boxWidth: 12, font: { family: 'Inter', size: 11 } }
          },
          tooltip: {
            callbacks: {
              label: (context) => {
                const val = context.raw;
                const pct = categories[context.dataIndex]?.percentage || 0;
                return ` ${context.label}: ₹${val.toLocaleString('en-IN')} (${pct}%)`;
              }
            }
          }
        }
      }
    });
  } catch (err) {
    console.error('Failed to load category chart', err);
  }
}

async function loadRecentTransactions() {
  const tbody = document.getElementById('recent-transactions-tbody');
  if (!tbody) return;

  try {
    const res = await API.get('/transactions', {
      sortBy: 'transactionDate',
      sortDir: 'desc'
    });

    const list = (res && res.data) ? res.data.slice(0, 5) : [];

    if (list.length === 0) {
      tbody.innerHTML = `
        <tr>
          <td colspan="4" class="text-center text-muted py-4">
            No transactions found. <a href="transactions.html" class="text-primary">Add your first transaction</a>
          </td>
        </tr>
      `;
      return;
    }

    tbody.innerHTML = list.map(tx => {
      const isIncome = tx.type === 'INCOME';
      const amountSign = isIncome ? '+' : '-';
      const amountClass = isIncome ? 'text-success fw-bold' : 'text-danger fw-bold';

      return `
        <tr>
          <td>
            <div class="fw-semibold text-truncate" style="max-width: 200px;">${escapeHtml(tx.description || 'No description')}</div>
          </td>
          <td>
            <span class="badge ${isIncome ? 'badge-income' : 'badge-expense'}">${escapeHtml(tx.categoryName)}</span>
          </td>
          <td class="text-muted small">${formatDate(tx.transactionDate)}</td>
          <td class="text-end ${amountClass}">
            ${amountSign}${formatCurrency(tx.amount)}
          </td>
        </tr>
      `;
    }).join('');
  } catch (err) {
    tbody.innerHTML = `
      <tr>
        <td colspan="4" class="text-center text-danger py-4">Failed to load recent transactions.</td>
      </tr>
    `;
  }
}

async function loadBudgetUtilization() {
  const container = document.getElementById('budget-widget-container');
  if (!container) return;

  try {
    const now = new Date();
    const res = await API.get('/budgets', {
      month: now.getMonth() + 1,
      year: now.getFullYear()
    });

    const budgets = (res && res.data) ? res.data : [];

    if (budgets.length === 0) {
      container.innerHTML = `
        <div class="text-center text-muted py-4">
          <i class="bi bi-wallet-fill fs-2 opacity-50 mb-2"></i>
          <p class="small mb-2">No active budgets for this month.</p>
          <a href="budgets.html" class="btn btn-sm btn-outline-primary">Set Up Budget</a>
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
        statusText = 'Warning (75-90%)';
      } else if (b.status === 'CRITICAL') {
        statusBadge = 'status-critical';
        progressClass = 'progress-critical';
        statusText = 'Critical (>90%)';
      } else if (b.status === 'EXCEEDED') {
        statusBadge = 'status-exceeded';
        progressClass = 'progress-exceeded';
        statusText = 'Exceeded (>100%)';
      }

      const clampedPercent = Math.min(b.utilization, 100);

      return `
        <div class="mb-3 pb-2 border-bottom last-no-border">
          <div class="d-flex justify-content-between align-items-center mb-1">
            <span class="fw-semibold">${escapeHtml(b.categoryName)}</span>
            <span class="badge ${statusBadge}">${statusText} (${b.utilization}%)</span>
          </div>
          <div class="progress ${progressClass} mb-1" style="height: 8px;">
            <div class="progress-bar" role="progressbar" style="width: ${clampedPercent}%"
                 aria-valuenow="${clampedPercent}" aria-valuemin="0" aria-valuemax="100"></div>
          </div>
          <div class="d-flex justify-content-between text-muted small">
            <span>Spent: ${formatCurrency(b.spent)}</span>
            <span>Budget: ${formatCurrency(b.amount)}</span>
          </div>
        </div>
      `;
    }).join('');
  } catch (err) {
    container.innerHTML = `<div class="text-danger small py-3 text-center">Failed to load budgets.</div>`;
  }
}
