// Dashboard Application Controller
let currentUser = null;
let currentRole = null;
let chartInstance = null; // Store Chart.js instance

// On page load, verify credentials
window.addEventListener('DOMContentLoaded', async () => {
    const token = API.getToken();
    const storedUser = localStorage.getItem('blood_bank_user');

    if (!token || !storedUser) {
        logout();
        return;
    }

    try {
        currentUser = JSON.parse(storedUser);
        currentRole = currentUser.role.toUpperCase();
        
        // Update user UI badges
        document.getElementById('nav-user-name').innerText = currentUser.name;
        document.getElementById('nav-user-role').innerText = currentRole;
        document.getElementById('avatar-letter').innerText = currentUser.name.charAt(0).toUpperCase();

        // Render role-specific sidebar and load initial view
        initSidebar();
        loadInitialView();
    } catch (e) {
        console.error('Error starting dashboard', e);
        logout();
    }
});

function logout() {
    API.logout();
    window.location.href = 'index.html';
}

function initSidebar() {
    const menu = document.getElementById('sidebar-menu');
    menu.innerHTML = ''; // Clear

    if (currentRole === 'DONOR') {
        menu.innerHTML = `
            <li class="active" id="menu-donor-dash"><a onclick="switchView('donor-dash')">Dashboard</a></li>
            <li id="menu-donor-donate"><a onclick="switchView('donor-donate')">Register Donation</a></li>
            <li id="menu-donor-history"><a onclick="switchView('donor-history')">Donation History</a></li>
            <li id="menu-donor-profile"><a onclick="switchView('donor-profile')">My Profile</a></li>
        `;
    } else if (currentRole === 'HOSPITAL') {
        menu.innerHTML = `
            <li class="active" id="menu-hosp-dash"><a onclick="switchView('hosp-dash')">Dashboard</a></li>
            <li id="menu-hosp-search"><a onclick="switchView('hosp-search')">Search Donors</a></li>
            <li id="menu-hosp-request"><a onclick="switchView('hosp-request')">Request Blood</a></li>
            <li id="menu-hosp-track"><a onclick="switchView('hosp-track')">Track Requests</a></li>
        `;
    } else if (currentRole === 'ADMIN') {
        menu.innerHTML = `
            <li class="active" id="menu-admin-dash"><a onclick="switchView('admin-dash')">Dashboard & Reports</a></li>
            <li id="menu-admin-requests"><a onclick="switchView('admin-requests')">Hospital Orders</a></li>
            <li id="menu-admin-donations"><a onclick="switchView('admin-donations')">Verify Donations</a></li>
            <li id="menu-admin-stock"><a onclick="switchView('admin-stock')">Direct Stock Adjust</a></li>
            <li id="menu-admin-users"><a onclick="switchView('admin-users')">User Management</a></li>
        `;
    }
}

function loadInitialView() {
    if (currentRole === 'DONOR') {
        switchView('donor-dash');
    } else if (currentRole === 'HOSPITAL') {
        switchView('hosp-dash');
    } else if (currentRole === 'ADMIN') {
        switchView('admin-dash');
    }
}

// Global View Switcher
async function switchView(viewId) {
    // Hide all workspaces
    const workspaces = document.querySelectorAll('.workspace-section');
    workspaces.forEach(w => w.classList.add('d-none'));

    // Deactivate all sidebar items
    const menuItems = document.querySelectorAll('#sidebar-menu li');
    menuItems.forEach(item => item.classList.remove('active'));

    // Highlight current sidebar item
    let menuLi = null;
    if (viewId === 'donor-dash') menuLi = document.getElementById('menu-donor-dash');
    else if (viewId === 'donor-donate') menuLi = document.getElementById('menu-donor-donate');
    else if (viewId === 'donor-history') menuLi = document.getElementById('menu-donor-history');
    else if (viewId === 'donor-profile') menuLi = document.getElementById('menu-donor-profile');
    else if (viewId === 'hosp-dash') menuLi = document.getElementById('menu-hosp-dash');
    else if (viewId === 'hosp-search') menuLi = document.getElementById('menu-hosp-search');
    else if (viewId === 'hosp-request') menuLi = document.getElementById('menu-hosp-request');
    else if (viewId === 'hosp-track') menuLi = document.getElementById('menu-hosp-track');
    else if (viewId === 'admin-dash') menuLi = document.getElementById('menu-admin-dash');
    else if (viewId === 'admin-requests') menuLi = document.getElementById('menu-admin-requests');
    else if (viewId === 'admin-donations') menuLi = document.getElementById('menu-admin-donations');
    else if (viewId === 'admin-stock') menuLi = document.getElementById('menu-admin-stock');
    else if (viewId === 'admin-users') menuLi = document.getElementById('menu-admin-users');

    if (menuLi) menuLi.classList.add('active');

    // Show workspace
    const section = document.getElementById(viewId);
    if (section) section.classList.remove('d-none');

    // Load data for view
    await loadViewData(viewId);
}

// Load Data Dynamically Based on View ID
async function loadViewData(viewId) {
    try {
        switch (viewId) {
            // ================= DONOR VIEWS =================
            case 'donor-dash':
                await loadDonorDashData();
                break;
            case 'donor-profile':
                await loadDonorProfile();
                break;
            case 'donor-history':
                await loadDonorHistory();
                break;

            // ================= HOSPITAL VIEWS =================
            case 'hosp-dash':
                await loadHospitalDashData();
                break;
            case 'hosp-track':
                await loadHospitalRequestHistory();
                break;

            // ================= ADMIN VIEWS =================
            case 'admin-dash':
                await loadAdminReports();
                break;
            case 'admin-requests':
                await loadAdminRequestsList();
                break;
            case 'admin-donations':
                await loadAdminDonationsList();
                break;
            case 'admin-stock':
                await loadAdminInventoryList();
                break;
            case 'admin-users':
                await loadAdminUsersList();
                break;
        }
    } catch (e) {
        console.error('Error loading data for view: ' + viewId, e);
    }
}

// Show local feedback
function showLocalAlert(viewId, msg, type = 'error') {
    const alertId = `${viewId}-alert`;
    const box = document.getElementById(alertId);
    if (box) {
        box.innerText = msg;
        box.className = `alert-box alert-${type}`;
        box.style.display = 'block';
        setTimeout(() => {
            box.style.display = 'none';
        }, 5000);
    }
}

/* =========================================================
   DONOR MODULE CONTROLLERS
   ========================================================= */

async function loadDonorDashData() {
    const profile = await API.getDonorProfile();
    document.getElementById('dash-donor-blood').innerText = profile.bloodGroup;
    document.getElementById('dash-donor-status').innerText = profile.isAvailable ? 'AVAILABLE' : 'INACTIVE';
    document.getElementById('dash-donor-status').className = profile.isAvailable ? 'badge badge-completed' : 'badge badge-rejected';
    
    // Toggle switch
    document.getElementById('donor-availability-toggle').checked = profile.isAvailable;
    
    const history = await API.getDonationHistory();
    document.getElementById('dash-donor-count').innerText = history.filter(d => d.status === 'COMPLETED').length + ' times';
}

async function handleAvailabilityToggle(checkbox) {
    const isAvailable = checkbox.checked;
    try {
        await API.updateDonorProfile({ isAvailable });
        await loadDonorDashData();
    } catch (e) {
        showLocalAlert('donor-dash', 'Failed to toggle availability: ' + e.message);
    }
}

async function loadDonorProfile() {
    const profile = await API.getDonorProfile();
    document.getElementById('prof-bloodGroup').value = profile.bloodGroup;
    document.getElementById('prof-age').value = profile.age || '';
    document.getElementById('prof-gender').value = profile.gender || 'Male';
    document.getElementById('prof-lastDate').value = profile.lastDonationDate || '';
}

async function submitDonorProfile(e) {
    e.preventDefault();
    const bloodGroup = document.getElementById('prof-bloodGroup').value;
    const age = document.getElementById('prof-age').value;
    const gender = document.getElementById('prof-gender').value;
    const lastDonationDate = document.getElementById('prof-lastDate').value;

    try {
        await API.updateDonorProfile({ bloodGroup, age, gender, lastDonationDate });
        showLocalAlert('donor-profile', 'Profile updated successfully!', 'success');
    } catch (e) {
        showLocalAlert('donor-profile', 'Update failed: ' + e.message);
    }
}

async function submitDonation(e) {
    e.preventDefault();
    const units = document.getElementById('donate-units').value;
    const date = document.getElementById('donate-date').value;
    const clinic = document.getElementById('donate-clinic').value;

    try {
        await API.logDonation(units, date, clinic);
        showLocalAlert('donor-donate', 'Donation logged successfully! Pending Admin verification.', 'success');
        document.getElementById('donation-form').reset();
    } catch (e) {
        showLocalAlert('donor-donate', 'Submission failed: ' + e.message);
    }
}

async function loadDonorHistory() {
    const history = await API.getDonationHistory();
    const tbody = document.getElementById('donor-history-table-body');
    tbody.innerHTML = '';

    if (history.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" class="text-center">No donation records found.</td></tr>';
        return;
    }

    history.forEach(item => {
        tbody.innerHTML += `
            <tr>
                <td>${item.donationDate}</td>
                <td><strong>${item.units} Units</strong></td>
                <td>${item.clinicName || 'Central Lab'}</td>
                <td><span class="badge badge-${item.status.toLowerCase()}">${item.status}</span></td>
            </tr>
        `;
    });
}

/* =========================================================
   HOSPITAL MODULE CONTROLLERS
   ========================================================= */

async function loadHospitalDashData() {
    const reqs = await API.getHospitalRequests();
    document.getElementById('dash-hosp-total').innerText = reqs.length;
    document.getElementById('dash-hosp-pending').innerText = reqs.filter(r => r.status === 'PENDING').length;
    document.getElementById('dash-hosp-completed').innerText = reqs.filter(r => r.status === 'APPROVED' || r.status === 'FULFILLED').length;
}

async function submitHospitalRequest(e) {
    e.preventDefault();
    const bloodGroup = document.getElementById('req-bloodGroup').value;
    const units = document.getElementById('req-units').value;
    const urgency = document.getElementById('req-urgency').value;
    const remarks = document.getElementById('req-remarks').value;

    try {
        await API.requestBlood(bloodGroup, units, urgency, remarks);
        showLocalAlert('hosp-request', 'Blood request submitted successfully!', 'success');
        document.getElementById('hosp-request-form').reset();
    } catch (e) {
        showLocalAlert('hosp-request', 'Submission failed: ' + e.message);
    }
}

async function loadHospitalRequestHistory() {
    const reqs = await API.getHospitalRequests();
    const tbody = document.getElementById('hosp-requests-table-body');
    tbody.innerHTML = '';

    if (reqs.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center">No blood requests submitted yet.</td></tr>';
        return;
    }

    reqs.forEach(item => {
        tbody.innerHTML += `
            <tr>
                <td>${item.requestDate}</td>
                <td><span class="inv-blood-type" style="font-size:1.1rem;">${item.bloodGroup}</span></td>
                <td><strong>${item.units} Units</strong></td>
                <td><span class="badge" style="background: rgba(255,255,255,0.05);">${item.urgency}</span></td>
                <td>${item.remarks || '-'}</td>
                <td><span class="badge badge-${item.status.toLowerCase()}">${item.status}</span></td>
            </tr>
        `;
    });
}

async function handleSearchDonors(e) {
    e.preventDefault();
    const bloodGroup = document.getElementById('search-bloodGroup').value;
    const location = document.getElementById('search-location').value;
    const resultsDiv = document.getElementById('search-results');
    resultsDiv.innerHTML = '';

    try {
        const donors = await API.searchDonors(bloodGroup, location);
        if (donors.length === 0) {
            resultsDiv.innerHTML = '<div class="glass-card text-center" style="grid-column: 1/-1;">No available donors found matching your search.</div>';
            return;
        }

        donors.forEach(d => {
            const lastDonation = d.lastDonationDate ? d.lastDonationDate : 'Never';
            resultsDiv.innerHTML += `
                <div class="glass-card">
                    <div class="flex-space mb-3">
                        <h3>${d.user.name}</h3>
                        <span class="badge badge-completed">Available</span>
                    </div>
                    <p style="margin-bottom:8px;"><strong>Blood Group:</strong> <span style="color:var(--primary); font-weight:800;">${d.bloodGroup}</span></p>
                    <p style="margin-bottom:8px;"><strong>City:</strong> ${d.user.location}</p>
                    <p style="margin-bottom:8px;"><strong>Phone:</strong> <a href="tel:${d.user.phone}" style="color:var(--info); text-decoration:none; font-weight:600;">${d.user.phone}</a></p>
                    <p style="margin-bottom:8px; font-size:0.85rem; color:var(--text-secondary);"><strong>Gender:</strong> ${d.gender} | <strong>Age:</strong> ${d.age}</p>
                    <p style="font-size:0.8rem; color:var(--text-muted);">Last Donation: ${lastDonation}</p>
                </div>
            `;
        });
    } catch (e) {
        resultsDiv.innerHTML = `<div class="glass-card text-center alert-error" style="grid-column: 1/-1;">Failed to search: ${e.message}</div>`;
    }
}

/* =========================================================
   ADMIN MODULE CONTROLLERS
   ========================================================= */

async function loadAdminReports() {
    const reports = await API.getReports();
    
    // Set counters
    document.getElementById('admin-count-donors').innerText = reports.totalDonors;
    document.getElementById('admin-count-hospitals').innerText = reports.totalHospitals;
    document.getElementById('admin-count-requests').innerText = reports.totalRequests;
    document.getElementById('admin-count-pending').innerText = reports.pendingRequests;

    // Render stock grid
    const stockContainer = document.getElementById('admin-inventory-grid');
    stockContainer.innerHTML = '';
    
    const inventory = reports.inventory || [];
    inventory.forEach(inv => {
        stockContainer.innerHTML += `
            <div class="inventory-card">
                <div class="inv-blood-type">${inv.bloodGroup}</div>
                <div class="inv-units">${inv.units} Units</div>
            </div>
        `;
    });

    // Chart.js render
    renderInventoryChart(inventory);
}

function renderInventoryChart(inventory) {
    const ctx = document.getElementById('inventoryChart').getContext('2d');
    
    const labels = inventory.map(i => i.bloodGroup);
    const data = inventory.map(i => i.units);
    
    if (chartInstance) {
        chartInstance.destroy();
    }

    chartInstance = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [{
                label: 'Blood Stock Level (Units)',
                data: data,
                backgroundColor: [
                    'rgba(255, 51, 86, 0.65)',
                    'rgba(255, 51, 86, 0.45)',
                    'rgba(255, 51, 86, 0.65)',
                    'rgba(255, 51, 86, 0.45)',
                    'rgba(255, 51, 86, 0.65)',
                    'rgba(255, 51, 86, 0.45)',
                    'rgba(255, 51, 86, 0.65)',
                    'rgba(255, 51, 86, 0.45)'
                ],
                borderColor: 'rgba(255, 51, 86, 1)',
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: { color: '#9ca3af' },
                    grid: { color: 'rgba(255, 255, 255, 0.05)' }
                },
                x: {
                    ticks: { color: '#9ca3af' },
                    grid: { display: false }
                }
            },
            plugins: {
                legend: { display: false }
            }
        }
    });
}

async function loadAdminRequestsList() {
    const reqs = await API.getAdminRequests();
    const tbody = document.getElementById('admin-requests-table-body');
    tbody.innerHTML = '';

    if (reqs.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="text-center">No blood requests submitted.</td></tr>';
        return;
    }

    reqs.forEach(item => {
        let actionButtons = '';
        if (item.status === 'PENDING') {
            actionButtons = `
                <button class="btn btn-outline" style="padding:4px 8px; font-size:0.8rem;" onclick="resolveRequest(${item.id}, 'APPROVED')">Approve</button>
                <button class="btn btn-danger" style="padding:4px 8px; font-size:0.8rem; margin-left:5px;" onclick="resolveRequest(${item.id}, 'REJECTED')">Reject</button>
            `;
        } else {
            actionButtons = `<span style="color:var(--text-muted); font-size:0.85rem;">No actions</span>`;
        }

        tbody.innerHTML += `
            <tr>
                <td>${item.id}</td>
                <td><strong>${item.hospital.name}</strong><br><small>${item.hospital.location}</small></td>
                <td><span class="inv-blood-type" style="font-size:1.1rem;">${item.bloodGroup}</span></td>
                <td><strong>${item.units} Units</strong></td>
                <td><span class="badge" style="background:rgba(255,255,255,0.05);">${item.urgency}</span></td>
                <td><span class="badge badge-${item.status.toLowerCase()}">${item.status}</span></td>
                <td>${actionButtons}</td>
            </tr>
        `;
    });
}

async function resolveRequest(id, status) {
    try {
        const remarks = prompt("Enter remarks for hospital (optional):", "");
        await API.updateRequestStatus(id, status, remarks);
        await loadAdminRequestsList();
    } catch (e) {
        alert(e.message);
    }
}

async function loadAdminDonationsList() {
    const donations = await API.getAdminDonations();
    const tbody = document.getElementById('admin-donations-table-body');
    tbody.innerHTML = '';

    if (donations.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center">No logged donations to verify.</td></tr>';
        return;
    }

    donations.forEach(item => {
        let actionButtons = '';
        if (item.status === 'PENDING') {
            actionButtons = `
                <button class="btn btn-outline" style="padding:4px 8px; font-size:0.8rem;" onclick="resolveDonation(${item.id}, 'COMPLETED')">Complete & Add Stock</button>
                <button class="btn btn-danger" style="padding:4px 8px; font-size:0.8rem; margin-left:5px;" onclick="resolveDonation(${item.id}, 'REJECTED')">Reject</button>
            `;
        } else {
            actionButtons = `<span style="color:var(--text-muted); font-size:0.85rem;">Verified</span>`;
        }

        tbody.innerHTML += `
            <tr>
                <td>${item.id}</td>
                <td><strong>${item.donor.name}</strong><br><small>${item.donor.email}</small></td>
                <td><strong>${item.units} Units</strong></td>
                <td>${item.donationDate}</td>
                <td><span class="badge badge-${item.status.toLowerCase()}">${item.status}</span></td>
                <td>${actionButtons}</td>
            </tr>
        `;
    });
}

async function resolveDonation(id, status) {
    try {
        await API.updateDonationStatus(id, status);
        await loadAdminDonationsList();
    } catch (e) {
        alert(e.message);
    }
}

async function loadAdminInventoryList() {
    const inventory = await API.getInventory();
    const tbody = document.getElementById('admin-stock-table-body');
    tbody.innerHTML = '';

    inventory.forEach(item => {
        tbody.innerHTML += `
            <tr>
                <td><span class="inv-blood-type" style="font-size:1.2rem;">${item.bloodGroup}</span></td>
                <td><strong>${item.units} Units</strong> in Vault</td>
                <td>
                    <button class="btn btn-secondary" style="padding:4px 10px; font-size:0.8rem;" onclick="adjustStockDirect('${item.bloodGroup}', 5)">+5 Units</button>
                    <button class="btn btn-secondary" style="padding:4px 10px; font-size:0.8rem; margin-left:5px;" onclick="adjustStockDirect('${item.bloodGroup}', -5)">-5 Units</button>
                    <button class="btn btn-outline" style="padding:4px 10px; font-size:0.8rem; margin-left:5px;" onclick="adjustStockCustom('${item.bloodGroup}')">Set Custom</button>
                </td>
            </tr>
        `;
    });
}

async function adjustStockDirect(bloodGroup, change) {
    try {
        await API.adjustInventory(bloodGroup, change);
        await loadAdminInventoryList();
    } catch (e) {
        alert(e.message);
    }
}

async function adjustStockCustom(bloodGroup) {
    const val = prompt(`Enter custom change units for ${bloodGroup} (use positive to add, negative to subtract):`, "0");
    if (val === null || isNaN(val)) return;
    const change = parseInt(val);
    if (change === 0) return;
    try {
        await API.adjustInventory(bloodGroup, change);
        await loadAdminInventoryList();
    } catch (e) {
        alert(e.message);
    }
}

async function loadAdminUsersList() {
    const users = await API.getAllUsers();
    const tbody = document.getElementById('admin-users-table-body');
    tbody.innerHTML = '';

    users.forEach(u => {
        // Skip current administrator in UI deletion list to prevent self-deletion
        const isSelf = u.id === currentUser.userId;
        const deleteBtn = isSelf ? '' : `<button class="btn btn-danger" style="padding:4px 8px; font-size:0.8rem;" onclick="deleteUser(${u.id})">Delete User</button>`;

        tbody.innerHTML += `
            <tr>
                <td>${u.id}</td>
                <td><strong>${u.name}</strong></td>
                <td>${u.email}</td>
                <td><span class="badge" style="background: rgba(255,255,255,0.05);">${u.role}</span></td>
                <td>${u.location || '-'}</td>
                <td>${u.phone || '-'}</td>
                <td>${deleteBtn}</td>
            </tr>
        `;
    });
}

async function deleteUser(id) {
    if (!confirm("Are you absolutely sure you want to delete this user? This will delete associated profile and records!")) return;
    try {
        await API.deleteUser(id);
        await loadAdminUsersList();
    } catch (e) {
        alert(e.message);
    }
}
