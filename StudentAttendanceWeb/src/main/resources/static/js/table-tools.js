/**
 * Lightweight DataTable-style helpers: no external libraries.
 * Attach to any <table id="..."> using the data attributes below.
 */

function dtFilter(inputEl, tableId) {
    const filter = inputEl.value.toLowerCase();
    const table = document.getElementById(tableId);
    if (!table) return;
    table.querySelectorAll('tbody tr').forEach(row => {
        row.style.display = row.textContent.toLowerCase().includes(filter) ? '' : 'none';
    });
}

function dtCopy(tableId) {
    const table = document.getElementById(tableId);
    if (!table) return;
    const rows = Array.from(table.querySelectorAll('tr')).filter(r => r.style.display !== 'none');
    const text = rows.map(r =>
        Array.from(r.children).map(c => c.textContent.trim()).join('\t')
    ).join('\n');
    navigator.clipboard.writeText(text).then(() => {
        alert('Table copied to clipboard.');
    }).catch(() => {
        alert('Could not copy automatically - please select and copy manually.');
    });
}

function dtExportCsv(tableId, filename) {
    const table = document.getElementById(tableId);
    if (!table) return;
    const rows = Array.from(table.querySelectorAll('tr')).filter(r => r.style.display !== 'none');
    const csv = rows.map(r =>
        Array.from(r.children)
            .map(c => '"' + c.textContent.trim().replace(/"/g, '""') + '"')
            .join(',')
    ).join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = (filename || 'export') + '.csv';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
}

function dtPrint() {
    window.print();
}
