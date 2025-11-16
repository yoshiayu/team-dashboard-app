// 高度めJS: fetch + Chart.js + localStorage + デバウンス

let hoursChart = null;
let debounceTimer = null;

document.addEventListener("DOMContentLoaded", () => {
	const form = document.getElementById("filter-form");
	const resetBtn = document.getElementById("reset-filter");

	restoreFilterFromStorage();
	attachFilterEvents(form, resetBtn);

	// 初回ロード
	fetchAndRender();
});

function attachFilterEvents(form, resetBtn) {
	form.addEventListener("submit", (e) => {
		e.preventDefault();
		saveFilterToStorage();
		fetchAndRender();
	});

	// 入力変更でデバウンス検索
	form.querySelectorAll("input, select").forEach(el => {
		el.addEventListener("change", () => {
			saveFilterToStorage();
			debounceFetch();
		});
	});

	resetBtn.addEventListener("click", () => {
		form.reset();
		localStorage.removeItem("dashboardFilter");
		fetchAndRender();
	});
}

function debounceFetch() {
	if (debounceTimer) {
		clearTimeout(debounceTimer);
	}
	debounceTimer = setTimeout(() => {
		fetchAndRender();
	}, 500); // 0.5秒入力が止まったら検索
}

function buildQueryFromForm() {
	const form = document.getElementById("filter-form");
	const params = new URLSearchParams();

	const from = form.elements["from"].value;
	const to = form.elements["to"].value;
	const userId = form.elements["userId"].value;
	const projectId = form.elements["projectId"].value;

	if (from) params.append("from", from);
	if (to) params.append("to", to);
	if (userId) params.append("userId", userId);
	if (projectId) params.append("projectId", projectId);

	return params.toString();
}

function fetchAndRender() {
	const query = buildQueryFromForm();
	if (!query) {
		// from/to が空なら何もしない or today 基準をサーバ側初期値に任せる
		console.warn("No query sent, need from/to");
	}

	const url = "/api/worklogs?" + query;

	setTableLoading("project-table");
	setTableLoading("raw-table");

	fetch(url)
		.then(res => {
			if (!res.ok) {
				throw new Error("API error: " + res.status);
			}
			return res.json();
		})
		.then(data => {
			renderChart(data);
			renderProjectTable(data);
			renderRawTable(data);
		})
		.catch(err => {
			console.error(err);
			setTableError("project-table");
			setTableError("raw-table");
		});
}

function renderChart(logs) {
	const ctx = document.getElementById("hoursChart");

	// 日付ごとに合計工数を集計
	const map = new Map();
	logs.forEach(log => {
		const date = log.workDate;
		const hours = Number(log.hours);
		const prev = map.get(date) || 0;
		map.set(date, prev + hours);
	});

	const labels = Array.from(map.keys()).sort();
	const values = labels.map(d => map.get(d));

	if (hoursChart) {
		hoursChart.destroy();
	}

	hoursChart = new Chart(ctx, {
		type: "line",
		data: {
			labels: labels,
			datasets: [{
				label: "日別工数（時間）",
				data: values,
				tension: 0.3,
				fill: true
			}]
		},
		options: {
			responsive: true,
			interaction: {
				mode: "index",
				intersect: false
			},
			scales: {
				y: {
					beginAtZero: true,
					ticks: {
						stepSize: 1
					}
				}
			},
			plugins: {
				tooltip: {
					callbacks: {
						footer: (items) => {
							const total = items.reduce((sum, item) => sum + item.parsed.y, 0);
							return "合計: " + total.toFixed(2) + " h";
						}
					}
				}
			}
		}
	});
}

function renderProjectTable(logs) {
	const tbody = document.querySelector("#project-table tbody");
	tbody.innerHTML = "";

	if (!logs.length) {
		const tr = document.createElement("tr");
		const td = document.createElement("td");
		td.colSpan = 3;
		td.textContent = "データがありません。";
		tr.appendChild(td);
		tbody.appendChild(tr);
		return;
	}

	// プロジェクトごとに合計
	const map = new Map();
	logs.forEach(log => {
		const key = log.projectId;
		const prev = map.get(key) || {
			projectName: log.projectName,
			clientName: "", // クライアント名は今回は持たせていないので空
			hours: 0
		};
		prev.hours += Number(log.hours);
		map.set(key, prev);
	});

	const rows = Array.from(map.values()).sort((a, b) => b.hours - a.hours);

	rows.forEach(row => {
		const tr = document.createElement("tr");

		const tdName = document.createElement("td");
		tdName.textContent = row.projectName;
		tr.appendChild(tdName);

		const tdClient = document.createElement("td");
		tdClient.textContent = row.clientName || "-";
		tr.appendChild(tdClient);

		const tdHours = document.createElement("td");
		tdHours.textContent = row.hours.toFixed(2);
		tr.appendChild(tdHours);

		tbody.appendChild(tr);
	});
}

function renderRawTable(logs) {
	const tbody = document.querySelector("#raw-table tbody");
	tbody.innerHTML = "";

	if (!logs.length) {
		const tr = document.createElement("tr");
		const td = document.createElement("td");
		td.colSpan = 6;
		td.textContent = "データがありません。";
		tr.appendChild(td);
		tbody.appendChild(tr);
		return;
	}

	logs
		.sort((a, b) => a.workDate.localeCompare(b.workDate))
		.forEach(log => {
			const tr = document.createElement("tr");

			appendCell(tr, log.workDate);
			appendCell(tr, log.userName);
			appendCell(tr, log.projectName);
			appendCell(tr, Number(log.hours).toFixed(2));
			appendCell(tr, log.category || "-");
			appendCell(tr, log.note || "-");

			tbody.appendChild(tr);
		});
}

function appendCell(tr, text) {
	const td = document.createElement("td");
	td.textContent = text;
	tr.appendChild(td);
}

function setTableLoading(tableId) {
	const tbody = document.querySelector(`#${tableId} tbody`);
	if (!tbody) return;
	tbody.innerHTML = "";
	const tr = document.createElement("tr");
	const td = document.createElement("td");
	td.colSpan = tbody.parentElement.querySelectorAll("th").length;
	td.textContent = "データ読込中...";
	tr.appendChild(td);
	tbody.appendChild(tr);
}

function setTableError(tableId) {
	const tbody = document.querySelector(`#${tableId} tbody`);
	if (!tbody) return;
	tbody.innerHTML = "";
	const tr = document.createElement("tr");
	const td = document.createElement("td");
	td.colSpan = tbody.parentElement.querySelectorAll("th").length;
	td.textContent = "データ取得に失敗しました。";
	tr.appendChild(td);
	tbody.appendChild(tr);
}

function saveFilterToStorage() {
	const form = document.getElementById("filter-form");
	const filter = {
		from: form.elements["from"].value,
		to: form.elements["to"].value,
		userId: form.elements["userId"].value,
		projectId: form.elements["projectId"].value
	};
	localStorage.setItem("dashboardFilter", JSON.stringify(filter));
}

function restoreFilterFromStorage() {
	const saved = localStorage.getItem("dashboardFilter");
	const form = document.getElementById("filter-form");
	if (!saved || !form) return;

	try {
		const filter = JSON.parse(saved);
		if (filter.from) form.elements["from"].value = filter.from;
		if (filter.to) form.elements["to"].value = filter.to;
		if (filter.userId) form.elements["userId"].value = String(filter.userId);
		if (filter.projectId) form.elements["projectId"].value = String(filter.projectId);
	} catch (e) {
		console.warn("Failed to restore filter:", e);
	}
}
