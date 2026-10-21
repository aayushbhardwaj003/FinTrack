/**
 * FinTrack Dashboard Logic
 */

let monthlyChartInstance = null;
let categoryChartInstance = null;

document.addEventListener('DOMContentLoaded', async () => {
  if (!Auth.requireAuth()) return;

  const periodSelect = document.getElementById('dashboard-period-select');
  if (periodSelect) {
    periodSelect.addEventListener('change', () => {
      const selectedPeriod = periodSelect.value;
      refreshPeriodData(selectedPeriod);
    });
  }

  const initialPeriod = periodSelect ? periodSelect.value : 'THIS_MONTH';

  await Promise.all([
    loadSummary(initialPeriod),
    loadMonthlyChart(),
    loadCategoryChart(initialPeriod),
    loadFinancialInsights(initialPeriod),
    loadRecentTransactions(),
    loadBudgetUtilization()
  ]);
});

async function refreshPeriodData(period) {
  await Promise.all([
    loadSummary(period),
    loadCategoryChart(period),
    loadFinancialInsights(period)
  ]);
}

async function loadSummary(period = 'THIS_MONTH') {
  try {
    const res = await API.get('/dashboard/summary', { period });
    if (!res || !res.data) return;

    const data = res.data;
    const periodLabel = data.periodLabel || 'This Period';

    // Primary metrics for the selected period
    const income = (data.totalIncome !== undefined && data.totalIncome !== null) ? data.totalIncome : (data.periodIncome || 0);
    const expenses = (data.totalExpenses !== undefined && data.totalExpenses !== null) ? data.totalExpenses : (data.periodExpenses || 0);
    const netBalance = (data.netBalance !== undefined && data.netBalance !== null) ? data.netBalance : ((data.balance !== undefined && data.balance !== null) ? data.balance : (data.periodNet || 0));

    document.getElementById('stat-total-income').textContent = formatCurrency(income);
    document.getElementById('stat-total-expenses').textContent = formatCurrency(expenses);
    document.getElementById('stat-balance').textContent = formatCurrency(netBalance);

    // Period indicator labels on cards
    const periodIncElem = document.getElementById('stat-period-income');
    if (periodIncElem) {
      periodIncElem.textContent = periodLabel;
    }

    const periodExpElem = document.getElementById('stat-period-expenses');
    if (periodExpElem) {
      periodExpElem.textContent = periodLabel;
    }

    const balanceSubElem = document.getElementById('stat-balance-sub');
    if (balanceSubElem) {
      balanceSubElem.textContent = `Income − Expenses (${periodLabel})`;
    }

    // Top category in the selected period (or "None" / ₹0.00 if no expenses)
    const topCatElem = document.getElementById('stat-top-category');
    if (topCatElem) {
      topCatElem.textContent = data.highestSpendingCategory || 'None';
    }

    const topAmtElem = document.getElementById('stat-top-amount');
    if (topAmtElem) {
      const topAmount = data.highestSpendingAmount || 0;
      topAmtElem.textContent = `${formatCurrency(topAmount)} in period`;
    }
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

async function loadCategoryChart(period = 'THIS_MONTH') {
  const canvas = document.getElementById('categoryChart');
  const emptyContainer = document.getElementById('category-chart-empty');
  const badgeElem = document.getElementById('category-chart-period-badge');
  if (!canvas) return;

  try {
    const res = await API.get('/dashboard/categories', { period });
    const categories = (res && res.data) ? res.data : [];

    const periodSelect = document.getElementById('dashboard-period-select');
    if (badgeElem && periodSelect) {
      badgeElem.textContent = periodSelect.options[periodSelect.selectedIndex].text;
    }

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

async function loadFinancialInsights(period = 'THIS_MONTH') {
  const container = document.getElementById('financial-insights-container');
  const labelElem = document.getElementById('insights-period-label');
  if (!container) return;

  try {
    const periodSelect = document.getElementById('dashboard-period-select');
    if (labelElem && periodSelect) {
      labelElem.textContent = periodSelect.options[periodSelect.selectedIndex].text;
    }

    const res = await API.get('/dashboard/insights', { period });
    const insights = (res && res.data) ? res.data : [];

    if (insights.length === 0) {
      container.innerHTML = `
        <div class="col-12 text-center text-muted py-3">
          <p class="small mb-0">Record more transactions and budgets to generate intelligent financial insights.</p>
        </div>
      `;
      return;
    }

    container.innerHTML = insights.map(item => {
      let borderClass = 'border-primary-subtle';
      let bgClass = 'bg-light';
      let iconColor = 'text-primary';
      let badgeHtml = '<span class="badge bg-primary-subtle text-primary border border-primary-subtle">Info</span>';

      if (item.type === 'ALERT') {
        borderClass = 'border-danger-subtle';
        bgClass = 'bg-danger-subtle bg-opacity-25';
        iconColor = 'text-danger';
        badgeHtml = '<span class="badge bg-danger text-white">Alert</span>';
      } else if (item.type === 'WARNING') {
        borderClass = 'border-warning-subtle';
        bgClass = 'bg-warning-subtle bg-opacity-25';
        iconColor = 'text-warning';
        badgeHtml = '<span class="badge bg-warning text-dark">Warning</span>';
      } else if (item.type === 'SUCCESS') {
        borderClass = 'border-success-subtle';
        bgClass = 'bg-success-subtle bg-opacity-25';
        iconColor = 'text-success';
        badgeHtml = '<span class="badge bg-success text-white">Healthy</span>';
      }

      return `
        <div class="col-md-6 col-lg-4">
          <div class="p-3 rounded border ${borderClass} ${bgClass} h-100 d-flex flex-column justify-content-between shadow-xs">
            <div>
              <div class="d-flex justify-content-between align-items-center mb-2">
                <span class="d-inline-flex align-items-center gap-2 fw-bold text-dark small">
                  <i class="bi ${escapeHtml(item.icon || 'bi-info-circle')} ${iconColor} fs-5"></i>
                  ${escapeHtml(item.title)}
                </span>
                ${badgeHtml}
              </div>
              <p class="small text-muted mb-0 lh-sm">${escapeHtml(item.message)}</p>
            </div>
          </div>
        </div>
      `;
    }).join('');
  } catch (err) {
    console.error('Failed to load insights', err);
    container.innerHTML = `<div class="col-12 text-muted small py-2 text-center">Unable to load insights.</div>`;
  }
}

async function loadRecentTransactions() {
  const tbody = document.getElementById('recent-transactions-tbody');
  if (!tbody) return;

  try {
    const res = await API.get('/transactions', {
      sortBy: 'transactionDate',
      sortDir: 'desc',
      page: 0,
      size: 5
    });

    let rawList = [];
    if (res && res.data) {
      if (Array.isArray(res.data.content)) {
        rawList = res.data.content;
      } else if (Array.isArray(res.data)) {
        rawList = res.data;
      }
    }

    const list = rawList.slice(0, 5);

    if (list.length === 0) {
      tbody.innerHTML = `
        <tr>
          <td colspan="4" class="text-center text-muted py-4">
            <i class="bi bi-inbox fs-3 opacity-50 d-block mb-1"></i>
            No transactions found. <a href="transactions.html?action=new" class="text-primary fw-medium">Add your first transaction</a>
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

      const overflowNotice = b.status === 'EXCEEDED' && b.exceededAmount > 0
        ? `<div class="text-danger small fw-semibold mt-1"><i class="bi bi-exclamation-octagon-fill me-1"></i>Exceeded by ${formatCurrency(b.exceededAmount)}</div>`
        : '';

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
          ${overflowNotice}
        </div>
      `;
    }).join('');
  } catch (err) {
    container.innerHTML = `<div class="text-danger small py-3 text-center">Failed to load budgets.</div>`;
  }
}
